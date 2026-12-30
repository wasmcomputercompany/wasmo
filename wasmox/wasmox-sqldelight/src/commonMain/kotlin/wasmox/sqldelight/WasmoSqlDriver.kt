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
import wasmo.sql.bool
import wasmo.sql.bytes
import wasmo.sql.f64
import wasmo.sql.get
import wasmo.sql.s64
import wasmo.sql.sql
import wasmo.sql.string
import wit.wasmo.sql.v0_1_0.SqlDatabase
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
    parameters[index] = boolean?.sql
  }

  override fun bindBytes(index: Int, bytes: ByteArray?) {
    parameters.requireSize(index + 1)
    parameters[index] = bytes?.toByteString()?.sql
  }

  override fun bindDouble(index: Int, double: Double?) {
    parameters.requireSize(index + 1)
    parameters[index] = double?.sql
  }

  override fun bindLong(index: Int, long: Long?) {
    parameters.requireSize(index + 1)
    parameters[index] = long?.sql
  }

  override fun bindString(index: Int, string: String?) {
    parameters.requireSize(index + 1)
    parameters[index] = string?.sql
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

  override fun getBoolean(index: Int) = row!![index]?.bool

  override fun getBytes(index: Int) = row!![index]?.bytes?.toByteArray()

  override fun getDouble(index: Int) = row!![index]?.f64

  override fun getLong(index: Int): Long? = row!![index]?.s64

  override fun getString(index: Int) = row!![index]?.string
}
