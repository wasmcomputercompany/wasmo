package com.wasmo.db.accounts

import com.wasmo.db.getAccountId
import com.wasmo.db.getCookieId
import com.wasmo.db.sqlAccountId
import com.wasmo.identifiers.AccountId
import kotlin.time.Instant
import wasmo.sql.SqlConnection
import wasmo.sql.getInstant
import wasmo.sql.getString
import wasmo.sql.sqlInstant
import wasmo.sql.sqlString
import wasmox.sql.singleOrNull

context(connection: SqlConnection)
suspend fun findCookieByToken(token: String): DbCookie? {
  val rowIterator = connection.executeQuery(
    """
    SELECT
      id,
      created_at,
      account_id,
      token,
      created_by_user_agent,
      created_by_ip
    FROM Cookie
    WHERE token = $1
    """,
    listOf(
      sqlString(0, token),
    ),
  )

  return rowIterator.singleOrNull {
    DbCookie(
      getCookieId(0),
      getInstant(1)!!,
      getAccountId(2),
      getString(3)!!,
      getString(4),
      getString(5),
    )
  }
}

context(connection: SqlConnection)
suspend fun insertCookie(
  created_at: Instant,
  account_id: AccountId,
  token: String,
  created_by_user_agent: String?,
  created_by_ip: String?,
): ULong {
  return connection.execute(
    """
    INSERT INTO Cookie(
      created_at,
      account_id,
      token,
      created_by_user_agent,
      created_by_ip
    )
    VALUES (
      $1,
      $2,
      $3,
      $4,
      $5
    )
    """,
    listOf(
      sqlInstant(0, created_at),
      sqlAccountId(1, account_id),
      sqlString(2, token),
      sqlString(3, created_by_user_agent),
      sqlString(4, created_by_ip),
    ),
  )
}

context(connection: SqlConnection)
suspend fun updateAccountIdByAccountId(
  targetAccountId: AccountId,
  sourceAccountId: AccountId,
): ULong {
  return connection.execute(
    """
    UPDATE Cookie
    SET account_id = $1
    WHERE account_id = $2
    """,
    listOf(
      sqlAccountId(0, targetAccountId),
      sqlAccountId(1, sourceAccountId),
    ),
  )
}
