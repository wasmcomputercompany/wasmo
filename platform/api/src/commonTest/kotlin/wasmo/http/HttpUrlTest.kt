package wasmo.http

import assertk.assertThat
import assertk.assertions.isEqualTo
import kotlin.test.Test

class HttpUrlTest {
  @Test
  fun `happy path`() {
    val url = "https://journal-jesse99.wasmo.com/look/a1".toHttpUrl()
    assertThat(url.toString()).isEqualTo("https://journal-jesse99.wasmo.com/look/a1")
    assertThat(url.scheme).isEqualTo("https")
    assertThat(url.host).isEqualTo("journal-jesse99.wasmo.com")
    assertThat(url.encodedPath).isEqualTo("/look/a1")
  }
}
