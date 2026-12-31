package com.wasmo.wasi.clocks

import com.wasmo.identifiers.OsScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.time.Clock
import kotlin.time.Instant
import wit.wasi.clocks.v0_3_0.Duration
import wit.wasi.clocks.v0_3_0.SystemClock

@Inject
@SingleIn(OsScope::class)
class WasmoSystemClock(
  private val clock: Clock,
) : SystemClock {
  override fun now(): Instant {
    return clock.now()
  }

  // Linux reports 1 ns precision for its clock. We may eventually want a more accurate
  // configuration or test the resolution on startup.
  override fun getResolution(): Duration = Duration(1u)
}
