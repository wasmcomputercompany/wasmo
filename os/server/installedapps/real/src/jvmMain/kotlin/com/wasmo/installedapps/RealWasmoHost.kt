package com.wasmo.installedapps

import com.wasmo.identifiers.ForInstalledApp
import com.wasmo.identifiers.InstalledAppScope
import com.wasmo.wasi.cli.WasiCliService
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineScope
import okio.sink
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
  @ForInstalledApp private val scope: CoroutineScope,
  private val wasiService: WasiCliService,
  override val environment: Environment,
  override val systemClock: SystemClock,
  override val monotonicClock: MonotonicClock,
  @ForInstalledApp override val httpService: HttpService,
  @ForInstalledApp override val objectStore: ObjectStore,
  @ForInstalledApp override val transferService: TransferService,
  @ForInstalledApp override val sqlDatabaseFactory: SqlDatabaseFactory,
  @ForInstalledApp override val jobQueueFactory: JobQueueFactory,
) : Wasmo.Host {
  override val stderr: Stderr
    get() = wasiService.stderr(scope, System.err.sink())
  override val stdout: Stdout
    get() = wasiService.stdout(scope, System.out.sink())
  override val stdin: Stdin
    get() = wasiService.stdin(scope)

  override val insecureSeed: InsecureSeed
    get() = TODO("Not yet implemented")
  override val insecure: Insecure
    get() = TODO("Not yet implemented")
  override val random: Random
    get() = TODO("Not yet implemented")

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
