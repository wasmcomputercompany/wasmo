package com.wasmo.journal.server

import com.wasmo.journal.server.publishing.SitePublisher
import wit.wasmo.jobs.v0_1_0.JobHandlerFactory
import wit.wasmo.jobs.v0_1_0.JobHandlerFactory.JobHandler

class JournalJobHandlerFactory(
  val sitePublisher: SitePublisher,
) : JobHandlerFactory {
  override fun get(queueName: String): JobHandler {
    return when (queueName) {
      SitePublisher.QueueName -> sitePublisher

      else -> error("unexpected queue name: $queueName")
    }
  }
}
