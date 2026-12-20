package com.wasmo.db.emails

import com.wasmo.db.getAccountId
import com.wasmo.db.getLinkedEmailAddressId
import com.wasmo.db.sqlAccountId
import com.wasmo.identifiers.AccountId
import kotlin.time.Instant
import wasmo.sql.SqlConnection
import wasmo.sql.getBool
import wasmo.sql.getInstant
import wasmo.sql.getString
import wasmo.sql.sqlBool
import wasmo.sql.sqlInstant
import wasmo.sql.sqlString
import wasmox.sql.list
import wasmox.sql.singleOrNull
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
      sqlInstant(0, createdAt),
      sqlAccountId(1, accountId),
      sqlString(2, emailAddress),
      sqlBool(3, active),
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
      sqlString(0, emailAddress),
      sqlBool(1, true),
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
      sqlAccountId(0, accountId),
    ),
  )
  return rowIterator.list {
    getLinkedEmailAddress()
  }
}

private fun SqlRow.getLinkedEmailAddress() = DbLinkedEmailAddress(
  id = getLinkedEmailAddressId(0),
  createdAt = getInstant(1)!!,
  accountId = getAccountId(2),
  emailAddress = getString(3)!!,
  active = getBool(4)!!,
)
