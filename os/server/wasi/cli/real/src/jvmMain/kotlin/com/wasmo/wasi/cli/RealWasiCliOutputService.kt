package com.wasmo.wasi.cli

import kotlinx.coroutines.CoroutineScope
import okio.Sink

class RealWasiCliOutputService : WasiCliOutputService {
  override fun stdout(
    scope: CoroutineScope,
    delegate: Sink,
  ) = SystemStream(scope, delegate)

  override fun stderr(
    scope: CoroutineScope,
    delegate: Sink,
  ) = SystemStream(scope, delegate)
}
