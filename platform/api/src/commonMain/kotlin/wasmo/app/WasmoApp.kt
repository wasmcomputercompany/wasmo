package wasmo.app

import wit.wasmo.http.v0_1_0.HttpService
import wit.wasmo.jobs.v0_1_0.JobHandlerFactory

abstract class WasmoApp {
  open val httpService: HttpService?
    get() = null
  open val jobHandlerFactory: JobHandlerFactory?
    get() = null

  /**
   * Invoked after an app is first installed, and after each version update.
   *
   * @param oldVersion will be 0 if this is the first install of the app.
   */
  open suspend fun afterInstall(
    oldVersion: Long,
    newVersion: Long,
  ) {
  }

  fun interface Factory {
    suspend fun create(platform: Platform): WasmoApp
  }
}
