package wit.wasi.clocks.v0_3_0

import dev.wasmo.brevity.WitAdapter
import kotlin.time.Instant
import wit.wasi.clocks.v0_3_0.Adapters.SystemClockInstant

internal object RealAdapters : Adapters {
  override val systemClockInstant = object : WitAdapter<SystemClockInstant, Instant> {
    override fun fromWit(wit: SystemClockInstant) =
      Instant.fromEpochSeconds(wit.seconds, wit.nanoseconds.toInt())

    override fun toWit(value: Instant) =
      SystemClockInstant(value.epochSeconds, value.nanosecondsOfSecond.toUInt())
  }
}
