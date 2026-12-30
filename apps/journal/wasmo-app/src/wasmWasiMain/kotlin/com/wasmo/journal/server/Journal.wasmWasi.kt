package com.wasmo.journal.server

import wit.wasmo.http.v0_1_0.HttpService
import wit.wasmo.jobs.v0_1_0.JobHandlerFactory
import wit.wasmo.platform.v0_1_0.Wasmo
import wit.wasmo.platform.v0_1_0.guest
import wit.wasmo.platform.v0_1_0.host

@Suppress("DEPRECATION") // https://youtrack.jetbrains.com/issue/KT-63218
@OptIn(ExperimentalStdlibApi::class)
@EagerInitialization
val actuallyInitialize = run {
  Wasmo.guest = object : Wasmo.Guest {
    override lateinit var httpService: HttpService
      private set
    override lateinit var jobHandlerFactory: JobHandlerFactory
      private set

    override suspend fun afterInstall(oldVersion: Long, newVersion: Long) {
      val factory = JournalWasmoApp.Factory()
      val wasmoApp = factory.create(Wasmo.host)
      httpService = wasmoApp.httpService
      jobHandlerFactory = wasmoApp.jobHandlerFactory
      wasmoApp.afterInstall(oldVersion, newVersion)
    }
  }
}
