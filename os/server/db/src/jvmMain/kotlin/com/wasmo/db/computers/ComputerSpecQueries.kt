package com.wasmo.db.computers

import com.wasmo.db.accountId
import com.wasmo.db.computerId
import com.wasmo.db.computerSlug
import com.wasmo.db.computerSpecId
import com.wasmo.db.sql
import com.wasmo.identifiers.AccountId
import com.wasmo.identifiers.ComputerId
import com.wasmo.identifiers.ComputerSlug
import com.wasmo.identifiers.ComputerSpecId
import kotlin.time.Instant
import wasmo.sql.get
import wasmo.sql.instant
import wasmo.sql.s64
import wasmo.sql.sql
import wasmo.sql.string
import wasmox.sql.single
import wasmox.sql.singleOrNull
import wit.wasmo.sql.v0_1_0.SqlConnection

context(connection: SqlConnection)
suspend fun selectComputerSpecByToken(token: String): DbComputerSpec? {
  val rowIterator = connection.executeQuery(
    """
    SELECT
      ComputerSpec.id,
      ComputerSpec.created_at,
      ComputerSpec.version,
      ComputerSpec.account_id,
      ComputerSpec.token,
      ComputerSpec.slug,
      ComputerSpec.computer_id
    FROM ComputerSpec
    WHERE token = $1
    LIMIT 1
    """,
    listOf(
      token.sql,
    ),
  )

  return rowIterator.singleOrNull {
    DbComputerSpec(
      id = this[0]!!.computerSpecId,
      createdAt = this[1]!!.instant,
      version = this[2]!!.s64,
      accountId = this[3]!!.accountId,
      token = this[4]!!.string,
      slug = this[5]!!.computerSlug,
      computerId = this[6]?.computerId,
    )
  }
}

context(connection: SqlConnection)
suspend fun insertComputerSpec(
  created_at: Instant,
  version: Long,
  account_id: AccountId,
  token: String,
  slug: ComputerSlug,
): ComputerSpecId {
  val rowIterator = connection.executeQuery(
    """
    INSERT INTO ComputerSpec(
      created_at,
      version,
      account_id,
      token,
      slug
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
      created_at.sql,
      version.sql,
      account_id.sql,
      token.sql,
      slug.sql,
    ),
  )
  return rowIterator.single {
    this[0]!!.computerSpecId
  }
}

context(connection: SqlConnection)
suspend fun linkComputer(
  new_version: Long,
  computer_id: ComputerId?,
  expected_version: Long,
  id: ComputerSpecId,
): ULong {
  return connection.execute(
    """
    UPDATE ComputerSpec
    SET
      version = $1,
      computer_id = $2
    WHERE
      version = $3 AND
      id = $4
    """,
    listOf(
      new_version.sql,
      computer_id?.sql,
      expected_version.sql,
      id.sql,
    ),
  )
}
