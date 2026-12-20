package com.wasmo.db.installedapps

import com.wasmo.db.computerId
import com.wasmo.db.decodeJson
import com.wasmo.db.installedAppId
import com.wasmo.db.installedAppReleaseId
import com.wasmo.db.sql
import com.wasmo.db.sqlJson
import com.wasmo.identifiers.ComputerId
import com.wasmo.identifiers.InstalledAppId
import com.wasmo.identifiers.InstalledAppReleaseId
import com.wasmo.packaging.AppManifest
import kotlin.time.Instant
import wasmo.sql.get
import wasmo.sql.instant
import wasmo.sql.s64
import wasmo.sql.sql
import wasmox.sql.single
import wasmox.sql.singleOrNull
import wit.wasmo.sql.v0_1_0.SqlConnection

context(connection: SqlConnection)
suspend fun insertInstalledAppRelease(
  firstActiveAt: Instant,
  computerId: ComputerId,
  installedAppId: InstalledAppId,
  appVersion: Long,
  appManifestData: AppManifest,
): InstalledAppReleaseId {
  val rowIterator = connection.executeQuery(
    """
    INSERT INTO InstalledAppRelease(
      first_active_at,
      computer_id,
      installed_app_id,
      app_version,
      app_manifest_data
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
      firstActiveAt.sql,
      computerId.sql,
      installedAppId.sql,
      appVersion.sql,
      sqlJson(4, appManifestData),
    ),
  )
  return rowIterator.single {
    this[0]!!.installedAppReleaseId
  }
}

context(connection: SqlConnection)
suspend fun selectInstalledAppReleaseById(
  id: InstalledAppReleaseId,
): DbInstalledAppRelease? {
  val rowIterator = connection.executeQuery(
    """
    SELECT
      id,
      first_active_at,
      computer_id,
      installed_app_id,
      app_version,
      app_manifest_data
    FROM InstalledAppRelease
    WHERE id = $1
    LIMIT 1
    """,
    listOf(
      id.sql,
    )
  )

  return rowIterator.singleOrNull {
    DbInstalledAppRelease(
      id = this[0]!!.installedAppReleaseId,
      firstActiveAt = this[1]!!.instant,
      computerId = this[2]!!.computerId,
      installedAppId = this[3]!!.installedAppId,
      appVersion = this[4]!!.s64,
      appManifestData = decodeJson<AppManifest>(5),
    )
  }
}
