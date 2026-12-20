package com.wasmo.testing.apps

import com.wasmo.events.EventListener
import com.wasmo.identifiers.AppSlug
import com.wasmo.identifiers.OsScope
import com.wasmo.identifiers.WasmoFileAddress.Companion.toWasmoFileAddress
import com.wasmo.packaging.AppManifest
import com.wasmo.packaging.Launcher
import com.wasmo.packaging.TargetSdk1
import com.wasmo.testing.events.AfterInstallEvent
import com.wasmo.testing.jobs.FakeJobHandler
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import wasmo.app.WasmoAppFactory
import wit.wasmo.http.v0_1_0.HttpService
import wit.wasmo.jobs.v0_1_0.JobHandlerFactory
import wit.wasmo.platform.v0_1_0.Wasmo

class SnakeApp(
  val eventListener: EventListener,
  val host: Wasmo.Host,
) : Wasmo.Guest {
  override val jobHandlerFactory: JobHandlerFactory
    get() = FakeJobHandler.Factory(Slug, eventListener)

  override val httpService: HttpService
    get() = NullHttpService

  override suspend fun afterInstall(oldVersion: Long, newVersion: Long) {
    eventListener.onEvent(
      AfterInstallEvent(
        appSlug = Slug,
        oldVersion = oldVersion,
        newVersion = newVersion,
      ),
    )
  }

  @Inject
  @SingleIn(OsScope::class)
  class Factory(
    val eventListener: EventListener,
  ) : WasmoAppFactory {
    val appManifest = AppManifest(
      version = 3L,
      target = TargetSdk1,
      launcher = Launcher(
        label = "Snake",
      ),
    )
    val publishedApp = PublishedApp(
      wasmoFileAddress = "https://example.com/snake/v3/snake.wasmo".toWasmoFileAddress(),
      slug = Slug,
      appManifest = appManifest,
      resources = mapOf(),
      factory = this,
    )

    override suspend fun create(host: Wasmo.Host) = SnakeApp(
      eventListener = eventListener,
      host = host,
    )
  }

  companion object {
    val Slug = AppSlug("snake")
  }
}
