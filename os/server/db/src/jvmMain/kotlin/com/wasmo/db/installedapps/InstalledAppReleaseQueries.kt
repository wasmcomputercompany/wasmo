package com.wasmo.db.installedapps

import com.wasmo.db.decodeJson
import com.wasmo.db.getComputerId
import com.wasmo.db.getInstalledAppId
import com.wasmo.db.getInstalledAppReleaseId
import com.wasmo.db.sqlComputerId
import com.wasmo.db.sqlInstalledAppId
import com.wasmo.db.sqlInstalledAppReleaseId
import com.wasmo.db.sqlJson
import com.wasmo.identifiers.ComputerId
import com.wasmo.identifiers.InstalledAppId
import com.wasmo.identifiers.InstalledAppReleaseId
import com.wasmo.packaging.AppManifest
import kotlin.time.Instant
import wasmo.sql.SqlConnection
import wasmo.sql.getInstant
import wasmo.sql.getS64
import wasmo.sql.sqlInstant
import wasmo.sql.sqlS64
import wasmox.sql.single
import wasmox.sql.singleOrNull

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
      sqlInstant(0, firstActiveAt),
      sqlComputerId(1, computerId),
      sqlInstalledAppId(2, installedAppId),
      sqlS64(3, appVersion),
      sqlJson(4, appManifestData),
    ),
  )
  return rowIterator.single {
    getInstalledAppReleaseId(0)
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
      sqlInstalledAppReleaseId(0, id),
    )
  )

  return rowIterator.singleOrNull {
    DbInstalledAppRelease(
      getInstalledAppReleaseId(0),
      getInstant(1)!!,
      getComputerId(2),
      getInstalledAppId(3),
      getS64(4)!!,
      decodeJson<AppManifest>(5),
    )
  }
}
