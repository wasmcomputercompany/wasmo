package wasmox.sqldelight

import app.cash.sqldelight.Query
import app.cash.sqldelight.Transacter
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlCursor
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlPreparedStatement
import app.cash.sqldelight.driver.r2dbc.R2dbcCursor
import app.cash.sqldelight.driver.r2dbc.R2dbcPreparedStatement
import dev.wasmo.brevity.Stream
import dev.wasmo.brevity.receiveOrNull
import okio.ByteString.Companion.toByteString
import wasmo.sql.SqlDatabase
import wasmo.sql.getBool
import wasmo.sql.getBytes
import wasmo.sql.getF64
import wasmo.sql.getS64
import wasmo.sql.getString
import wasmo.sql.sqlBool
import wasmo.sql.sqlBytes
import wasmo.sql.sqlF64
import wasmo.sql.sqlS64
import wasmo.sql.sqlString
import wit.wasmo.sql.v0_1_0.SqlRow
import wit.wasmo.sql.v0_1_0.SqlValue

fun SqlDatabase.driver(): SqlDriver = WasmoSqlDriver(this)

/**
 * Implement SQLDelight's runtime API on Wasmo's runtime API.
 *
 * This is incomplete.
 */
private class WasmoSqlDriver(
  private val database: SqlDatabase,
) : SqlDriver {
  override fun <R> executeQuery(
    identifier: Int?,
    sql: String,
    mapper: (SqlCursor) -> QueryResult<R>,
    parameters: Int,
    binders: (SqlPreparedStatement.() -> Unit)?,
  ): QueryResult<R> {
    return QueryResult.AsyncValue {
      database.newConnection().use { connection ->
        connection.executeQuery(
          sql = sql,
          parameters = when {
            binders != null -> buildList { WasmoPreparedStatement(this).binders() }
            else -> listOf()
          },
        ).use { rowIterator ->
          mapper(WasmoSqlCursor(rowIterator)).await()
        }
      }
    }
  }

  override fun execute(
    identifier: Int?,
    sql: String,
    parameters: Int,
    binders: (SqlPreparedStatement.() -> Unit)?,
  ): QueryResult<Long> {
    return QueryResult.AsyncValue {
      database.newConnection().use { connection ->
        connection.execute(
          sql = sql,
          parameters = when {
            binders != null -> buildList { WasmoPreparedStatement(this).binders() }
            else -> listOf()
          },
        ).toLong()
      }
    }
  }

  override fun newTransaction(): QueryResult<Transacter.Transaction> {
    error("TODO")
  }

  override fun currentTransaction(): Transacter.Transaction? {
    return object : Transacter.Transaction() {
      override val enclosingTransaction: Transacter.Transaction?
        get() = null

      override fun endTransaction(successful: Boolean): QueryResult<Unit> {
        return QueryResult.AsyncValue { Unit }
      }
    }
  }

  override fun addListener(
    vararg queryKeys: String,
    listener: Query.Listener,
  ) {
  }

  override fun notifyListeners(vararg queryKeys: String) {
  }

  override fun removeListener(
    vararg queryKeys: String,
    listener: Query.Listener,
  ) {
  }

  override fun close() {
    error("TODO")
  }
}

private class WasmoPreparedStatement(
  private val parameters: MutableList<SqlValue?>,
) : SqlPreparedStatement, R2dbcPreparedStatement {
  override fun bindBoolean(index: Int, boolean: Boolean?) {
    parameters.requireSize(index + 1)
    parameters[index] = sqlBool(index, boolean)
  }

  override fun bindBytes(index: Int, bytes: ByteArray?) {
    parameters.requireSize(index + 1)
    parameters[index] = sqlBytes(index, bytes?.toByteString())
  }

  override fun bindDouble(index: Int, double: Double?) {
    parameters.requireSize(index + 1)
    parameters[index] = sqlF64(index, double)
  }

  override fun bindLong(index: Int, long: Long?) {
    parameters.requireSize(index + 1)
    parameters[index] = sqlS64(index, long)
  }

  override fun bindString(index: Int, string: String?) {
    parameters.requireSize(index + 1)
    parameters[index] = sqlString(index, string)
  }

  private fun <T> MutableList<T?>.requireSize(size: Int) {
    for (i in this.size until size) {
      add(null)
    }
  }
}

private class WasmoSqlCursor(
  private val stream: Stream.Receiver<SqlRow>,
) : SqlCursor, R2dbcCursor {
  private var row: SqlRow? = null

  override fun next() = QueryResult.AsyncValue {
    val row = stream.receiveOrNull()
    this@WasmoSqlCursor.row = row
    row != null
  }

  override fun getBoolean(index: Int) = row!!.getBool(index)

  override fun getBytes(index: Int) = row!!.getBytes(index)?.toByteArray()

  override fun getDouble(index: Int) = row!!.getF64(index)

  override fun getLong(index: Int): Long? = row!!.getS64(index)

  override fun getString(index: Int) = row!!.getString(index)
}
