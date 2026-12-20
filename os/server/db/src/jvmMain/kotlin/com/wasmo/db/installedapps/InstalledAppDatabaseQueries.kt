package com.wasmo.db.installedapps

import com.wasmo.db.getDatabaseSlug
import com.wasmo.db.getInstalledAppDatabaseId
import com.wasmo.db.getInstalledAppId
import com.wasmo.db.sqlDatabaseSlug
import com.wasmo.db.sqlInstalledAppId
import com.wasmo.identifiers.DatabaseSlug
import com.wasmo.identifiers.InstalledAppDatabaseId
import com.wasmo.identifiers.InstalledAppId
import kotlin.time.Instant
import wasmo.sql.SqlConnection
import wasmo.sql.getInstant
import wasmo.sql.getS64
import wasmo.sql.sqlInstant
import wasmo.sql.sqlS64
import wasmox.sql.list
import wasmox.sql.single
import wit.wasmo.sql.v0_1_0.SqlRow

context(connection: SqlConnection)
suspend fun insertInstalledAppDatabase(
  installedAppId: InstalledAppId,
  slug: DatabaseSlug,
  createdAt: Instant,
  version: Long,
): InstalledAppDatabaseId {
  val rowIterator = connection.executeQuery(
    """
    INSERT INTO InstalledAppDatabase(
      installed_app_id,
      slug,
      created_at,
      version
    )
    VALUES (
      $1,
      $2,
      $3,
      $4
    ) RETURNING id
    """,
    listOf(
      sqlInstalledAppId(0, installedAppId),
      sqlDatabaseSlug(1, slug),
      sqlInstant(2, createdAt),
      sqlS64(3, version),
    ),
  )
  return rowIterator.single {
    getInstalledAppDatabaseId(0)
  }
}

context(connection: SqlConnection)
suspend fun selectInstalledAppDatabaseByInstalledAppDbSlug(
  installedAppId: InstalledAppId,
  slug: DatabaseSlug,
): DbInstalledAppDatabase? {
  val rowIterator = connection.executeQuery(
    """
    SELECT
      id,
      installed_app_id,
      slug,
      created_at,
      version
    FROM InstalledAppDatabase
    WHERE
      installed_app_id = $1 AND
      slug = $2
    """,
    listOf(
      sqlInstalledAppId(0, installedAppId),
      sqlDatabaseSlug(1, slug),
    ),
  )

  return rowIterator.list {
    getInstalledAppDatabase()
  }.singleOrNull() // This query is on a unique index.
}

private fun SqlRow.getInstalledAppDatabase() = DbInstalledAppDatabase(
  id = getInstalledAppDatabaseId(0),
  installedAppId = getInstalledAppId(1),
  slug = getDatabaseSlug(2),
  createdAt = getInstant(3)!!,
  version = getS64(4)!!,
)

