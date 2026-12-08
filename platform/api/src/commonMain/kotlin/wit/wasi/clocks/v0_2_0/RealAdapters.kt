package wit.wasi.clocks.v0_2_0

import dev.wasmo.brevity.WitAdapter
import kotlin.time.Instant
import wit.wasi.clocks.v0_2_0.Adapters.WallClockDatetime

internal object RealAdapters : Adapters {
  override val wallClockDatetime = object : WitAdapter<WallClockDatetime, Instant> {
    override fun fromWit(wit: WallClockDatetime) =
      Instant.fromEpochSeconds(wit.seconds.toLong(), wit.nanoseconds.toInt())

    override fun toWit(value: Instant) =
      WallClockDatetime(value.epochSeconds.toULong(), value.nanosecondsOfSecond.toUInt())
  }
}
