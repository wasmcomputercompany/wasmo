package com.wasmo.wasi.p1

import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import wit.wasi.v0_1.Wasi

@BindingContainer
abstract class WasiP1Bindings {
  @Binds
  abstract fun bindWasiP1Host(real: WasmoWasiP1Host): Wasi.Host
}
