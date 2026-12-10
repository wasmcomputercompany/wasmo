package wasmo.jobqueue

import kotlin.time.Instant
import wit.wasmo.jobs.v0_1_0.Job
import wit.wasmo.jobs.v0_1_0.JobQueue
import wit.wasmo.jobs.v0_1_0.JobQueueFactory

class FakeJobQueueFactory : JobQueueFactory {
  suspend fun awaitIdle() {
  }

  override fun get(name: String) = FakeJobQueue(name)

  class FakeJobQueue internal constructor(
    private val queueName: String,
  ) : JobQueue() {
    override suspend fun enqueue(job: Job, executeAt: Instant?) {
      TODO()
    }

    override suspend fun cancel(job: Job) {
      TODO()
    }
  }
}
