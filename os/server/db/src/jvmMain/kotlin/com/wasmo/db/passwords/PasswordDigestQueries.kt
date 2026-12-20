package com.wasmo.db.passwords

import com.wasmo.db.accountId
import com.wasmo.db.passwordDigestId
import com.wasmo.db.sql
import com.wasmo.identifiers.AccountId
import com.wasmo.identifiers.PasswordDigest
import com.wasmo.identifiers.PasswordDigestId
import kotlin.time.Clock
import kotlinx.serialization.json.Json
import wasmo.sql.get
import wasmo.sql.instant
import wasmo.sql.sql
import wasmo.sql.string
import wasmox.sql.single
import wasmox.sql.singleOrNull
import wit.wasmo.sql.v0_1_0.SqlConnection

context(connection: SqlConnection)
suspend fun findPasswordDigestForAccount(accountId: AccountId): DbPasswordDigest? {
  val rowIterator = connection.executeQuery(
    """
      SELECT
        id,
        account_id,
        created_at,
        password_digest
      FROM PasswordDigest
      WHERE account_id = $1
    """.trimIndent(),
    listOf(
      accountId.sql,
    ),
  )
  return rowIterator.singleOrNull {
    DbPasswordDigest(
      id = this[0]!!.passwordDigestId,
      accountId = this[1]!!.accountId,
      createdAt = this[2]!!.instant,
      passwordDigest = Json.decodeFromString<PasswordDigest>(this[3]!!.string),
    )
  }
}

context(connection: SqlConnection)
suspend fun removePasswordDigest(accountId: AccountId) {
  connection.execute(
    "DELETE FROM Password WHERE account_id = $1",
    listOf(
      accountId.sql,
    ),
  )
}

context(connection: SqlConnection)
suspend fun insertPasswordDigest(
  clock: Clock,
  accountId: AccountId,
  passwordDigest: PasswordDigest,
): PasswordDigestId {
  val now = clock.now()
  val rowIterator = connection.executeQuery(
    """
    INSERT INTO PasswordDigest (
        account_id,
        created_at,
        password_digest
    ) VALUES (
        $1,
        $2,
        $3
    )
    ON CONFLICT (account_id) DO UPDATE SET
        created_at = EXCLUDED.created_at,
        password_digest = EXCLUDED.password_digest
    RETURNING id
    """.trimIndent(),
    listOf(
      accountId.sql,
      now.sql,
      Json.encodeToString(passwordDigest).sql,
    ),
  )
  return rowIterator.single {
    this[0]!!.passwordDigestId
  }
}

