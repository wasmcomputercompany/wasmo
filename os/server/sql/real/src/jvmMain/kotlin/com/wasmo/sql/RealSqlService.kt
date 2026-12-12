package com.wasmo.sql

import com.wasmo.events.EventListener
import com.wasmo.identifiers.DatabaseSlug
import com.wasmo.identifiers.ForInstalledApp
import com.wasmo.identifiers.InstalledAppScope
import com.wasmo.support.closetracker.CloseTracker
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineScope
import wasmo.sql.SqlDatabase
import wasmo.sql.SqlService

/**
 * Provisions databases for applications.
 */
@Inject
@SingleIn(InstalledAppScope::class)
class RealSqlService(
  @ForInstalledApp private val scope: CoroutineScope,
  private val sqlDatabaseProvisioner: SqlDatabaseProvisioner,
  private val eventListener: EventListener,
) : SqlService {
  private val closeTracker = CloseTracker()

  override suspend fun getOrCreate(name: String): SqlDatabase {
    val databaseSlug = DatabaseSlug(name)
    return closeTracker.track { closeListener ->
      val databaseAddress = sqlDatabaseProvisioner.getOrProvision(databaseSlug)
      val client = PostgresqlClient.Factory(eventListener)
        .connect(databaseAddress)

      RealSqlDatabase(
        scope = scope,
        client = client,
        closeListener = closeListener,
        eventListener = eventListener,
      )
    }
  }

  override fun close() {
    closeTracker.closeAll()
  }
}
