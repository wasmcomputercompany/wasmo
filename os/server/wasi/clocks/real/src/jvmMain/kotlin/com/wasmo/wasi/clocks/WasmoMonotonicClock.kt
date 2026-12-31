package com.wasmo.wasi.clocks

import com.wasmo.identifiers.InstalledAppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.time.Duration.Companion.nanoseconds
import kotlin.time.TimeSource
import kotlinx.coroutines.delay
import wit.wasi.clocks.v0_3_0.Duration
import wit.wasi.clocks.v0_3_0.MonotonicClock
import wit.wasi.clocks.v0_3_0.MonotonicClock.Mark

@Inject
@SingleIn(InstalledAppScope::class) // To avoid leaking server uptime.
class WasmoMonotonicClock(
  timeSource: TimeSource,
) : MonotonicClock {
  /** A mark taken at MonotonicClock construction */
  private val mark = timeSource.markNow()

  override fun now(): Mark {
    return Mark(mark.elapsedNow().inWholeNanoseconds.toULong())
  }

  override suspend fun waitUntil(when_: Mark) {
    delay(when_.value.toKotlinDuration() - mark.elapsedNow())
  }

  override suspend fun waitFor(howLong: Duration) {
    delay(howLong.value.toKotlinDuration())
  }

  // Linux reports 1 ns precision for its clock. We may eventually want a more accurate
  // configuration or test the resolution on startup.
  override fun getResolution(): Duration = Duration(1u)

  // This means that our duration is limited to about 292 years compared to the WASI 584 years.
  private fun ULong.toKotlinDuration() =
    coerceAtMost(Long.MAX_VALUE.toULong()).toLong().nanoseconds
}
