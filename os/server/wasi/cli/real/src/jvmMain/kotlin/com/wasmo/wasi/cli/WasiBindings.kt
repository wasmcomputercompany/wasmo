package com.wasmo.wasi.cli

import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds

@BindingContainer
abstract class WasiBindings {
  @Binds
  abstract fun bindWasiService(real: RealWasiCliOutputService): WasiCliOutputService
}
