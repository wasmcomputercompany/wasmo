package com.wasmo.wasm

import com.wasmo.identifiers.AppSlug
import wit.wasmo.platform.v0_1_0.Wasmo

interface AppLoader {
  suspend fun load(
    host: Wasmo.Host,
    appSlug: AppSlug,
  ): Wasmo.Guest?
}
