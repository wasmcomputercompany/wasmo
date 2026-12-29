package com.wasmo.journal.server.attachments

import com.wasmo.journal.db.JournalDb
import com.wasmo.journal.server.publishing.PublishTracker
import okio.ByteString
import okio.ByteString.Companion.encodeUtf8
import wasmo.http.HttpResponse
import wasmo.http.contentType
import wit.wasi.clocks.v0_3_0.SystemClock
import wit.wasmo.http.v0_1_0.HttpRequest
import wit.wasmo.http.v0_1_0.HttpResponse

/**
 * ```
 * POST /api/entries/<token>/attachments/<token>
 * ```
 */
class PostAttachmentAction(
  private val clock: SystemClock,
  private val attachmentStore: AttachmentStore,
  private val journalDb: JournalDb,
  private val publishTracker: PublishTracker,
) {
  suspend fun post(
    entryToken: String,
    attachmentToken: String,
    request: ByteString,
    contentType: String? = null,
  ): HttpResponse {
    val now = clock.now()

    // TODO: this should all be in an enclosing transaction.

    attachmentStore.put(
      entryToken = entryToken,
      attachmentToken = attachmentToken,
      attachment = Attachment(request, contentType),
    )

    journalDb.attachmentQueries.insertAttachment(
      entry_token = entryToken,
      attachment_token = attachmentToken,
      posted_at = now,
    )

    journalDb.entryQueries.setSyncNeededAt(
      publish_needed_at = now,
      token = entryToken,
    )

    publishTracker.setPublishNeeded(now)

    return HttpResponse(
      body = "{}".encodeUtf8(),
    )
  }

  suspend fun post(
    match: MatchResult,
    request: HttpRequest,
  ) = post(
    entryToken = match.groups[1]!!.value,
    attachmentToken = match.groups[2]!!.value,
    request = request.body ?: ByteString.EMPTY,
    contentType = request.contentType,
  )

  companion object {
    val PathRegex = Regex("/api/entries/([^/]+)/attachments/([^/]+)")
  }
}
