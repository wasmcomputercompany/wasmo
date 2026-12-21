package com.wasmo.wasi.random

import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import wit.wasi.random.v0_3_0.Insecure
import wit.wasi.random.v0_3_0.InsecureSeed
import wit.wasi.random.v0_3_0.Random

@BindingContainer
abstract class WasiRandomBindings {
  @Binds
  abstract fun bindRandom(real: WasmoRandom): Random

  @Binds
  abstract fun bindInsecure(real: WasmoRandom): Insecure

  @Binds
  abstract fun bindInsecureSeed(real: WasmoRandom): InsecureSeed
}
