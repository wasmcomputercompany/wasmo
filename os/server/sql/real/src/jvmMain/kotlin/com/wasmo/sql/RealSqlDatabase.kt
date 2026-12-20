package com.wasmo.sql

import com.wasmo.api.SqlExecuteStartedEvent
import com.wasmo.events.EventListener
import com.wasmo.support.closetracker.CloseListener
import com.wasmo.support.closetracker.CloseTracker
import dev.wasmo.brevity.Stream
import dev.wasmo.brevity.trySend
import io.vertx.core.buffer.Buffer
import io.vertx.core.json.Json
import io.vertx.pgclient.PgException
import io.vertx.sqlclient.Row as VertxRow
import io.vertx.sqlclient.RowSet
import io.vertx.sqlclient.SqlClient
import io.vertx.sqlclient.Tuple
import java.time.OffsetDateTime
import java.time.ZoneOffset.UTC
import java.util.UUID
import kotlin.time.toJavaInstant
import kotlin.time.toKotlinInstant
import kotlin.uuid.toJavaUuid
import kotlin.uuid.toKotlinUuid
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import okio.ByteString.Companion.toByteString
import wasmo.sql.SqlException
import wit.wasmo.json.v0_1_0.JsonLiteral
import wit.wasmo.sql.v0_1_0.SqlConnection
import wit.wasmo.sql.v0_1_0.SqlDatabase
import wit.wasmo.sql.v0_1_0.SqlError
import wit.wasmo.sql.v0_1_0.SqlRow
import wit.wasmo.sql.v0_1_0.SqlValue

fun PostgresqlClient.asSqlDatabase(
  coroutineScope: CoroutineScope,
  dispatcher: CoroutineDispatcher,
): SqlDatabase =
  RealSqlDatabase(
    coroutineScope = coroutineScope,
    dispatcher = dispatcher,
    client = this,
    eventListener = eventListener,
  )

internal class RealSqlDatabase(
  private val coroutineScope: CoroutineScope,
  private val dispatcher: CoroutineDispatcher,
  private val client: PostgresqlClient,
  private val closeListener: CloseListener? = null,
  private val eventListener: EventListener,
) : SqlDatabase() {
  private val closeTracker = CloseTracker()

  override suspend fun newConnection(): SqlConnection {
    return closeTracker.track { closeListener ->
      RealSqlConnection(
        coroutineScope = coroutineScope,
        dispatcher = dispatcher,
        sqlClient = client.connect(),
        closeListener = closeListener,
        vertxRowMetadataHack = client.vertxRowMetadataHack,
        eventListener = eventListener,
      )
    }
  }

  override fun close() {
    closeListener?.onClose()
    closeTracker.closeAll()
    client.close()
  }
}

internal class RealSqlConnection(
  private val coroutineScope: CoroutineScope,
  private val dispatcher: CoroutineDispatcher,
  override val sqlClient: SqlClient,
  private val closeListener: CloseListener,
  private val vertxRowMetadataHack: VertxRowMetadataHack,
  private val eventListener: EventListener,
) : OsSqlConnection() {
  private val closeTracker = CloseTracker()


  override suspend fun execute(
    sql: String,
    parameters: List<SqlValue?>,
  ) = preserveStackTrace {
    executeInternal(sql, parameters).rowCount().toULong()
  }

  override suspend fun executeQuery(
    sql: String,
    parameters: List<SqlValue?>,
  ): Stream.Receiver<SqlRow> {
    val rowSet = executeInternal(sql, parameters)

    val [sender, receiver] = Stream<SqlRow>()
    coroutineScope.launch(dispatcher) {
      sender.use {
        for (row in rowSet) {
          val row = vertxRowToWasmoSqlRow(row!!)
          if (!sender.trySend(row)) break
        }
      }
    }

    return receiver
  }

  private suspend fun executeInternal(
    sql: String,
    parameters: List<SqlValue?>,
  ): RowSet<VertxRow?> {
    try {
      val future = when {
        parameters.isNotEmpty() -> {
          val preparedQuery = sqlClient.preparedQuery(sql)
          val vertxParameters = parameters.map { it?.vertx }
          eventListener.onEvent(SqlExecuteStartedEvent(sql, vertxParameters))
          preparedQuery.execute(Tuple.wrap(vertxParameters))
        }

        else -> {
          eventListener.onEvent(SqlExecuteStartedEvent(sql, emptyList()))
          sqlClient.query(sql).execute()
        }
      }

      return future.awaitSuspending()
    } catch (e: PgException) {
      throw e.toSqlException()
    }
  }

  private fun vertxRowToWasmoSqlRow(row: VertxRow): SqlRow {
    val columnDescriptors = vertxRowMetadataHack.getColumnDescriptors(row)
    val sqlValues = List(row.size()) { c ->
      val value = row.get(Any::class.java, c) ?: return@List null
      when (val typeName = columnDescriptors[c].typeName()) {
        "BOOL" -> SqlValue.Bool(value as Boolean)
        "INT4" -> SqlValue.S32(value as Int)
        "INT8" -> SqlValue.S64(value as Long)
        "FLOAT4" -> SqlValue.F32(value as Float)
        "FLOAT8" -> SqlValue.F64(value as Double)
        "TIMESTAMPTZ" -> SqlValue.Instant((value as OffsetDateTime).toInstant().toKotlinInstant())
        "TEXT", "VARCHAR" -> SqlValue.String(value as String)
        "BYTEA" -> SqlValue.Bytes((value as Buffer).bytes.toByteString())
        "UUID" -> SqlValue.Uuid((value as UUID).toKotlinUuid())
        "JSONB" -> SqlValue.Json(JsonLiteral(Json.CODEC.toString(value)))
        else -> error("value type not implemented: $typeName")
      }
    }

    return SqlRow(sqlValues)
  }

  override fun close() {
    closeListener.onClose()
    closeTracker.closeAll()
    sqlClient.close()
  }
}

private fun PgException.toSqlException() = SqlException(
  error = toSqlError(),
)

private fun PgException.toSqlError() = SqlError(
  message = message,
  sqlState = sqlState,
  detail = detail,
  hint = hint,
  position = position,
  where = where,
  schema = schema,
  table = table,
  column = column,
  dataType = dataType,
  constraint = constraint,
  file = file,
  line = line,
  routine = routine,
)

private val SqlValue.vertx
  get() = when (this) {
    is SqlValue.Bool -> value
    is SqlValue.Bytes -> Buffer.buffer(value.toByteArray())
    is SqlValue.F32 -> value
    is SqlValue.F64 -> value
    is SqlValue.Instant -> OffsetDateTime.ofInstant(value.toJavaInstant(), UTC)
    is SqlValue.Json -> Json.CODEC.fromString(value.value, Any::class.java)
    is SqlValue.S32 -> value
    is SqlValue.S64 -> value
    is SqlValue.String -> value
    is SqlValue.Uuid -> value.toJavaUuid()
  }
