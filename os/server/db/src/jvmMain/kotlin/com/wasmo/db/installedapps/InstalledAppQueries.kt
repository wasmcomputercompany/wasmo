package com.wasmo.db.installedapps

import com.wasmo.db.appSlug
import com.wasmo.db.computerId
import com.wasmo.db.decodeJson
import com.wasmo.db.installedAppId
import com.wasmo.db.installedAppReleaseId
import com.wasmo.db.sql
import com.wasmo.db.wasmoFileAddress
import com.wasmo.identifiers.AppSlug
import com.wasmo.identifiers.ComputerId
import com.wasmo.identifiers.InstalledAppId
import com.wasmo.identifiers.InstalledAppReleaseId
import com.wasmo.identifiers.WasmoFileAddress
import com.wasmo.packaging.AppManifest
import kotlin.time.Instant
import wasmo.sql.bool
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
suspend fun insertInstalledApp(
  installedAt: Instant,
  computerId: ComputerId,
  slug: AppSlug,
  active: Boolean?,
  version: Long,
  wasmoFileAddress: WasmoFileAddress,
): InstalledAppId {
  val rowIterator = connection.executeQuery(
    """
    INSERT INTO InstalledApp(
      installed_at,
      computer_id,
      slug,
      active,
      version,
      wasmo_file_address
    )
    VALUES (
      $1,
      $2,
      $3,
      $4,
      $5,
      $6
    ) RETURNING id
    """,
    listOf(
      installedAt.sql,
      computerId.sql,
      slug.sql,
      active?.sql,
      version.sql,
      wasmoFileAddress.sql,
    ),
  )
  return rowIterator.single {
    this[0]!!.installedAppId
  }
}

context(connection: SqlConnection)
suspend fun selectInstalledAppsByComputerId(
  computerId: ComputerId,
  active: Boolean?,
  limit: Long,
): List<DbInstalledAppAndRelease> {
  val rowIterator = connection.executeQuery(
    """
    SELECT
      ia.id,
      ia.installed_at,
      ia.computer_id,
      ia.slug,
      ia.active,
      ia.version,
      ia.wasmo_file_address,
      ia.active_release_id,
      iar.id,
      iar.first_active_at,
      iar.computer_id,
      iar.installed_app_id,
      iar.app_version,
      iar.app_manifest_data
    FROM InstalledApp ia
    LEFT JOIN InstalledAppRelease iar ON ia.active_release_id = iar.id
    WHERE ia.computer_id = $1 AND
      ia.active ${if (active == null) "IS" else "="} $2
    ORDER BY slug
    LIMIT $3
    """,
    listOf(
      computerId.sql,
      active?.sql,
      limit.sql,
    ),
  )

  return rowIterator.list {
    getInstalledAppAndRelease()
  }
}

private fun SqlRow.getInstalledAppAndRelease(): DbInstalledAppAndRelease {
  val installedApp = DbInstalledApp(
    id = this[0]!!.installedAppId,
    installedAt = this[1]!!.instant,
    computerId = this[2]!!.computerId,
    slug = this[3]!!.appSlug,
    active = this[4]?.bool,
    version = this[5]!!.s64,
    wasmoFileAddress = this[6]!!.wasmoFileAddress,
    activeReleaseId = this[7]?.installedAppReleaseId,
  )

  val release = when (val releaseId = this[8]?.installedAppReleaseId) {
    null -> null
    else -> DbInstalledAppRelease(
      id = releaseId,
      firstActiveAt = this[9]!!.instant,
      computerId = this[10]!!.computerId,
      installedAppId = this[11]!!.installedAppId,
      appVersion = this[12]!!.s64,
      appManifestData = decodeJson<AppManifest>(13),
    )
  }

  return DbInstalledAppAndRelease(
    installedApp,
    release,
  )
}

context(connection: SqlConnection)
suspend fun selectInstalledAppByComputerIdAndSlug(
  computerId: ComputerId,
  slug: AppSlug,
  active: Boolean?,
): DbInstalledAppAndRelease? {
  val rowIterator = connection.executeQuery(
    """
    SELECT
      ia.id,
      ia.installed_at,
      ia.computer_id,
      ia.slug,
      ia.active,
      ia.version,
      ia.wasmo_file_address,
      ia.active_release_id,
      iar.id,
      iar.first_active_at,
      iar.computer_id,
      iar.installed_app_id,
      iar.app_version,
      iar.app_manifest_data
    FROM InstalledApp ia
    LEFT JOIN InstalledAppRelease iar ON ia.active_release_id = iar.id
    WHERE ia.computer_id = $1 AND
      ia.slug = $2 AND
      ia.active ${if (active == null) "IS" else "="} $3
    LIMIT 1
    """,
    listOf(
      computerId.sql,
      slug.sql,
      active?.sql,
    ),
  )
  return rowIterator.singleOrNull {
    getInstalledAppAndRelease()
  }
}

context(connection: SqlConnection)
suspend fun selectInstalledAppById(id: InstalledAppId): DbInstalledApp {
  val rowIterator = connection.executeQuery(
    """
    SELECT
      id,
      installed_at,
      computer_id,
      slug,
      active,
      version,
      wasmo_file_address,
      active_release_id
    FROM InstalledApp
    WHERE id = $1
    LIMIT 1
    """,
    listOf(
      id.sql,
    ),
  )

  return rowIterator.single {
    getInstalledApp()
  }
}

context(connection: SqlConnection)
suspend fun setRelease(
  newVersion: Long,
  activeReleaseId: InstalledAppReleaseId?,
  expectedVersion: Long,
  id: InstalledAppId,
): ULong {
  return connection.execute(
    """
    UPDATE InstalledApp
    SET
      version = $1,
      active_release_id = $2
    WHERE
      version = $3 AND
      id = $4
    """,
    listOf(
      newVersion.sql,
      activeReleaseId?.sql,
      expectedVersion.sql,
      id.sql,
    ),
  )
}

private fun SqlRow.getInstalledApp() = DbInstalledApp(
  id = this[0]!!.installedAppId,
  installedAt = this[1]!!.instant,
  computerId = this[2]!!.computerId,
  slug = this[3]!!.appSlug,
  active = this[4]?.bool,
  version = this[5]!!.s64,
  wasmoFileAddress = this[6]!!.wasmoFileAddress,
  activeReleaseId = this[7]?.installedAppReleaseId,
)

