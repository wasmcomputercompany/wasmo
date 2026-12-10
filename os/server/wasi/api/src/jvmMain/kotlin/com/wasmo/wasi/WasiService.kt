package com.wasmo.wasi

import kotlinx.coroutines.CoroutineScope
import okio.Sink
import wit.wasi.cli.v0_3_0.Stderr
import wit.wasi.cli.v0_3_0.Stdout

interface WasiService {
  fun stdout(
    scope: CoroutineScope,
    delegate: Sink,
  ): Stdout

  fun stderr(
    scope: CoroutineScope,
    delegate: Sink,
  ): Stderr
}
