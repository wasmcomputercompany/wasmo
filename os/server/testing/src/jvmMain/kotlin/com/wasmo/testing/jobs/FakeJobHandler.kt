package com.wasmo.testing.jobs

import com.wasmo.events.EventListener
import com.wasmo.identifiers.AppSlug
import com.wasmo.testing.events.HandleJobEvent
import wit.wasmo.jobs.v0_1_0.Job
import wit.wasmo.jobs.v0_1_0.JobHandlerFactory
import wit.wasmo.jobs.v0_1_0.JobHandlerFactory.JobHandler

/**
 * This just emits an event when a job is enqueued.
 */
class FakeJobHandler(
  val appSlug: AppSlug,
  val eventListener: EventListener,
  val queueName: String,
) : JobHandler() {
  override suspend fun handle(job: Job) {
    eventListener.onEvent(
      HandleJobEvent(
        appSlug = appSlug,
        queueName = queueName,
        job = job.value,
      ),
    )
  }

  class Factory(
    val appSlug: AppSlug,
    val eventListener: EventListener,
  ) : JobHandlerFactory {
    override fun get(name: String): JobHandler = FakeJobHandler(
      appSlug = appSlug,
      eventListener = eventListener,
      queueName = name,
    )
  }
}
