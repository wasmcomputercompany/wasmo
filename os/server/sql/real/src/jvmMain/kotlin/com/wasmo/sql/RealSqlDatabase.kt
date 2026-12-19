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
import io.vertx.sqlclient.data.NullValue
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.util.UUID
import kotlin.time.Instant
import kotlin.time.toJavaInstant
import kotlin.time.toKotlinInstant
import kotlin.uuid.Uuid
import kotlin.uuid.toJavaUuid
import kotlin.uuid.toKotlinUuid
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import okio.ByteString
import okio.ByteString.Companion.toByteString
import wasmo.sql.SqlBinder
import wasmo.sql.SqlConnection
import wasmo.sql.SqlDatabase
import wasmo.sql.SqlException
import wasmo.sql.SqlRow
import wit.wasmo.json.v0_1_0.JsonLiteral
import wit.wasmo.sql.v0_1_0.SqlError
import wit.wasmo.sql.v0_1_0.SqlRow as WasmoSqlRow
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
) : SqlDatabase {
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
) : OsSqlConnection {
  private val closeTracker = CloseTracker()

  override suspend fun execute(
    sql: String,
    bindParameters: (SqlBinder.() -> Unit)?,
  ) = preserveStackTrace {
    executeInternal(sql, bindParameters).rowCount().toLong()
  }

  override suspend fun executeQuery(
    sql: String,
    bindParameters: (SqlBinder.() -> Unit)?,
  ): Stream.Receiver<SqlRow> {
    coroutineScope.ensureActive()
    val rowSet = executeInternal(sql, bindParameters)

    val [sender, receiver] = Stream<SqlRow>()
    coroutineScope.launch(dispatcher) {
      sender.use {
        for (row in rowSet) {
          val row = RealSqlRow(vertxRowToWasmoSqlRow(row!!))
          if (!sender.trySend(row)) break
        }
      }
    }

    return receiver
  }

  private suspend fun executeInternal(
    sql: String,
    bindParameters: (SqlBinder.() -> Unit)?,
  ): RowSet<VertxRow?> {
    try {
      val future = when {
        bindParameters != null -> {
          val preparedQuery = sqlClient.preparedQuery(sql)
          val tupleBuilder = TupleBuilder()
          tupleBuilder.bindParameters()
          eventListener.onEvent(SqlExecuteStartedEvent(sql, tupleBuilder.values))
          preparedQuery.execute(tupleBuilder.build())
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

  private fun vertxRowToWasmoSqlRow(row: VertxRow): WasmoSqlRow {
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

    return WasmoSqlRow(sqlValues)
  }

  override fun close() {
    closeListener.onClose()
    closeTracker.closeAll()
    sqlClient.close()
  }
}

internal class TupleBuilder : SqlBinder {
  private val _values = mutableListOf<Any?>()
  val values: List<Any?> = _values

  private fun set(index: Int, value: Any) {
    while (_values.size <= index) {
      _values += null
    }
    _values[index] = value
  }

  override fun bindBool(index: Int, value: Boolean?) {
    set(index, value ?: NullValue.Boolean)
  }

  override fun bindS32(index: Int, value: Int?) {
    set(index, value ?: NullValue.Integer)
  }

  override fun bindS64(index: Int, value: Long?) {
    set(index, value ?: NullValue.Long)
  }

  override fun bindF32(index: Int, value: Float?) {
    set(index, value ?: NullValue.Float)
  }

  override fun bindF64(index: Int, value: Double?) {
    set(index, value ?: NullValue.Double)
  }

  override fun bindInstant(index: Int, value: Instant?) {
    val offsetDateTime = value?.let { OffsetDateTime.ofInstant(it.toJavaInstant(), ZoneOffset.UTC) }
    set(index, offsetDateTime ?: NullValue.OffsetDateTime)
  }

  override fun bindString(index: Int, value: String?) {
    set(index, value ?: NullValue.String)
  }

  override fun bindBytes(index: Int, value: ByteString?) {
    set(index, value?.let { Buffer.buffer(it.toByteArray()) } ?: NullValue.Buffer)
  }

  override fun bindUuid(index: Int, value: Uuid?) {
    set(index, value?.toJavaUuid() ?: NullValue.UUID)
  }

  override fun bindJson(index: Int, value: JsonLiteral?) {
    val jsonValue = value?.let { Json.CODEC.fromString(it.value, Any::class.java) }
      ?: NullValue.JsonObject
    set(index, jsonValue)
  }

  fun build(): Tuple = Tuple.wrap(_values)
}

internal class RealSqlRow(
  private val delegate: WasmoSqlRow,
) : SqlRow {
  override fun getBool(index: Int) =
    (delegate.value[index] as? SqlValue.Bool)?.value

  override fun getS32(index: Int) =
    (delegate.value[index] as? SqlValue.S32)?.value

  override fun getS64(index: Int) =
    (delegate.value[index] as? SqlValue.S64)?.value

  override fun getF32(index: Int) =
    (delegate.value[index] as? SqlValue.F32)?.value

  override fun getF64(index: Int) =
    (delegate.value[index] as? SqlValue.F64)?.value

  override fun getInstant(index: Int) =
    (delegate.value[index] as? SqlValue.Instant)?.value

  override fun getString(index: Int) =
    (delegate.value[index] as? SqlValue.String)?.value

  override fun getBytes(index: Int) =
    (delegate.value[index] as? SqlValue.Bytes)?.value

  override fun getUuid(index: Int) =
    (delegate.value[index] as? SqlValue.Uuid)?.value

  override fun getJson(index: Int): JsonLiteral? {
    val value = (delegate.value[index] as? SqlValue.Json)?.value ?: return null
    return JsonLiteral(value.value)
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
