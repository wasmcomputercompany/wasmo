package com.wasmo.sql.testing

import dev.wasmo.brevity.receiveOrNull
import wasmo.sql.execute
import wasmo.sql.executeQuery
import wasmo.sql.get
import wasmo.sql.s64
import wasmo.sql.sql
import wasmo.sql.string
import wit.wasmo.sql.v0_1_0.SqlConnection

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
        balance.id.sql,
        balance.amount.sql,
      ),
    )
  }
}

suspend fun SqlConnection.updateBalances(vararg balances: Balance) {
  for (balance in balances) {
    val rowCount = execute(
      """UPDATE Balances SET amount = $1 WHERE id = $2""",
      listOf(
        balance.amount.sql,
        balance.id.sql,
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
            id = row[0]!!.string,
            amount = row[1]!!.s64,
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
