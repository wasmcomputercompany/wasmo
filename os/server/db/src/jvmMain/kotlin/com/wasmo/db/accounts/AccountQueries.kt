package com.wasmo.db.accounts

import com.wasmo.db.getAccountId
import com.wasmo.identifiers.AccountId
import wasmo.sql.SqlConnection
import wasmo.sql.sqlS32
import wasmox.sql.single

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
      sqlS32(0, version)
    )
  )

  return rowIterator.single {
    getAccountId(0)
  }
}
