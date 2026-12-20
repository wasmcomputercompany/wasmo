package com.wasmo.db.emails

import com.wasmo.db.accountId
import com.wasmo.db.linkedEmailAddressId
import com.wasmo.db.sql
import com.wasmo.identifiers.AccountId
import kotlin.time.Instant
import wasmo.sql.bool
import wasmo.sql.get
import wasmo.sql.instant
import wasmo.sql.sql
import wasmo.sql.string
import wasmox.sql.list
import wasmox.sql.singleOrNull
import wit.wasmo.sql.v0_1_0.SqlConnection
import wit.wasmo.sql.v0_1_0.SqlRow

context(connection: SqlConnection)
suspend fun insertLinkedEmailAddress(
  createdAt: Instant,
  accountId: AccountId,
  emailAddress: String,
  active: Boolean,
): ULong {
  return connection.execute(
    """
    INSERT INTO LinkedEmailAddress(
      created_at,
      account_id,
      email_address,
      active
    )
    VALUES (
      $1,
      $2,
      $3,
      $4
    )
    """,
    listOf(
      createdAt.sql,
      accountId.sql,
      emailAddress.sql,
      active.sql,
    ),
  )
}

context(connection: SqlConnection)
suspend fun selectLinkedEmailAddressOrNull(
  emailAddress: String,
): DbLinkedEmailAddress? {
  val rowIterator = connection.executeQuery(
    """
    SELECT
      id,
      created_at,
      account_id,
      email_address,
      active
    FROM LinkedEmailAddress
    WHERE
      email_address = $1 AND
      active = $2
    """,
    listOf(
      emailAddress.sql,
      true.sql,
    ),
  )

  return rowIterator.singleOrNull {
    getLinkedEmailAddress()
  }
}

context(connection: SqlConnection)
suspend fun findLinkedEmailAddresses(
  accountId: AccountId,
): List<DbLinkedEmailAddress> {
  val rowIterator = connection.executeQuery(
    """
    SELECT
      id,
      created_at,
      account_id,
      email_address,
      active
    FROM LinkedEmailAddress
    WHERE account_id = $1
    ORDER BY created_at
    """,
    listOf(
      accountId.sql,
    ),
  )
  return rowIterator.list {
    getLinkedEmailAddress()
  }
}

private fun SqlRow.getLinkedEmailAddress() = DbLinkedEmailAddress(
  id = this[0]!!.linkedEmailAddressId,
  createdAt = this[1]!!.instant,
  accountId = this[2]!!.accountId,
  emailAddress = this[3]!!.string,
  active = this[4]!!.bool,
)
