package com.wasmo.testing.service

import com.wasmo.accounts.AccountsBindings
import com.wasmo.accounts.ClientAuthenticator
import com.wasmo.common.logging.Logger
import com.wasmo.computers.ComputerServiceGraph
import com.wasmo.computers.ComputersBindings
import com.wasmo.db.DefaultMigratorBindings
import com.wasmo.db.Migrator
import com.wasmo.identifiers.Deployment
import com.wasmo.identifiers.ForInstalledApp
import com.wasmo.identifiers.HashingPepper
import com.wasmo.identifiers.OsScope
import com.wasmo.installedapps.InstalledAppBindings
import com.wasmo.installedapps.InstalledAppServiceGraph
import com.wasmo.jobs.OsJobQueue
import com.wasmo.jobs.absurd.AbsurdBindings
import com.wasmo.jobs.absurd.AbsurdService
import com.wasmo.passkeys.PasskeysBindings
import com.wasmo.passwords.PasswordBindings
import com.wasmo.permits.PermitService
import com.wasmo.permits.PermitsBindings
import com.wasmo.sql.ProvisioningDb
import com.wasmo.sql.SqlBindings
import com.wasmo.sql.WasmoPostgresqlConfig
import com.wasmo.support.issues.Issue
import com.wasmo.testing.FakeAppPublisher
import com.wasmo.testing.FakeSendEmailService
import com.wasmo.testing.TestDirectory
import com.wasmo.testing.apps.SampleApps
import com.wasmo.testing.call.CallTesterGraph
import com.wasmo.testing.client.ClientTester
import com.wasmo.testing.events.TestEventListener
import com.wasmo.usernames.UsernameBindings
import com.wasmo.wasi.cli.WasiCliBindings
import com.wasmo.wasi.clocks.WasiClockBindings
import com.wasmo.wasi.p1.WasiP1Bindings
import com.wasmo.wasi.random.WasiRandomBindings
import dev.wasmo.brevity.HostThread
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import kotlinx.coroutines.CoroutineScope
import okio.FileSystem
import okio.Path
import wasmo.http.FakeHttpService
import wasmo.objectstore.FakeObjectStore
import wasmo.time.FakeClock
import wit.wasmo.sql.v0_1_0.SqlDatabase

@DependencyGraph(
  scope = OsScope::class,
  bindingContainers = [
    AbsurdBindings::class,
    AccountsBindings::class,
    ComputersBindings::class,
    DefaultMigratorBindings::class,
    InstalledAppBindings::class,
    PasskeysBindings::class,
    PasswordBindings::class,
    PermitsBindings::class,
    SqlBindings::class,
    ServiceTesterBindings::class,
    UsernameBindings::class,
    WasiCliBindings::class,
    WasiClockBindings::class,
    WasiP1Bindings::class,
    WasiRandomBindings::class,
  ],
)
interface ServiceTesterGraph {
  val callTesterGraphFactory: CallTesterGraph.Factory
  val computerServiceGraphFactory: ComputerServiceGraph.Factory
  val installedAppServiceGraphFactory: InstalledAppServiceGraph.Factory

  val clientAuthenticatorFactory: ClientAuthenticator.Factory
  val clock: FakeClock
  val clientTesterFactory: ClientTester.Factory
  val deployment: Deployment
  val eventListener: TestEventListener
  val fakeHttpClient: FakeHttpService
  val fileSystem: FileSystem
  val permitService: PermitService
  val migrator: Migrator

  @TestDirectory
  val testDirectory: Path
  val objectStore: FakeObjectStore
  val sendEmailService: FakeSendEmailService
  val appPublisher: FakeAppPublisher
  val wasmoDb: SqlDatabase
  val provisioningDb: SqlDatabase
  val sampleApps: SampleApps
  val absurdService: AbsurdService
  val jobQueueFactory: OsJobQueue.Factory

  @Provides
  fun provideLogger(): Logger = object : Logger {
    override fun info(message: String, issues: List<Issue>) {}
    override fun info(message: String, throwable: Throwable?) {}
  }

  @DependencyGraph.Factory
  interface Factory {
    fun create(
      @Provides wasmoDb: SqlDatabase,
      @Provides postgresqlConfig: WasmoPostgresqlConfig,
      @Provides provisioningDb: ProvisioningDb,
      @Provides coroutineScope: CoroutineScope,
      @Provides @ForInstalledApp hostThread: HostThread,
      @Provides fileSystem: FileSystem,
      @Provides @TestDirectory testDirectory: Path,
      @Provides hashingPepper: HashingPepper,
    ): ServiceTesterGraph
  }
}
