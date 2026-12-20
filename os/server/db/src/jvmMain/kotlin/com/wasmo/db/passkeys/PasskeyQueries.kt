package com.wasmo.db.passkeys

import com.wasmo.db.accountId
import com.wasmo.db.decodeJson
import com.wasmo.db.passkeyId
import com.wasmo.db.sql
import com.wasmo.db.sqlJson
import com.wasmo.identifiers.AccountId
import com.wasmo.passkeys.RegistrationRecord
import kotlin.time.Instant
import wasmo.sql.get
import wasmo.sql.instant
import wasmo.sql.sql
import wasmo.sql.string
import wasmox.sql.list
import wasmox.sql.singleOrNull
import wit.wasmo.sql.v0_1_0.SqlConnection
import wit.wasmo.sql.v0_1_0.SqlRow

context(connection: SqlConnection)
suspend fun findPasskeyByPasskeyId(passkey_id: String): DbPasskey? {
  val rowIterator = connection.executeQuery(
    """
    SELECT
      id,
      created_at,
      account_id,
      passkey_id,
      aaguid,
      created_by_user_agent,
      created_by_ip,
      registration_record
    FROM Passkey
    WHERE passkey_id = $1
    """,
    listOf(
      passkey_id.sql,
    ),
  )

  return rowIterator.singleOrNull {
    getPasskey()
  }
}

context(connection: SqlConnection)
suspend fun findPasskeyByPasskeyIdAndAccountId(
  passkeyId: String,
  accountId: AccountId,
): DbPasskey? {
  val rowIterator = connection.executeQuery(
    """
    SELECT
      id,
      created_at,
      account_id,
      passkey_id,
      aaguid,
      created_by_user_agent,
      created_by_ip,
      registration_record
    FROM Passkey
    WHERE passkey_id = $1
      AND account_id = $2
    """,
    listOf(
      passkeyId.sql,
      accountId.sql,
    ),
  )

  return rowIterator.singleOrNull {
    DbPasskey(
      id = this[0]!!.passkeyId,
      createdAt = this[1]!!.instant,
      accountId = this[2]!!.accountId,
      passkeyId = this[3]!!.string,
      aaguid = this[4]!!.string,
      createdByUserAgent = this[5]?.string,
      createdByIp = this[6]?.string,
      registrationRecord = decodeJson<RegistrationRecord>(7),
    )
  }
}

context(connection: SqlConnection)
suspend fun findPasskeysByAccountId(
  accountId: AccountId,
): List<DbPasskey> {
  val rowIterator = connection.executeQuery(
    """
    SELECT
      id,
      created_at,
      account_id,
      passkey_id,
      aaguid,
      created_by_user_agent,
      created_by_ip,
      registration_record
    FROM Passkey
    WHERE account_id = $1
    """,
    listOf(
      accountId.sql,
    ),
  )
  return rowIterator.list {
    getPasskey()
  }
}

context(connection: SqlConnection)
suspend fun insertPasskey(
  createdAt: Instant,
  accountId: AccountId,
  passkeyId: String,
  aaguid: String,
  createdByUserAgent: String?,
  createdByIp: String?,
  registrationRecord: RegistrationRecord,
): ULong {
  return connection.execute(
    """
    INSERT INTO Passkey(
      created_at,
      account_id,
      passkey_id,
      aaguid,
      created_by_user_agent,
      created_by_ip,
      registration_record
    )
    VALUES (
      $1,
      $2,
      $3,
      $4,
      $5,
      $6,
      $7
    )
    """,
    listOf(
      createdAt.sql,
      accountId.sql,
      passkeyId.sql,
      aaguid.sql,
      createdByUserAgent?.sql,
      createdByIp?.sql,
      sqlJson<RegistrationRecord>(6, registrationRecord),
    ),
  )
}

private fun SqlRow.getPasskey(): DbPasskey = DbPasskey(
  id = this[0]!!.passkeyId,
  createdAt = this[1]!!.instant,
  accountId = this[2]!!.accountId,
  passkeyId = this[3]!!.string,
  aaguid = this[4]!!.string,
  createdByUserAgent = this[5]?.string,
  createdByIp = this[6]?.string,
  registrationRecord = decodeJson<RegistrationRecord>(7),
)
