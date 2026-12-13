package com.wasmo.transfers

import okio.ByteString
import wasmo.http.isSuccessful
import wasmo.objectstore.PutObjectRequest
import wit.wasmo.http.v0_1_0.HttpService
import wit.wasmo.objectstore.v0_1_0.ObjectStore
import wit.wasmo.transfers.v0_1_0.DownloadRequest
import wit.wasmo.transfers.v0_1_0.DownloadResponse
import wit.wasmo.transfers.v0_1_0.TransferService

class RealTransferService(
  val httpService: HttpService,
  val objectStore: ObjectStore,
) : TransferService {
  override suspend fun download(request: DownloadRequest): DownloadResponse {
    val httpResponse = httpService.execute(request.httpRequest)
    val httpResponseEmptyBody = httpResponse.copy(body = ByteString.EMPTY)
    val body = httpResponse.body

    if (!httpResponse.isSuccessful) {
      return DownloadResponse(
        httpResponse = httpResponseEmptyBody,
        etag = null,
      )
    }

    val putObjectResponse = objectStore.put(
      PutObjectRequest(
        key = request.objectStoreKey.value,
        value = body,
      ),
    )

    return DownloadResponse(
      httpResponse = httpResponseEmptyBody,
      etag = putObjectResponse.etag,
    )
  }
}
