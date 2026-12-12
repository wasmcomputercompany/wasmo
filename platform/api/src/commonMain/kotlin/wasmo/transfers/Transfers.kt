package wasmo.transfers

import wit.wasmo.transfers.v0_1_0.ErrorCode

class TransferServiceException(
  val errorCode: ErrorCode,
) : Exception()
