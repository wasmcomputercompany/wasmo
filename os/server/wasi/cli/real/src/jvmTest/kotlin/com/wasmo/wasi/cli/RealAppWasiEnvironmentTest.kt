package com.wasmo.wasi.cli

import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isNull
import kotlin.test.Test
import kotlinx.coroutines.test.runTest

class RealAppWasiEnvironmentTest {
  @Test
  fun `check Environment is empty`() = runTest {
    val environment = RealAppWasiEnvironment()
    assertThat(environment.getEnvironment()).isEmpty()
    assertThat(environment.getArguments()).isEmpty()
    assertThat(environment.getInitialCwd()).isNull()
  }
}
