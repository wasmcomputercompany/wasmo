package com.wasmo.journal.server.publishing

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.wasmo.journal.api.Visibility
import com.wasmo.journal.db.Entry
import com.wasmo.journal.db.EntryId
import kotlin.test.Test
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import okio.Buffer

class SiteRendererTest {
  @Test
  fun `happy path`() = runTest {
    val siteRenderer = SiteRenderer(true)
    val content = Buffer()
    context(content) {
      siteRenderer.renderEntryToHtml(
        Entry(
          id = EntryId(1L),
          token = "aaaaabbbbbcccccdddddeeeee",
          version = 1L,
          visibility = Visibility.Published,
          publish_needed_at = Instant.fromEpochMilliseconds(124L),
          date = Instant.fromEpochSeconds(123L),
          slug = "hello-world",
          title = "Hello, Journal",
          body = "This is my first journal entry!",
        ),
      )
    }
    assertThat(content.readUtf8()).isEqualTo(
      """
      |<html>
      |  <head>
      |    <meta charset="utf-8">
      |    <title>Hello, Journal</title>
      |  </head>
      |  <body>
      |    <h1>Hello, Journal</h1>
      |    <p>This is my first journal entry!</p>
      |  </body>
      |</html>
      |
      """.trimMargin(),
    )
  }
}
