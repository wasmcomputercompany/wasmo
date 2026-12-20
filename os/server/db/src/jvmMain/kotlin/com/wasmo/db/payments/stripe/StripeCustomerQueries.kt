package com.wasmo.db.payments.stripe

import com.wasmo.db.sql
import com.wasmo.db.stripeCustomerId
import com.wasmo.identifiers.StripeCustomerId
import kotlin.time.Instant
import wasmo.sql.get
import wasmo.sql.instant
import wasmo.sql.s32
import wasmo.sql.sql
import wasmo.sql.string
import wasmox.sql.single
import wasmox.sql.singleOrNull
import wit.wasmo.sql.v0_1_0.SqlConnection

context(connection: SqlConnection)
suspend fun insertStripeCustomer(
  createdAt: Instant,
  version: Int,
  stripeCustomerId: String,
  name: String,
  email: String,
  country: String,
  postalCode: String,
): StripeCustomerId {
  val rowIterator = connection.executeQuery(
    """
    INSERT INTO StripeCustomer(
      created_at,
      version,
      stripe_customer_id,
      name,
      email,
      country,
      postal_code
    )
    VALUES (
      $1,
      $2,
      $3,
      $4,
      $5,
      $6,
      $7
    ) RETURNING id
    """,
    listOf(
      createdAt.sql,
      version.sql,
      stripeCustomerId.sql,
      name.sql,
      email.sql,
      country.sql,
      postalCode.sql,
    ),
  )
  return rowIterator.single {
    this[0]!!.stripeCustomerId
  }
}

context(connection: SqlConnection)
suspend fun findStripeCustomerByStripeCustomerId(
  stripeCustomerId: String,
): DbStripeCustomer? {
  val rowIterator = connection.executeQuery(
    """
    SELECT
      id,
      created_at,
      version,
      stripe_customer_id,
      name,
      email,
      country,
      postal_code
    FROM StripeCustomer
    WHERE stripe_customer_id = $1
    """,
    listOf(
      stripeCustomerId.sql,
    ),
  )
  return rowIterator.singleOrNull {
    DbStripeCustomer(
      this[0]!!.stripeCustomerId,
      this[1]!!.instant,
      this[2]!!.s32,
      this[3]!!.string,
      this[4]!!.string,
      this[5]!!.string,
      this[6]!!.string,
      this[7]!!.string,
    )
  }
}

context(connection: SqlConnection)
suspend fun updateStripeCustomer(
  newVersion: Int,
  name: String,
  email: String,
  country: String,
  postalCode: String,
  expectedVersion: Int,
  id: StripeCustomerId,
): ULong {
  return connection.execute(
    """
    UPDATE StripeCustomer
    SET
      version = $1,
      name = $2,
      email = $3,
      country = $4,
      postal_code = $5
    WHERE
      version = $6 AND
      id = $7
    """,
    listOf(
      newVersion.sql,
      name.sql,
      email.sql,
      country.sql,
      postalCode.sql,
      expectedVersion.sql,
      id.sql,
    ),
  )
}
