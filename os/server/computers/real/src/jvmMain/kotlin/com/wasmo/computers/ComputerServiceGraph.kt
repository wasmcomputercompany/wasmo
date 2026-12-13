package com.wasmo.computers

import com.wasmo.db.computers.DbComputer
import com.wasmo.identifiers.ComputerId
import com.wasmo.identifiers.ComputerScope
import com.wasmo.identifiers.ComputerSlug
import com.wasmo.identifiers.ForComputer
import com.wasmo.identifiers.ForOs
import com.wasmo.transfers.RealTransferService
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.GraphExtension
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import wasmo.objectstore.ScopedObjectStore
import wit.wasmo.http.v0_1_0.HttpService
import wit.wasmo.objectstore.v0_1_0.ObjectStore
import wit.wasmo.transfers.v0_1_0.TransferService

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
  fun provideRealTransferService(
    httpService: HttpService,
    @ForComputer objectStore: ObjectStore,
  ): RealTransferService = RealTransferService(
    httpService = httpService,
    objectStore = objectStore,
  )

  @Binds
  fun bindTransferService(real: RealTransferService): TransferService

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
