package com.wasmo.sql.testing

import dev.wasmo.brevity.receiveOrNull
import wasmo.sql.SqlConnection
import wasmo.sql.getS64
import wasmo.sql.getString
import wasmo.sql.sqlS64
import wasmo.sql.sqlString

suspend fun SqlConnection.createTableBalances() {
  execute(
    """
    CREATE TABLE Balances (
      id TEXT,
      amount BIGINT
    )
    """,
  )
}

suspend fun SqlConnection.insertBalances(vararg balances: Balance) {
  for (balance in balances) {
    execute(
      """INSERT INTO Balances (id, amount) VALUES ($1, $2)""",
      listOf(
        sqlString(0, balance.id),
        sqlS64(1, balance.amount),
      ),
    )
  }
}

suspend fun SqlConnection.updateBalances(vararg balances: Balance) {
  for (balance in balances) {
    val rowCount = execute(
      """UPDATE Balances SET amount = $1 WHERE id = $2""",
      listOf(
        sqlS64(0, balance.amount),
        sqlString(1, balance.id),
      ),
    )
    check(rowCount == 1UL) { "expected 1 row updated for ${balance.id}" }
  }
}

suspend fun SqlConnection.allBalances(): List<Balance> {
  return buildList {
    executeQuery("""SELECT id, amount FROM Balances""").use { rowIterator ->
      while (true) {
        val row = rowIterator.receiveOrNull() ?: break
        add(
          Balance(
            id = row.getString(0)!!,
            amount = row.getS64(1)!!,
          ),
        )
      }
    }
  }
}

data class Balance(
  val id: String,
  val amount: Long,
)
