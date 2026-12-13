package wit.wasmo.transfers.v0_1_0

import dev.wasmo.brevity.WitAdapter
import wasmo.transfers.TransferServiceException

internal object RealAdapters : Adapters {
  override val typesErrorCode = object : WitAdapter<ErrorCode, Exception> {
    override fun fromWit(wit: ErrorCode) =
      TransferServiceException(wit)

    override fun toWit(value: Exception) =
      ErrorCode.InternalError(value.toString())
  }
}
