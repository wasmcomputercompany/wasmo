package wit.wasmo.http.v0_1_0

import dev.wasmo.brevity.WitAdapter
import wasmo.http.HttpException

internal object RealAdapters : Adapters {
  override val typesErrorCode = object : WitAdapter<ErrorCode, Exception> {
    override fun fromWit(wit: ErrorCode) =
      HttpException(wit)

    override fun toWit(value: Exception) =
      ErrorCode.InternalError(value.toString())
  }
}
