package wasmo.http

private val UrlRegex = Regex("([a-z]+)://([^/]+)(.*)")

actual data class HttpUrl(
  private val url: String,
  actual val scheme: String,
  actual val host: String,
  actual val encodedPath: String,
) {
  override fun toString() = this.url
}

actual fun String.toHttpUrl(): HttpUrl {
  val match = UrlRegex.matchEntire(this)
    ?: throw IllegalArgumentException("unexpected URL: $this")
  val groupValues = match.groupValues
  return HttpUrl(
    url = this,
    scheme = groupValues[1],
    host = groupValues[2],
    encodedPath = groupValues[3],
  )
}

