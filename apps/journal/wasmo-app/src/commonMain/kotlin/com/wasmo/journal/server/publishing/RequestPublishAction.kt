package com.wasmo.journal.server.publishing

import com.wasmo.journal.api.PublishState
import com.wasmo.journal.api.RequestPublishRequest
import okio.ByteString
import wit.wasmo.jobs.v0_1_0.Job
import wit.wasmo.jobs.v0_1_0.JobQueue

/**
 * ```
 * POST /api/request-publish
 * ```
 */
class RequestPublishAction(
  private val publishSiteJobQueue: JobQueue,
  private val publishTracker: PublishTracker,
) {
  suspend fun requestPublish(request: RequestPublishRequest): PublishState {
    publishSiteJobQueue.enqueue(
      job = Job(ByteString.EMPTY),
      executeAt = null,
    )
    return publishTracker.getPublishState()
  }

  companion object {
    val PathRegex = Regex("/api/request-publish")
  }
}
