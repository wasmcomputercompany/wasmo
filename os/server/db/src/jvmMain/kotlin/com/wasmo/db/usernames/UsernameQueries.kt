package com.wasmo.db.usernames

import com.wasmo.api.AccountSignInConfig
import com.wasmo.db.accountId
import com.wasmo.db.sql
import com.wasmo.db.usernameId
import com.wasmo.identifiers.AccountId
import com.wasmo.identifiers.UsernameSlug
import kotlin.time.Instant
import wasmo.sql.SqlError
import wasmo.sql.SqlException
import wasmo.sql.bool
import wasmo.sql.get
import wasmo.sql.instant
import wasmo.sql.sql
import wasmo.sql.string
import wasmox.sql.SqlTransaction
import wasmox.sql.list
import wasmox.sql.singleOrNull
import wit.wasmo.sql.v0_1_0.SqlConnection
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
      createdAt.sql,
      accountId.sql,
      usernameSlug.value.sql,
      usernameSlug.normalizedValue.sql,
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
    deletedAt.sql,
    accountId.sql,
    username.value.sql,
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
      accountId.sql,
      1L.sql,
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
      username.sql,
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
      username.sql,
    ),
  )
  return rowIterator.singleOrNull {
    this[0]!!.accountId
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
      limit.sql,
    )
  )
  return rowIterator.list {
    getUsernameAndSignInConfig()
  }.associate({ it })
}

private fun SqlRow.getUsernameAndSignInConfig(): Pair<DbUsername, AccountSignInConfig> =
  this.getUsername() to AccountSignInConfig(isPasswordRequired = this[6]!!.bool)

private fun SqlRow.getUsername(): DbUsername =
  DbUsername(
    id = this[0]!!.usernameId,
    createdAt = this[1]!!.instant,
    accountId = this[2]!!.accountId,
    username = UsernameSlug(this[3]!!.string),
    deletedAt = this[5]?.instant,
  ).also {
    val normalizedValue = this[4]?.string
    check(normalizedValue == it.username.normalizedValue) {
      // This indicates a programming error on the Wasmo side.
      // It means that our normalization algorithm has changed and that we ought to create a DB
      // migration step that updates the normalized_values of the usernames in the DB
      // (perhapsy by copying them to a new table and deleting the old one).
      "DB persistent state is inconsistent: Username '${it.username.value}' " +
        "normalizes to '${it.username.normalizedValue}', but DB has '$normalizedValue'"
    }
  }
