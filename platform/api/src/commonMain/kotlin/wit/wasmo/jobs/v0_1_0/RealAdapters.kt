package wit.wasmo.jobs.v0_1_0

import dev.wasmo.brevity.WitAdapter
import kotlin.time.Duration.Companion.nanoseconds
import wasmo.jobs.JobException
import wit.wasi.clocks.v0_3_0.Duration

internal object RealAdapters : Adapters {
  override val typesJobError = object : WitAdapter<JobError, Exception> {
    override fun toWit(value: Exception): JobError {
      return when (value) {
        is JobException -> JobError(
          message = value.message,
          retryAfter = value.retryAfter?.let { Duration(it.inWholeNanoseconds.toULong()) },
        )

        else -> JobError(
          message = value.toString(),
          retryAfter = Duration(0UL),
        )
      }
    }

    override fun fromWit(wit: JobError) =
      JobException(wit.message, wit.retryAfter?.value?.toLong()?.nanoseconds)
  }
}
