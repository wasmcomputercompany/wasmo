package com.wasmo.db.usernames

import com.wasmo.api.AccountSignInConfig
import com.wasmo.db.getAccountId
import com.wasmo.db.getUsernameId
import com.wasmo.db.sqlAccountId
import com.wasmo.db.sqlUsername
import com.wasmo.identifiers.AccountId
import com.wasmo.identifiers.UsernameSlug
import kotlin.time.Instant
import wasmo.sql.SqlConnection
import wasmo.sql.SqlError
import wasmo.sql.SqlException
import wasmo.sql.getBool
import wasmo.sql.getInstant
import wasmo.sql.getString
import wasmo.sql.sqlInstant
import wasmo.sql.sqlS64
import wasmo.sql.sqlString
import wasmox.sql.SqlTransaction
import wasmox.sql.list
import wasmox.sql.singleOrNull
import wit.wasmo.sql.v0_1_0.SqlRow

context(connection: SqlConnection)
suspend fun insertUsername(
  createdAt: Instant,
  accountId: AccountId,
  usernameSlug: UsernameSlug,
): ULong {
  return connection.execute(
    """
    INSERT INTO Username(
      created_at,
      account_id,
      username,
      normalized_value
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
      sqlString(2, usernameSlug.value),
      sqlString(3, usernameSlug.normalizedValue),
    ),
  )
}

/**
 * Deletes [replacedUsername] at [replacedAt] and inserts a new
 * [replacementUsername] row for the same [accountId], created at [replacedAt].
 *
 * @throws SqlException if [replacedUsername] is not found, doesn't belong to the given
 *      account, or is already deleted.
 */
context(sqlTransaction: SqlTransaction)
suspend fun replaceUsername(
  replacedAt: Instant,
  accountId: AccountId,
  replacedUsername: UsernameSlug,
  replacementUsername: UsernameSlug,
): ULong {
  val rowsAffectedByDelete = deleteUsername(
    deletedAt = replacedAt,
    accountId = accountId,
    username = replacedUsername,
  )
  if (rowsAffectedByDelete == 0UL) {
    throw SqlException(
      SqlError(
        "Failed to delete username $replacedUsername for accountId $accountId",
      ),
    )
  }
  val rowsAffectedByInsert = insertUsername(
    createdAt = replacedAt,
    accountId = accountId,
    usernameSlug = replacementUsername,
  )
  return rowsAffectedByInsert + rowsAffectedByDelete
}

/**
 * Marks [username] for the given [accountId] as deleted at [deletedAt].
 * Deletion is meant to be permanent, but we might some dayy want to offer
 * un-deletion/reuse to the account originally owning the username.
 */
context(connection: SqlConnection)
private suspend fun deleteUsername(
  deletedAt: Instant,
  accountId: AccountId,
  username: UsernameSlug,
): ULong = connection.execute(
  """
  UPDATE Username
  SET deleted_at = $1
  WHERE account_id = $2 AND username = $3 AND deleted_at IS NULL
  """.trimIndent(),
  listOf(
    sqlInstant(0, deletedAt),
    sqlAccountId(1, accountId),
    sqlString(2, username.value),
  ),
)

context(connection: SqlConnection)
suspend fun findUsernameOrNull(
  accountId: AccountId,
): DbUsername? {
  val rowIterator = connection.executeQuery(
    """
    SELECT
      id,
      created_at,
      account_id,
      username,
      normalized_value,
      deleted_at
    FROM Username
    WHERE account_id = $1 AND deleted_at IS NULL
    ORDER BY created_at ASC
    LIMIT $2
    """,
    listOf(
      sqlAccountId(0, accountId),
      sqlS64(1, 1),
    ),
  )
  return rowIterator.singleOrNull {
    getUsername()
  }
}

context(connection: SqlConnection)
suspend fun selectLinkedUsernameOrNull(
  username: UsernameSlug,
): DbUsername? =
  selectLinkedUsernameOrNullAllowDeleted(username)?.takeIf { it.deletedAt == null }

context(connection: SqlConnection)
suspend fun selectLinkedUsernameOrNullAllowDeleted(
  username: UsernameSlug,
): DbUsername? {
  val rowIterator = connection.executeQuery(
    """
    SELECT
      id,
      created_at,
      account_id,
      username,
      normalized_value,
      deleted_at
    FROM Username
    WHERE username = $1
    LIMIT 1
    """,
    listOf(
      sqlUsername(0, username),
    ),
  )
  return rowIterator.singleOrNull {
    getUsername()
  }
}

context(connection: SqlConnection)
suspend fun findAccountId(
  username: UsernameSlug,
): AccountId? {
  val rowIterator = connection.executeQuery(
    """
      SELECT account_id
      FROM Username
      WHERE username = $1
      LIMIT 1
    """.trimIndent(),
    listOf(
      sqlUsername(0, username),
    ),
  )
  return rowIterator.singleOrNull {
    getAccountId(0)
  }
}

context(connection: SqlConnection)
suspend fun findUsernamesThatCanSignIn(
  limit: Long = Long.MAX_VALUE,
): Map<DbUsername, AccountSignInConfig> {
  val rowIterator = connection.executeQuery(
    """
    SELECT
      u.id,
      u.created_at,
      u.account_id,
      u.username,
      u.normalized_value,
      u.deleted_at,
      p.id IS NOT NULL AS has_password
    FROM Username u
    LEFT JOIN PasswordDigest p
    ON u.account_id = p.account_id
    WHERE deleted_at IS NULL
    ORDER BY username ASC
    LIMIT $1
    """,
    listOf(
      sqlS64(0, limit),
    )
  )
  return rowIterator.list {
    getUsernameAndSignInConfig()
  }.associate({ it })
}

private fun SqlRow.getUsernameAndSignInConfig(): Pair<DbUsername, AccountSignInConfig> =
  this.getUsername() to AccountSignInConfig(isPasswordRequired = getBool(6)!!)

private fun SqlRow.getUsername(): DbUsername =
  DbUsername(
    id = getUsernameId(0),
    createdAt = getInstant(1)!!,
    accountId = getAccountId(2),
    username = UsernameSlug(getString(3)!!),
    deletedAt = getInstant(5),
  ).also {
    val normalizedValue = getString(4)
    check(normalizedValue == it.username.normalizedValue) {
      // This indicates a programming error on the Wasmo side.
      // It means that our normalization algorithm has changed and that we ought to create a DB
      // migration step that updates the normalized_values of the usernames in the DB
      // (perhapsy by copying them to a new table and deleting the old one).
      "DB persistent state is inconsistent: Username '${it.username.value}' " +
        "normalizes to '${it.username.normalizedValue}', but DB has '$normalizedValue'"
    }
  }
