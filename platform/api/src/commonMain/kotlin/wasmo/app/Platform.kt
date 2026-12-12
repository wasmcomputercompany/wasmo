package wasmo.app

import kotlin.time.Clock
import wasmo.downloader.Downloader
import wasmo.sql.SqlService
import wit.wasmo.http.v0_1_0.HttpService
import wit.wasmo.jobs.v0_1_0.JobQueueFactory
import wit.wasmo.objectstore.v0_1_0.ObjectStore

interface Platform {
  val clock: Clock
  val httpService: HttpService
  val objectStore: ObjectStore
  val downloader: Downloader
  val sqlService: SqlService
  val jobQueueFactory: JobQueueFactory
}
