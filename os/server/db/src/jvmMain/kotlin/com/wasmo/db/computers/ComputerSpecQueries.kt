package com.wasmo.db.computers

import com.wasmo.db.getAccountId
import com.wasmo.db.getComputerIdOrNull
import com.wasmo.db.getComputerSlug
import com.wasmo.db.getComputerSpecId
import com.wasmo.db.sqlAccountId
import com.wasmo.db.sqlComputerId
import com.wasmo.db.sqlComputerSlug
import com.wasmo.db.sqlComputerSpecId
import com.wasmo.identifiers.AccountId
import com.wasmo.identifiers.ComputerId
import com.wasmo.identifiers.ComputerSlug
import com.wasmo.identifiers.ComputerSpecId
import kotlin.time.Instant
import wasmo.sql.SqlConnection
import wasmo.sql.getInstant
import wasmo.sql.getS64
import wasmo.sql.getString
import wasmo.sql.sqlInstant
import wasmo.sql.sqlS64
import wasmo.sql.sqlString
import wasmox.sql.single
import wasmox.sql.singleOrNull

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
      sqlString(0, token),
    ),
  )

  return rowIterator.singleOrNull {
    DbComputerSpec(
      getComputerSpecId(0),
      getInstant(1)!!,
      getS64(2)!!,
      getAccountId(3),
      getString(4)!!,
      getComputerSlug(5),
      getComputerIdOrNull(6),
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
      sqlInstant(0, created_at),
      sqlS64(1, version),
      sqlAccountId(2, account_id),
      sqlString(3, token),
      sqlComputerSlug(4, slug),
    ),
  )
  return rowIterator.single {
    getComputerSpecId(0)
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
      sqlS64(0, new_version),
      sqlComputerId(1, computer_id),
      sqlS64(2, expected_version),
      sqlComputerSpecId(3, id),
    ),
  )
}
