package com.wasmo.wasi.clocks

import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import wit.wasi.clocks.v0_3_0.MonotonicClock
import wit.wasi.clocks.v0_3_0.SystemClock

@BindingContainer
abstract class WasiClockBindings {
  @Binds
  abstract fun bindSystemClock(real: WasmoSystemClock): SystemClock

  @Binds
  abstract fun bindMonotonicClock(real: WasmoMonotonicClock): MonotonicClock
}
