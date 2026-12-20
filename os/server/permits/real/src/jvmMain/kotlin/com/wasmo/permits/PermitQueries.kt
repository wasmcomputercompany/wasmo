package com.wasmo.permits

import com.wasmo.db.getPermitId
import com.wasmo.identifiers.PermitId
import com.wasmo.identifiers.PermitType
import kotlin.time.Instant
import wasmo.sql.SqlConnection
import wasmo.sql.getInstant
import wasmo.sql.getS64
import wasmo.sql.getString
import wasmo.sql.sqlInstant
import wasmo.sql.sqlS32
import wasmo.sql.sqlS64
import wasmo.sql.sqlString
import wasmox.sql.list
import wasmox.sql.single
import wasmox.sql.singleOrNull
import wit.wasmo.sql.v0_1_0.SqlRow

/**
 * Returns up to [RateLimit.count] permits since `(now - [RateLimit.duration])`. If this result is
 * fewer than [RateLimit.count], a permit should be acquired. Otherwise, no permit is available.
 */
context(connection: SqlConnection)
suspend fun selectPrecedingPermits(
  now: Instant,
  type: PermitType,
  value: String,
  rateLimit: RateLimit,
): List<DbPermit> {
  val rowIterator = connection.executeQuery(
    """
    SELECT
      id,
      type,
      value,
      count,
      serial_number,
      acquire_at
    FROM Permit
    WHERE
      type = $1 AND
      value = $2 AND
      acquire_at > $3
    ORDER BY
      serial_number DESC
    """,
    listOf(
      sqlString(0, type.value),
      sqlString(1, value),
      sqlInstant(2, now - rateLimit.duration),
    ),
  )

  return rowIterator.list {
    getPermit()
  }
}

context(connection: SqlConnection)
suspend fun selectLatestPermit(
  type: PermitType,
  value: String,
): DbPermit? {
  val rowIterator = connection.executeQuery(
    """
    SELECT
      id,
      type,
      value,
      count,
      serial_number,
      acquire_at
    FROM Permit
    WHERE
      type = $1 AND
      value = $2
    ORDER BY
      serial_number DESC
    LIMIT $3
    """,
    listOf(
      sqlString(0, type.value),
      sqlString(1, value),
      sqlS32(2, 1),
    ),
  )

  return rowIterator.singleOrNull {
    getPermit()
  }
}

context(connection: SqlConnection)
suspend fun insertPermit(
  type: PermitType,
  value: String,
  count: Long,
  serialNumber: Long,
  acquireAt: Instant,
): PermitId {
  val rowIterator = connection.executeQuery(
    """
    INSERT INTO Permit(
      type,
      value,
      count,
      serial_number,
      acquire_at
    )
    VALUES (
      $1,
      $2,
      $3,
      $4,
      $5
    ) RETURNING id
    """,
    listOf(
      sqlString(0, type.value),
      sqlString(1, value),
      sqlS64(2, count),
      sqlS64(3, serialNumber),
      sqlInstant(4, acquireAt),
    ),
  )

  return rowIterator.single {
    getPermitId(0)
  }
}

private fun SqlRow.getPermit() = DbPermit(
  id = getPermitId(0),
  type = PermitType(getString(1)!!),
  value = getString(2)!!,
  count = getS64(3)!!,
  serialNumber = getS64(4)!!,
  acquireAt = getInstant(5)!!,
)
