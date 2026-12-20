package com.wasmo.db.installedapps

import com.wasmo.db.databaseSlug
import com.wasmo.db.installedAppDatabaseId
import com.wasmo.db.installedAppId
import com.wasmo.db.sql
import com.wasmo.identifiers.DatabaseSlug
import com.wasmo.identifiers.InstalledAppDatabaseId
import com.wasmo.identifiers.InstalledAppId
import kotlin.time.Instant
import wasmo.sql.get
import wasmo.sql.instant
import wasmo.sql.s64
import wasmo.sql.sql
import wasmox.sql.list
import wasmox.sql.single
import wit.wasmo.sql.v0_1_0.SqlConnection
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
      installedAppId.sql,
      slug.sql,
      createdAt.sql,
      version.sql,
    ),
  )
  return rowIterator.single {
    this[0]!!.installedAppDatabaseId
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
      installedAppId.sql,
      slug.sql,
    ),
  )

  return rowIterator.list {
    getInstalledAppDatabase()
  }.singleOrNull() // This query is on a unique index.
}

private fun SqlRow.getInstalledAppDatabase() = DbInstalledAppDatabase(
  id = this[0]!!.installedAppDatabaseId,
  installedAppId = this[1]!!.installedAppId,
  slug = this[2]!!.databaseSlug,
  createdAt = this[3]!!.instant,
  version = this[4]!!.s64,
)

