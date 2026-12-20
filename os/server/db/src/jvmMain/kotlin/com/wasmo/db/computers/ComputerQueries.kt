package com.wasmo.db.computers

import com.wasmo.db.accountId
import com.wasmo.db.computerAccessId
import com.wasmo.db.computerId
import com.wasmo.db.computerSlug
import com.wasmo.db.sql
import com.wasmo.db.userId
import com.wasmo.identifiers.AccountId
import com.wasmo.identifiers.ComputerAccessId
import com.wasmo.identifiers.ComputerId
import com.wasmo.identifiers.ComputerSlug
import com.wasmo.identifiers.UserId
import kotlin.time.Instant
import wasmo.sql.get
import wasmo.sql.instant
import wasmo.sql.s64
import wasmo.sql.sql
import wasmox.sql.list
import wasmox.sql.single
import wasmox.sql.singleOrNull
import wit.wasmo.sql.v0_1_0.SqlConnection
import wit.wasmo.sql.v0_1_0.SqlRow

context(connection: SqlConnection)
suspend fun insertComputer(
  createdAt: Instant,
  version: Long,
  slug: ComputerSlug,
): ComputerId {
  val rowIterator = connection.executeQuery(
    """
    INSERT INTO Computer(
      created_at,
      version,
      slug
    )
    VALUES (
      $1,
      $2,
      $3
    ) RETURNING id
    """,
    listOf(
      createdAt.sql,
      version.sql,
      slug.sql,
    ),
  )

  return rowIterator.single {
    this[0]!!.computerId
  }
}

context(connection: SqlConnection)
suspend fun selectMaxUserIdFromComputerAccess(
  computerId: ComputerId,
): UserId? {
  val rowIterator = connection.executeQuery(
    """
    SELECT user_id
    FROM ComputerAccess
    WHERE computer_id = $1
    ORDER BY user_id DESC
    LIMIT 1
    """,
    listOf(
      computerId.sql,
    ),
  )

  return rowIterator.singleOrNull {
    this[0]!!.userId
  }
}

context(connection: SqlConnection)
suspend fun insertComputerAccess(
  createdAt: Instant,
  version: Int,
  computerId: ComputerId,
  accountId: AccountId,
  userId: UserId,
): ComputerAccessId {
  val rowIterator = connection.executeQuery(
    """
    INSERT INTO ComputerAccess(
      created_at,
      version,
      computer_id,
      account_id,
      user_id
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
      createdAt.sql,
      version.sql,
      computerId.sql,
      accountId.sql,
      userId.sql,
    ),
  )

  return rowIterator.single {
    this[0]!!.computerAccessId
  }
}

context(connection: SqlConnection)
suspend fun selectComputersByAccountId(
  accountId: AccountId,
  limit: Long,
): List<DbComputer> {
  val rowIterator = connection.executeQuery(
    """
    SELECT
      $computerColumns
    FROM
      ComputerAccess ca,
      Computer c
    WHERE
      c.id = ca.computer_id AND
      ca.account_id = $1
    ORDER BY
      c.slug
    LIMIT $2
    """,
    listOf(
      accountId.sql,
      limit.sql,
    ),
  )

  return rowIterator.list {
    getComputer()
  }
}

context(connection: SqlConnection)
suspend fun selectComputerByAccountIdAndSlug(
  accountId: AccountId,
  slug: ComputerSlug,
): DbComputer? {
  val rowIterator = connection.executeQuery(
    """
    SELECT
      $computerColumns
    FROM
      ComputerAccess ca,
      Computer c
    WHERE
      ca.computer_id = c.id AND
      ca.account_id = $1 AND
      c.slug = $2
    LIMIT 1
    """,
    listOf(
      accountId.sql,
      slug.sql,
    ),
  )

  return rowIterator.singleOrNull {
    getComputer()
  }
}

context(connection: SqlConnection)
suspend fun selectComputerById(
  id: ComputerId,
): DbComputer {
  val rowIterator = connection.executeQuery(
    """
    SELECT
      $computerColumns
    FROM
      Computer c
    WHERE
      id = $1
    LIMIT 1
    """,
    listOf(
      id.sql,
    ),
  )

  return rowIterator.single {
    getComputer()
  }
}

context(connection: SqlConnection)
suspend fun selectComputerAndComputerAccess(
  accountId: AccountId,
  slug: ComputerSlug,
): Pair<DbComputer, DbComputerAccess?>? {
  val rowIterator = connection.executeQuery(
    """
    SELECT
      $computerColumns,
      $computerAccessColumns
    FROM Computer c
    LEFT JOIN ComputerAccess ca ON (c.id = ca.computer_id AND ca.account_id = $1)
    WHERE
      c.slug = $2
    LIMIT 1
    """,
    listOf(
      accountId.sql,
      slug.sql,
    ),
  )

  return rowIterator.singleOrNull {
    val computer = getComputer()

    val computerAccess = this[4]?.computerAccessId?.let { computerAccessId ->
      DbComputerAccess(
        id = computerAccessId,
        createdAt = this[5]!!.instant,
        version = this[6]!!.s64,
        computerId = this[7]!!.computerId,
        accountId = this[8]!!.accountId,
        userId = this[9]!!.userId,
      )
    }

    computer to computerAccess
  }
}

context(connection: SqlConnection)
suspend fun selectComputer(
  slug: ComputerSlug,
): DbComputer? {
  val rowIterator = connection.executeQuery(
    """
    SELECT
      $computerColumns
    FROM Computer c
    WHERE c.slug = $1
    LIMIT 1
    """,
    listOf(
      slug.sql,
    ),
  )

  return rowIterator.singleOrNull {
    getComputer()
  }
}

private const val computerColumns =
  """
  c.id,
  c.created_at,
  c.version,
  c.slug
  """

private const val computerAccessColumns =
  """
  ca.id,
  ca.created_at,
  ca.version,
  ca.computer_id,
  ca.account_id,
  ca.user_id
  """

private fun SqlRow.getComputer() = DbComputer(
  id = this[0]!!.computerId,
  createdAt = this[1]!!.instant,
  version = this[2]!!.s64,
  slug = this[3]!!.computerSlug,
)
