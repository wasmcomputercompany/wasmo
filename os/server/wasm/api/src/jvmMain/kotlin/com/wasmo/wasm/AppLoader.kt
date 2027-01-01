package com.wasmo.wasm

import com.wasmo.identifiers.AppSlug
import dev.wasmo.brevity.HostThread
import wit.wasi.v0_1.Wasi
import wit.wasmo.platform.v0_1_0.Wasmo

interface AppLoader {
  suspend fun load(
    host: Wasmo.Host,
    appSlug: AppSlug,
    wasiP1: Wasi.Host, // I'm assuming what we really want to do here is provide the worlds somehow instead
    hostThread: HostThread, // Not sure about this either, but hack hack.... Hopefully once this works it becomes more apparent.
  ): Wasmo.Guest?
}
