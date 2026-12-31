package com.wasmo.installedapps

import com.wasmo.db.installedapps.DbInstalledApp
import com.wasmo.identifiers.AppSlug
import com.wasmo.identifiers.ComputerSlug
import com.wasmo.identifiers.ForInstalledApp
import com.wasmo.identifiers.ForOs
import com.wasmo.identifiers.InstalledAppId
import com.wasmo.identifiers.InstalledAppScope
import com.wasmo.identifiers.WasmoFileAddress
import com.wasmo.transfers.RealTransferService
import com.wasmo.wasi.cli.AppStdio
import dev.wasmo.brevity.HostThread
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.GraphExtension
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineScope
import okio.sink
import wasmo.objectstore.ScopedObjectStore
import wit.wasmo.http.v0_1_0.HttpService
import wit.wasmo.jobs.v0_1_0.JobQueueFactory
import wit.wasmo.objectstore.v0_1_0.ObjectStore
import wit.wasmo.platform.v0_1_0.Wasmo
import wit.wasmo.sql.v0_1_0.SqlDatabaseFactory
import wit.wasmo.transfers.v0_1_0.TransferService

@GraphExtension(
  scope = InstalledAppScope::class,
)
interface InstalledAppServiceGraph {
  val service: InstalledAppService

  @Provides
  @ForInstalledApp
  @SingleIn(InstalledAppScope::class)
  fun provideObjectStore(
    computerSlug: ComputerSlug,
    appSlug: AppSlug,
    @ForOs objectStore: ObjectStore,
  ): ObjectStore = ScopedObjectStore(
    delegate = objectStore,
    prefix = "$computerSlug/$appSlug/",
  )

  @Provides
  @SingleIn(InstalledAppScope::class)
  fun provideStdio(): AppStdio = AppStdio(
    stdout = System.out.sink(),
    stderr = System.err.sink(),
  )

  @Provides
  @SingleIn(InstalledAppScope::class)
  fun provideAppSlug(
    installedApp: DbInstalledApp,
  ): AppSlug = installedApp.slug

  @Provides
  @SingleIn(InstalledAppScope::class)
  fun provideInstalledAppId(
    installedApp: DbInstalledApp,
  ): InstalledAppId = installedApp.id

  @Provides
  @SingleIn(InstalledAppScope::class)
  fun provideWasmoFileAddress(
    installedApp: DbInstalledApp,
  ): WasmoFileAddress = installedApp.wasmoFileAddress

  @Provides
  @ForInstalledApp
  fun provideTransferService(
    @ForInstalledApp httpService: HttpService,
    @ForInstalledApp objectStore: ObjectStore,
  ): TransferService = RealTransferService(httpService, objectStore)

  @Binds
  fun bindInstalledAppService(real: RealInstalledAppService): InstalledAppService

  @Binds
  fun bindInstalledAppHttpService(real: RealInstalledAppHttpService): InstalledAppHttpService

  @Binds
  @ForInstalledApp
  fun provideWasmoHost(real: RealWasmoHost): Wasmo.Host

  @Binds
  @ForInstalledApp
  fun bindHttpService(real: HttpService): HttpService

  @Binds
  @ForInstalledApp
  fun bindJobQueueFactory(real: ApplicationJobQueue.Factory): JobQueueFactory

  @Binds
  @ForInstalledApp
  fun bindSqlDatabaseFactory(real: SqlDatabaseFactory): SqlDatabaseFactory

  @Binds
  fun bindResourceLoaderFactory(real: RealResourceLoaderFactory): ResourceLoader.Factory

  @GraphExtension.Factory
  interface Factory {
    fun create(
      @Provides @ForInstalledApp scope: CoroutineScope,
      @Provides @ForInstalledApp hostThread: HostThread,
      @Provides computerSlug: ComputerSlug,
      @Provides installedApp: DbInstalledApp,
      @Provides appManifestLoader: AppManifestLoader,
    ): InstalledAppServiceGraph
  }
}
