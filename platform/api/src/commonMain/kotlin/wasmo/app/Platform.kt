package wasmo.app

import kotlin.time.Clock
import wasmo.sql.SqlService
import wit.wasmo.http.v0_1_0.HttpService
import wit.wasmo.jobs.v0_1_0.JobQueueFactory
import wit.wasmo.objectstore.v0_1_0.ObjectStore
import wit.wasmo.transfers.v0_1_0.TransferService

interface Platform {
  val clock: Clock
  val httpService: HttpService
  val objectStore: ObjectStore
  val transferService: TransferService
  val sqlService: SqlService
  val jobQueueFactory: JobQueueFactory
}
