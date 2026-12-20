package wasmo.app

import com.wasmo.transfers.RealTransferService
import wasmo.http.FakeHttpService
import wasmo.jobqueue.FakeJobQueueFactory
import wasmo.objectstore.FakeObjectStore
import wasmo.time.FakeClock
import wit.wasmo.sql.v0_1_0.SqlDatabaseFactory

class FakePlatform(
  override val sqlDatabaseFactory: SqlDatabaseFactory,
) : Platform {
  override val clock = FakeClock()
  override val httpService = FakeHttpService()
  override val objectStore = FakeObjectStore()
  override val transferService = RealTransferService(httpService, objectStore)
  override val jobQueueFactory = FakeJobQueueFactory()
}
