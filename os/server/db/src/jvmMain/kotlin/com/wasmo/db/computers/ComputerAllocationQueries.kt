package com.wasmo.db.computers

import com.wasmo.db.getComputerId
import com.wasmo.db.getStripeCustomerId
import com.wasmo.db.getSubscriptionPeriodId
import com.wasmo.db.sqlComputerId
import com.wasmo.db.sqlStripeCustomerId
import com.wasmo.db.sqlSubscriptionPeriodId
import com.wasmo.identifiers.ComputerId
import com.wasmo.identifiers.StripeCustomerId
import com.wasmo.identifiers.SubscriptionPeriodId
import kotlin.time.Instant
import wasmo.sql.SqlConnection
import wasmo.sql.getInstant
import wasmo.sql.getS32
import wasmo.sql.getString
import wasmo.sql.sqlInstant
import wasmo.sql.sqlS32
import wasmo.sql.sqlS64
import wasmo.sql.sqlString
import wasmox.sql.singleOrNull

context(connection: SqlConnection)
suspend fun findSubscriptionPeriodByStripeSubscriptionId(
  stripe_subscription_id: String,
  limit: Long,
): DbSubscriptionPeriod? {
  val rowIterator = connection.executeQuery(
    """
    SELECT
      id,
      created_at,
      version,
      stripe_customer_id,
      stripe_subscription_id,
      computer_id,
      active_start,
      active_end
    FROM SubscriptionPeriod
    WHERE stripe_subscription_id = $1
    ORDER BY active_start DESC
    LIMIT $2
    """,
    listOf(
      sqlString(0, stripe_subscription_id),
      sqlS64(1, limit),
    ),
  )

  return rowIterator.singleOrNull {
    DbSubscriptionPeriod(
      getSubscriptionPeriodId(0),
      getInstant(1)!!,
      getS32(2)!!,
      getStripeCustomerId(3),
      getString(4)!!,
      getComputerId(5),
      getInstant(6)!!,
      getInstant(7)!!,
    )
  }
}

context(connection: SqlConnection)
suspend fun insertSubscriptionPeriod(
  created_at: Instant,
  version: Int,
  stripe_customer_id: StripeCustomerId,
  stripe_subscription_id: String,
  computer_id: ComputerId,
  active_start: Instant,
  active_end: Instant,
): ULong {
  return connection.execute(
    """
    INSERT INTO SubscriptionPeriod(
      created_at,
      version,
      stripe_customer_id,
      stripe_subscription_id,
      computer_id,
      active_start,
      active_end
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
      sqlInstant(0, created_at),
      sqlS32(1, version),
      sqlStripeCustomerId(2, stripe_customer_id),
      sqlString(3, stripe_subscription_id),
      sqlComputerId(4, computer_id),
      sqlInstant(5, active_start),
      sqlInstant(6, active_end),
    ),
  )
}

context(connection: SqlConnection)
suspend fun truncateSubscriptionPeriod(
  new_version: Int,
  active_end: Instant,
  expected_version: Int,
  id: SubscriptionPeriodId,
): ULong {
  return connection.execute(
    """
    UPDATE SubscriptionPeriod
    SET
      version = $1,
      active_end = $2
    WHERE
      version = $3 AND
      id = $4
    """,
    listOf(
      sqlS32(0, new_version),
      sqlInstant(1, active_end),
      sqlS32(2, expected_version),
      sqlSubscriptionPeriodId(3, id),
    ),
  )
}
