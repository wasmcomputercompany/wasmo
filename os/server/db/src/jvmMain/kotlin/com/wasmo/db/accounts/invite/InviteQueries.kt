package com.wasmo.db.accounts.invite

import com.wasmo.db.accountId
import com.wasmo.db.inviteId
import com.wasmo.db.sql
import com.wasmo.identifiers.AccountId
import com.wasmo.identifiers.InviteId
import kotlin.time.Instant
import wasmo.sql.get
import wasmo.sql.instant
import wasmo.sql.s64
import wasmo.sql.sql
import wasmo.sql.string
import wasmox.sql.singleOrNull
import wit.wasmo.sql.v0_1_0.SqlConnection

context(connection: SqlConnection)
suspend fun findInvitesByClaimedBy(
  claimedBy: AccountId?,
  limit: Long,
): DbInvite? {
  val rowIterator = connection.executeQuery(
    """
    SELECT
      Invite.id,
      Invite.created_at,
      Invite.created_by,
      Invite.version,
      Invite.code,
      Invite.claimed_at,
      Invite.claimed_by
    FROM Invite
    WHERE claimed_by ${if (claimedBy == null) "IS" else "="} $1
    LIMIT $2
    """,
    listOf(
      claimedBy?.sql,
      limit.sql,
    ),
  )
  return rowIterator.singleOrNull {
    DbInvite(
      id = this[0]!!.inviteId,
      createdAt = this[1]!!.instant,
      createdBy = this[2]!!.accountId,
      version = this[3]!!.s64,
      code = this[4]!!.string,
      claimedAt = this[5]?.instant,
      claimedBy = this[6]?.accountId,
    )
  }
}

context(connection: SqlConnection)
suspend fun findInvitesByCode(code: String): DbInvite? {
  val rowIterator = connection.executeQuery(
    """
    SELECT
      id,
      created_at,
      created_by,
      version,
      code,
      claimed_at,
      claimed_by
    FROM Invite
    WHERE code = $1
    """,
    listOf(
      code.sql,
    ),
  )

  return rowIterator.singleOrNull {
    DbInvite(
      id = this[0]!!.inviteId,
      createdAt = this[1]!!.instant,
      createdBy = this[2]!!.accountId,
      version = this[3]!!.s64,
      code = this[4]!!.string,
      claimedAt = this[5]?.instant,
      claimedBy = this[6]?.accountId,
    )
  }
}

context(connection: SqlConnection)
suspend fun insertInvite(
  createdAt: Instant,
  createdBy: AccountId,
  version: Int,
  code: String,
): ULong {
  return connection.execute(
    """
    INSERT INTO Invite(
      created_at,
      created_by,
      version,
      code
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
      createdBy.sql,
      version.sql,
      code.sql,
    ),
  )
}

context(connection: SqlConnection)
suspend fun claimInvite(
  newVersion: Long,
  claimedAt: Instant?,
  claimedBy: AccountId?,
  expectedVersion: Long,
  id: InviteId,
): ULong {
  return connection.execute(
    """
    UPDATE Invite
    SET
      version = $1,
      claimed_at = $2,
      claimed_by = $3
    WHERE
      version = $4 AND
      id = $5
    """,
    listOf(
      newVersion.sql,
      claimedAt?.sql,
      claimedBy?.sql,
      expectedVersion.sql,
      id.sql,
    ),
  )
}
