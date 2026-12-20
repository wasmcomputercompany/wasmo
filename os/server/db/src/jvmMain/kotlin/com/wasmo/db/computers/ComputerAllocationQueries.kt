package com.wasmo.db.computers

import com.wasmo.db.computerId
import com.wasmo.db.sql
import com.wasmo.db.stripeCustomerId
import com.wasmo.db.subscriptionPeriodId
import com.wasmo.identifiers.ComputerId
import com.wasmo.identifiers.StripeCustomerId
import com.wasmo.identifiers.SubscriptionPeriodId
import kotlin.time.Instant
import wasmo.sql.get
import wasmo.sql.instant
import wasmo.sql.s32
import wasmo.sql.sql
import wasmo.sql.string
import wasmox.sql.singleOrNull
import wit.wasmo.sql.v0_1_0.SqlConnection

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
      stripe_subscription_id.sql,
      limit.sql,
    ),
  )

  return rowIterator.singleOrNull {
    DbSubscriptionPeriod(
      id = this[0]!!.subscriptionPeriodId,
      createdAt = this[1]!!.instant,
      version = this[2]!!.s32,
      stripeCustomerId = this[3]!!.stripeCustomerId,
      stripeSubscriptionId = this[4]!!.string,
      computerId = this[5]!!.computerId,
      activeStart = this[6]!!.instant,
      activeEnd = this[7]!!.instant,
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
      created_at.sql,
      version.sql,
      stripe_customer_id.sql,
      stripe_subscription_id.sql,
      computer_id.sql,
      active_start.sql,
      active_end.sql,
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
      new_version.sql,
      active_end.sql,
      expected_version.sql,
      id.sql,
    ),
  )
}
