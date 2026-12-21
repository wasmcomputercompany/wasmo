package wasmo.time

import com.wasmo.identifiers.OsScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import wit.wasi.clocks.v0_3_0.Duration
import wit.wasi.clocks.v0_3_0.SystemClock

@Inject
@SingleIn(OsScope::class)
class FakeClock : SystemClock, Clock {
  var now: Instant = Instant.fromEpochMilliseconds(0L)
  override fun now() = now

  override fun getResolution() = Duration(1U)

  /** Advance the time an arbitrary amount and return the new time. */
  fun tick() : Instant {
    now += 1.minutes
    return now
  }
}
