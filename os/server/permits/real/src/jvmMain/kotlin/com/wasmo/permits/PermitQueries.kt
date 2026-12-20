package com.wasmo.permits

import com.wasmo.db.permitId
import com.wasmo.identifiers.PermitId
import com.wasmo.identifiers.PermitType
import kotlin.time.Instant
import wasmo.sql.get
import wasmo.sql.instant
import wasmo.sql.s64
import wasmo.sql.sql
import wasmo.sql.string
import wasmox.sql.list
import wasmox.sql.single
import wasmox.sql.singleOrNull
import wit.wasmo.sql.v0_1_0.SqlConnection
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
      type.value.sql,
      value.sql,
      (now - rateLimit.duration).sql,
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
      type.value.sql,
      value.sql,
      1.sql,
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
      type.value.sql,
      value.sql,
      count.sql,
      serialNumber.sql,
      acquireAt.sql,
    ),
  )

  return rowIterator.single {
    this[0]!!.permitId
  }
}

private fun SqlRow.getPermit() = DbPermit(
  id = this[0]!!.permitId,
  type = PermitType(this[1]!!.string),
  value = this[2]!!.string,
  count = this[3]!!.s64,
  serialNumber = this[4]!!.s64,
  acquireAt = this[5]!!.instant,
)
