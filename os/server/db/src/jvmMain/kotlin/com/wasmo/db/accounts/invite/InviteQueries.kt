package com.wasmo.db.accounts.invite

import com.wasmo.db.getAccountId
import com.wasmo.db.getAccountIdOrNull
import com.wasmo.db.getInviteId
import com.wasmo.db.sqlAccountId
import com.wasmo.db.sqlInviteId
import com.wasmo.identifiers.AccountId
import com.wasmo.identifiers.InviteId
import kotlin.time.Instant
import wasmo.sql.SqlConnection
import wasmo.sql.getInstant
import wasmo.sql.getS64
import wasmo.sql.getString
import wasmo.sql.sqlInstant
import wasmo.sql.sqlS32
import wasmo.sql.sqlS64
import wasmo.sql.sqlString
import wasmox.sql.singleOrNull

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
      sqlAccountId(0, claimedBy),
      sqlS64(1, limit),
    ),
  )
  return rowIterator.singleOrNull {
    DbInvite(
      id = getInviteId(0),
      createdAt = getInstant(1)!!,
      createdBy = getAccountId(2),
      version = getS64(3)!!,
      code = getString(4)!!,
      claimedAt = getInstant(5),
      claimedBy = getAccountIdOrNull(6),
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
      sqlString(0, code),
    ),
  )

  return rowIterator.singleOrNull {
    DbInvite(
      id = getInviteId(0),
      createdAt = getInstant(1)!!,
      createdBy = getAccountId(2),
      version = getS64(3)!!,
      code = getString(4)!!,
      claimedAt = getInstant(5),
      claimedBy = getAccountIdOrNull(6),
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
      sqlInstant(0, createdAt),
      sqlAccountId(1, createdBy),
      sqlS32(2, version),
      sqlString(3, code),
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
      sqlS64(0, newVersion),
      sqlInstant(1, claimedAt),
      sqlAccountId(2, claimedBy),
      sqlS64(3, expectedVersion),
      sqlInviteId(4, id),
    ),
  )
}
