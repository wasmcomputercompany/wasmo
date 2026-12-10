package com.wasmo.wasi

import kotlinx.coroutines.CoroutineScope
import okio.Sink

class RealWasiService : WasiService {
  override fun stdout(
    scope: CoroutineScope,
    delegate: Sink,
  ) = SystemStream(scope, delegate)

  override fun stderr(
    scope: CoroutineScope,
    delegate: Sink,
  ) = SystemStream(scope, delegate)
}
