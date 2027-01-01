package wasmox.sql

import dev.wasmo.brevity.Stream
import dev.wasmo.brevity.receiveOrNull
import wasmo.sql.SqlException
import wasmo.sql.execute
import wit.wasmo.sql.v0_1_0.SqlConnection
import wit.wasmo.sql.v0_1_0.SqlDatabase
import wit.wasmo.sql.v0_1_0.SqlRow
import wit.wasmo.sql.v0_1_0.SqlValue

suspend fun <T> SqlDatabase.transaction(
  attemptCount: Int = 1,
  block: suspend context(SqlTransaction) () -> T,
): T {
  check(attemptCount >= 1)
  var attempt = 0
  var suppressedExceptions = listOf<SqlException>()
  while (true) {
    attempt++
    val transaction = RealSqlTransaction(newConnection())
    val result = context(transaction) {
      transaction.use { transaction ->
        transaction.execute("BEGIN")
        val result = try {
          block()
        } catch (e: Throwable) {
          transaction.execute("ROLLBACK")

          // Race. Retry!
          if (attempt < attemptCount && e is SqlException && e.isUniqueViolation) {
            suppressedExceptions += e
            continue
          }

          for (exception in suppressedExceptions) {
            e.addSuppressed(exception)
          }

          throw e
        }
        transaction.execute("COMMIT")
        result
      }
    }

    for (action in transaction.afterCommitActions) {
      action()
    }

    return result
  }
}

suspend fun <T> SqlDatabase.withConnection(block: suspend context(SqlConnection) () -> T): T {
  newConnection().use { connection ->
    context(connection) {
      return block()
    }
  }
}

abstract class SqlTransaction : SqlConnection() {
  abstract val sqlConnection: SqlConnection

  abstract fun afterCommit(function: () -> Unit)
}

internal class RealSqlTransaction(
  override val sqlConnection: SqlConnection,
) : SqlTransaction() {
  val afterCommitActions = mutableListOf<() -> Unit>()

  override suspend fun execute(
    sql: String,
    parameters: List<SqlValue?>,
  ): ULong = sqlConnection.execute(sql, parameters)

  override suspend fun executeQuery(
    sql: String,
    parameters: List<SqlValue?>,
  ): Stream.Receiver<SqlRow> = sqlConnection.executeQuery(sql, parameters)

  override fun afterCommit(function: () -> Unit) {
    afterCommitActions += function
  }

  override fun close() {
    sqlConnection.close()
  }
}

suspend fun <T> Stream.Receiver<SqlRow>.list(
  batchSize: Int = 1024,
  mapper: SqlRow.() -> T,
): List<T> {
  use {
    val rows = mutableListOf<SqlRow>()
    do {
      receive(
        count = batchSize,
        sink = rows,
      )
    } while (!senderClosed)

    return rows.map { it.mapper() }
  }
}

suspend fun <T> Stream.Receiver<SqlRow>.single(mapper: SqlRow.() -> T): T {
  use {
    val row = receiveOrNull() ?: error("expected one element but was none")
    val result = row.mapper()
    check(senderClosed || receiveOrNull() == null) { "expected 1 but was multiple " }
    return result
  }
}

suspend fun <T> Stream.Receiver<SqlRow>.singleOrNull(mapper: SqlRow.() -> T): T? {
  use {
    val row = receiveOrNull() ?: return@singleOrNull null
    val result = row.mapper()
    check(senderClosed || receiveOrNull() == null) { "expected 0 or 1 element but was multiple " }
    return result
  }
}

val SqlException.isUniqueViolation: Boolean
  get() = error.sqlState == "23505"
val SqlException.isDuplicateDatabase: Boolean
  get() = error.sqlState == "42P04"
