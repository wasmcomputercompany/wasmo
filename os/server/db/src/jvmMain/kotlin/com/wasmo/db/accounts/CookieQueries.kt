package com.wasmo.db.accounts

import com.wasmo.db.accountId
import com.wasmo.db.cookieId
import com.wasmo.db.sql
import com.wasmo.identifiers.AccountId
import kotlin.time.Instant
import wasmo.sql.get
import wasmo.sql.instant
import wasmo.sql.sql
import wasmo.sql.string
import wasmox.sql.singleOrNull
import wit.wasmo.sql.v0_1_0.SqlConnection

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
      token.sql,
    ),
  )

  return rowIterator.singleOrNull {
    DbCookie(
      this[0]!!.cookieId,
      this[1]!!.instant,
      this[2]!!.accountId,
      this[3]!!.string,
      this[4]?.string,
      this[5]?.string,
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
      created_at.sql,
      account_id.sql,
      token.sql,
      created_by_user_agent?.sql,
      created_by_ip?.sql,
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
      targetAccountId.sql,
      sourceAccountId.sql,
    ),
  )
}
