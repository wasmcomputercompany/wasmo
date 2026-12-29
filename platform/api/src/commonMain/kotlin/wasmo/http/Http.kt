package wasmo.http

import okio.ByteString
import wit.wasmo.http.v0_1_0.ErrorCode
import wit.wasmo.http.v0_1_0.Header
import wit.wasmo.http.v0_1_0.HttpRequest
import wit.wasmo.http.v0_1_0.HttpRequest as WitHttpRequest
import wit.wasmo.http.v0_1_0.HttpResponse as WitHttpResponse
import wit.wasmo.http.v0_1_0.Url

class HttpException(
  val errorCode: ErrorCode,
) : Exception()

fun HttpRequest(
  method: String = "GET",
  url: String,
  headers: List<Header> = listOf(),
  body: ByteString? = null,
) = WitHttpRequest(
  method,
  Url(url),
  headers,
  body,
)

fun HttpResponse(
  code: UInt = 200U,
  headers: List<Header> = listOf(),
  body: ByteString = ByteString.EMPTY,
  unused: Unit = Unit,
) = WitHttpResponse(
  code,
  headers,
  body,
)

val WitHttpRequest.contentType: String?
  get() = headers.firstOrNull { it.name.equals(other = "content-type", ignoreCase = true) }?.value

val WitHttpResponse.isSuccessful: Boolean
  get() = code in 200U..299U

val WitHttpResponse.contentType: String?
  get() = headers.firstOrNull { it.name.equals(other = "content-type", ignoreCase = true) }?.value

expect class HttpUrl {
  val scheme: String
  val host: String
  val encodedPath: String
}

val HttpRequest.httpUrl: HttpUrl
  get() = url.value.toHttpUrl()

expect fun String.toHttpUrl(): HttpUrl
