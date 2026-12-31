package com.wasmo.wasi.cli

import okio.Sink

/**
 * This app level type contains the `stdout` and `stderr` sinks for a particular app.
 */
class AppStdio(
  val stdout: Sink,
  val stderr: Sink,
)
