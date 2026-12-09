package com.wasmo.wasi

import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds

@BindingContainer
abstract class WasiBindings {
  @Binds
  abstract fun bindWasiService(real: RealWasiService): WasiService
}
