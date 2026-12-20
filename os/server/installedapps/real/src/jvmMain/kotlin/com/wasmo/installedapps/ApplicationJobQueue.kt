package com.wasmo.installedapps

import com.wasmo.identifiers.InstalledAppId
import com.wasmo.identifiers.InstalledAppScope
import com.wasmo.jobs.OsJobQueue
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.time.Instant
import wasmox.sql.transaction
import wit.wasmo.jobs.v0_1_0.Job
import wit.wasmo.jobs.v0_1_0.JobQueue
import wit.wasmo.jobs.v0_1_0.JobQueueFactory
import wit.wasmo.sql.v0_1_0.SqlDatabase

/**
 * Adapts the platform's installed app [JobQueue] to the OS job queue.
 */
class ApplicationJobQueue private constructor(
  private val jobQueue: OsJobQueue<ApplicationJob>,
  private val installedAppId: InstalledAppId,
  private val wasmoDb: SqlDatabase,
  private val queueName: String,
) : JobQueue() {

  override suspend fun enqueue(job: Job, executeAt: Instant?) {
    wasmoDb.transaction {
      jobQueue.enqueue(
        ApplicationJob(installedAppId, queueName, job.value, executeAt),
      )
    }
  }

  override suspend fun cancel(job: Job) {
    wasmoDb.transaction {
      jobQueue.cancel(
        ApplicationJob(installedAppId, queueName, job.value, null),
      )
    }
  }

  @Inject
  @SingleIn(InstalledAppScope::class)
  class Factory(
    val jobQueue: OsJobQueue<ApplicationJob>,
    val installedAppId: InstalledAppId,
    val wasmoDb: SqlDatabase,
  ) : JobQueueFactory {
    override fun get(name: String) = ApplicationJobQueue(
      jobQueue = jobQueue,
      installedAppId = installedAppId,
      wasmoDb = wasmoDb,
      queueName = name,
    )
  }
}
