package com.wasmo.wasi.cli

import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import wit.wasi.cli.v0_3_0.Environment

@BindingContainer
abstract class WasiCliBindings {
  @Binds
  abstract fun bindWasiService(real: RealWasiCliService): WasiCliService

  @Binds
  abstract fun bindEnvironment(real: RealAppWasiEnvironment): Environment
}
