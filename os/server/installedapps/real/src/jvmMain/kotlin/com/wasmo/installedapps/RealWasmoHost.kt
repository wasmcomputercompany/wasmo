package com.wasmo.installedapps

import com.wasmo.identifiers.ForInstalledApp
import com.wasmo.identifiers.InstalledAppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import wit.wasi.cli.v0_3_0.Environment
import wit.wasi.cli.v0_3_0.Stderr
import wit.wasi.cli.v0_3_0.Stdin
import wit.wasi.cli.v0_3_0.Stdout
import wit.wasi.cli.v0_3_0.Types as CliTypes
import wit.wasi.clocks.v0_3_0.MonotonicClock
import wit.wasi.clocks.v0_3_0.SystemClock
import wit.wasi.random.v0_3_0.Insecure
import wit.wasi.random.v0_3_0.InsecureSeed
import wit.wasi.random.v0_3_0.Random
import wit.wasmo.contenttype.v0_1_0.Types as ContentTypeTypes
import wit.wasmo.http.v0_1_0.HttpService
import wit.wasmo.http.v0_1_0.Types as HttpTypes
import wit.wasmo.jobs.v0_1_0.JobQueueFactory
import wit.wasmo.jobs.v0_1_0.Types as JobsTypes
import wit.wasmo.json.v0_1_0.Types as JsonTypes
import wit.wasmo.objectstore.v0_1_0.ObjectStore
import wit.wasmo.objectstore.v0_1_0.Types as ObjectStoreTypes
import wit.wasmo.platform.v0_1_0.Wasmo
import wit.wasmo.sql.v0_1_0.SqlDatabaseFactory
import wit.wasmo.sql.v0_1_0.Types as SqlTypes
import wit.wasmo.transfers.v0_1_0.TransferService
import wit.wasmo.transfers.v0_1_0.Types as TransferServiceTypes
import wit.wasmo.uuid.v0_1_0.Types as UuidTypes

@Inject
@SingleIn(InstalledAppScope::class)
class RealWasmoHost(
  override val stderr: Stderr,
  override val stdout: Stdout,
  override val stdin: Stdin,
  override val environment: Environment,
  override val systemClock: SystemClock,
  override val monotonicClock: MonotonicClock,
  override val random: Random,
  override val insecure: Insecure,
  override val insecureSeed: InsecureSeed,
  @ForInstalledApp override val httpService: HttpService,
  @ForInstalledApp override val objectStore: ObjectStore,
  @ForInstalledApp override val transferService: TransferService,
  @ForInstalledApp override val sqlDatabaseFactory: SqlDatabaseFactory,
  @ForInstalledApp override val jobQueueFactory: JobQueueFactory,
) : Wasmo.Host {
  override val cliTypes = object : CliTypes {}
  override val contentTypeTypes = object : ContentTypeTypes {}
  override val httpTypes = object : HttpTypes {}
  override val jobsTypes = object : JobsTypes {}
  override val jsonTypes = object : JsonTypes {}
  override val objectStoreTypes = object : ObjectStoreTypes {}
  override val sqlTypes = object : SqlTypes {}
  override val transfersTypes = object : TransferServiceTypes {}
  override val uuidTypes = object : UuidTypes {}
}
