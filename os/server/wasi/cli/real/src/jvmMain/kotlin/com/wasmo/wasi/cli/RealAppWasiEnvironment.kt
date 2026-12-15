package com.wasmo.wasi.cli

import wit.wasi.cli.v0_3_0.Environment

/**
 * This currently returns no environment at all. May be filled in later if warranted.
 */
class RealAppWasiEnvironment : Environment {
  override fun getEnvironment(): List<Pair<String, String>> {
    return emptyList()
  }

  override fun getArguments(): List<String> {
    return emptyList()
  }

  override fun getInitialCwd(): String? {
    return null
  }
}
