package com.wasmo.computers

import com.wasmo.db.computers.DbComputer
import com.wasmo.downloader.RealDownloader
import com.wasmo.identifiers.ComputerId
import com.wasmo.identifiers.ComputerScope
import com.wasmo.identifiers.ComputerSlug
import com.wasmo.identifiers.ForComputer
import com.wasmo.identifiers.ForOs
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.GraphExtension
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import wasmo.downloader.Downloader
import wasmo.objectstore.ScopedObjectStore
import wit.wasmo.http.v0_1_0.HttpService
import wit.wasmo.objectstore.v0_1_0.ObjectStore

@GraphExtension(
  scope = ComputerScope::class,
)
interface ComputerServiceGraph {
  val service: ComputerService

  @Provides
  @ForComputer
  @SingleIn(ComputerScope::class)
  fun provideObjectStore(
    slug: ComputerSlug,
    @ForOs objectStore: ObjectStore,
  ): ObjectStore = ScopedObjectStore(
    delegate = objectStore,
    prefix = "$slug/",
  )

  @Provides
  @SingleIn(ComputerScope::class)
  fun provideComputerSlug(
    computer: DbComputer,
  ): ComputerSlug = computer.slug

  @Provides
  @SingleIn(ComputerScope::class)
  fun provideComputerId(
    computer: DbComputer,
  ): ComputerId = computer.id

  @Provides
  @SingleIn(ComputerScope::class)
  fun provideRealDownloader(
    httpService: HttpService,
    @ForComputer objectStore: ObjectStore,
  ): RealDownloader = RealDownloader(
    httpService = httpService,
    objectStore = objectStore,
  )

  @Binds
  fun bindDownloader(real: RealDownloader): Downloader

  @Binds
  fun bindComputerService(real: RealComputerService): ComputerService

  @Binds
  fun bindInstallerFactory(real: RealInstallerFactory): ResourceInstaller.Factory

  @GraphExtension.Factory
  interface Factory {
    fun create(
      @Provides computer: DbComputer,
    ): ComputerServiceGraph
  }
}
