package wit.wasi.clocks.v0_2_0

import com.wasmo.assertRoundTrip
import kotlin.test.Test
import kotlin.time.Instant
import wit.wasi.clocks.v0_3_0.Adapters.SystemClockInstant as WallClockDatetime
import wit.wasi.clocks.v0_3_0.RealAdapters

class RealAdaptersTest {
  @Test
  fun wallClockDatetime() {
    RealAdapters.systemClockInstant.assertRoundTrip(
      WallClockDatetime(0L, 0U),
      Instant.fromEpochSeconds(0L),
    )
    RealAdapters.systemClockInstant.assertRoundTrip(
      WallClockDatetime(-1L, 234_000_000U),
      Instant.fromEpochSeconds(-1L, 234_000_000),
    )
    RealAdapters.systemClockInstant.assertRoundTrip(
      WallClockDatetime(1L, 234_000_000U),
      Instant.fromEpochSeconds(1L, 234_000_000),
    )
    RealAdapters.systemClockInstant.assertRoundTrip(
      WallClockDatetime(1_789_561_726L, 184_208_000U),
      Instant.parse("2026-09-16T12:28:46.184208Z"),
    )
  }
}
