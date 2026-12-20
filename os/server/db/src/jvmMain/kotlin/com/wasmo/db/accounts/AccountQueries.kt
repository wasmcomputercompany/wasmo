package com.wasmo.db.accounts

import com.wasmo.db.accountId
import com.wasmo.identifiers.AccountId
import wasmo.sql.get
import wasmo.sql.sql
import wasmox.sql.single
import wit.wasmo.sql.v0_1_0.SqlConnection

context(connection: SqlConnection)
suspend fun insertAccount(version: Int): AccountId {
  val rowIterator = connection.executeQuery(
    """
    INSERT INTO Account(
      version
    )
    VALUES (
      $1
    ) RETURNING id
    """,
    listOf(
      version.sql
    )
  )

  return rowIterator.single {
    this[0]!!.accountId
  }
}
