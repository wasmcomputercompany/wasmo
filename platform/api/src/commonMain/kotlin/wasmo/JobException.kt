package wasmo

import kotlin.time.Duration

class JobException(
  message: String?,
  val retryAfter: Duration? = null,
) : Exception(message)
