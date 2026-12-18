package com.wasmo.wasi.cli

import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineScope
import okio.Sink
import wit.wasi.cli.v0_3_0.Stdin

@Inject
class RealWasiCliService : WasiCliService {
  override fun stdout(
    scope: CoroutineScope,
    delegate: Sink,
  ) = SystemStream(scope, delegate)

  override fun stderr(
    scope: CoroutineScope,
    delegate: Sink,
  ) = SystemStream(scope, delegate)

  override fun stdin(
    scope: CoroutineScope,
  ): Stdin = AutoClosingStdin(scope)
}
