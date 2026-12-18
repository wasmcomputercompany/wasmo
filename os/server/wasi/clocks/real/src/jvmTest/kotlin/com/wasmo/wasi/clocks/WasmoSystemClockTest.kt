package com.wasmo.wasi.clocks

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isLessThan
import kotlin.test.Test
import wasmo.time.FakeClock
import wit.wasi.clocks.v0_3_0.Duration

class WasmoSystemClockTest {
  @Test
  fun `check resolution`() {
    val clock = FakeClock()
    val systemClock = WasmoSystemClock(clock)
    assertThat(systemClock.getResolution()).isEqualTo(Duration(1u))
  }

  @Test
  fun `now follows the injected clock`() {
    val clock = FakeClock()
    val systemClock = WasmoSystemClock(clock)

    val timepoint1 = systemClock.now()
    assertThat(timepoint1).isEqualTo(clock.now())
    clock.tick()
    val timepoint2 = systemClock.now()
    assertThat(timepoint1).isLessThan(timepoint2)
    assertThat(timepoint2).isEqualTo(clock.now())
  }

}
