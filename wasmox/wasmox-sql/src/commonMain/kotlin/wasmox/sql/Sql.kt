package wasmox.sql

import dev.wasmo.brevity.Stream
import dev.wasmo.brevity.receiveOrNull
import okio.use
import wasmo.sql.SqlConnection
import wasmo.sql.SqlDatabase
import wasmo.sql.SqlException
import wasmo.sql.SqlRow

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

interface SqlTransaction : SqlConnection {
  val sqlConnection: SqlConnection

  fun afterCommit(function: () -> Unit)
}

internal class RealSqlTransaction(
  override val sqlConnection: SqlConnection,
) : SqlConnection by sqlConnection, SqlTransaction {
  val afterCommitActions = mutableListOf<() -> Unit>()

  override fun afterCommit(function: () -> Unit) {
    afterCommitActions += function
  }
}

suspend fun <T> Stream.Receiver<SqlRow>.list(mapper: SqlRow.() -> T): List<T> {
  use {
    return buildList {
      while (true) {
        val row = receiveOrNull() ?: break
        add(mapper(row))
      }
    }
  }
}

suspend fun <T> Stream.Receiver<SqlRow>.single(mapper: SqlRow.() -> T): T {
  use {
    val row = receiveOrNull() ?: error("expected one element but was none")
    val result = mapper(row)
    check(receiveOrNull() == null) { "expected one element but was multiple " }
    return result
  }
}

suspend fun <T> Stream.Receiver<SqlRow>.singleOrNull(mapper: SqlRow.() -> T): T? {
  use {
    val row = receiveOrNull() ?: return null
    val result = mapper(row)
    check(receiveOrNull() == null) { "expected at most one element but was multiple " }
    return result
  }
}

val SqlException.isUniqueViolation: Boolean
  get() = error.sqlState == "23505"
val SqlException.isDuplicateDatabase: Boolean
  get() = error.sqlState == "42P04"
