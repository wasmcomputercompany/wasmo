package com.wasmo.installedapps

import com.wasmo.identifiers.ForInstalledApp
import com.wasmo.identifiers.InstalledAppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.time.Clock
import wasmo.app.Platform
import wit.wasmo.http.v0_1_0.HttpService
import wit.wasmo.jobs.v0_1_0.JobQueueFactory
import wit.wasmo.objectstore.v0_1_0.ObjectStore
import wit.wasmo.sql.v0_1_0.SqlDatabaseFactory
import wit.wasmo.transfers.v0_1_0.TransferService

@Inject
@SingleIn(InstalledAppScope::class)
class RealPlatform(
  override val clock: Clock,
  @ForInstalledApp override val httpService: HttpService,
  @ForInstalledApp override val objectStore: ObjectStore,
  @ForInstalledApp override val transferService: TransferService,
  @ForInstalledApp override val sqlDatabaseFactory: SqlDatabaseFactory,
  @ForInstalledApp override val jobQueueFactory: JobQueueFactory,
) : Platform
