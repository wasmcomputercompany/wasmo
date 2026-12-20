package com.wasmo.db.payments.stripe

import com.wasmo.db.getStripeCustomerId
import com.wasmo.db.sqlStripeCustomerId
import com.wasmo.identifiers.StripeCustomerId
import kotlin.time.Instant
import wasmo.sql.SqlConnection
import wasmo.sql.getInstant
import wasmo.sql.getS32
import wasmo.sql.getString
import wasmo.sql.sqlInstant
import wasmo.sql.sqlS32
import wasmo.sql.sqlString
import wasmox.sql.single
import wasmox.sql.singleOrNull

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
      sqlInstant(0, createdAt),
      sqlS32(1, version),
      sqlString(2, stripeCustomerId),
      sqlString(3, name),
      sqlString(4, email),
      sqlString(5, country),
      sqlString(6, postalCode),
    ),
  )
  return rowIterator.single {
    getStripeCustomerId(0)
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
      sqlString(0, stripeCustomerId),
    ),
  )
  return rowIterator.singleOrNull {
    DbStripeCustomer(
      getStripeCustomerId(0),
      getInstant(1)!!,
      getS32(2)!!,
      getString(3)!!,
      getString(4)!!,
      getString(5)!!,
      getString(6)!!,
      getString(7)!!,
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
      sqlS32(0, newVersion),
      sqlString(1, name),
      sqlString(2, email),
      sqlString(3, country),
      sqlString(4, postalCode),
      sqlS32(5, expectedVersion),
      sqlStripeCustomerId(6, id),
    ),
  )
}
