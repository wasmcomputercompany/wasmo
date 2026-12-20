package com.wasmo.installedapps

import com.wasmo.identifiers.OsScope
import com.wasmo.jobs.OsJobHandler
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import wasmox.sql.transaction
import wit.wasmo.jobs.v0_1_0.Job
import wit.wasmo.sql.v0_1_0.SqlDatabase

/**
 * TODO: This drops jobs if the app isn't currently runnable. For example, if the jobs are eligible
 *   for execution when the app is upgrading.
 */
@Inject
@SingleIn(OsScope::class)
class ApplicationJobHandler(
  private val wasmoDb: SqlDatabase,
  private val installedAppStore: InstalledAppStore,
) : OsJobHandler<ApplicationJob, Unit> {
  context(context: OsJobHandler.Context)
  override suspend fun handle(job: ApplicationJob) {
    val installedAppService = wasmoDb.transaction {
      installedAppStore.get(job.installedAppId)
    }

    if (installedAppService == null) return
    val app = installedAppService.app() ?: return
    val jobHandlerFactory = app.jobHandlerFactory ?: return
    val jobHandler = jobHandlerFactory.get(job.queueName)

    // TODO: handle dead letter
    jobHandler.handle(Job(job.data))
  }
}
