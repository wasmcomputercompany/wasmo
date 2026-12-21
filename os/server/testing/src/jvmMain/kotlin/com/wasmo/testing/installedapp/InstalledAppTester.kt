package com.wasmo.testing.installedapp

import com.wasmo.framework.Response
import com.wasmo.identifiers.AppSlug
import com.wasmo.identifiers.ComputerSlug
import com.wasmo.identifiers.Deployment
import com.wasmo.installedapps.InstalledAppService
import com.wasmo.installedapps.InstalledAppStore
import com.wasmo.testing.apps.PublishedApp
import com.wasmo.testing.client.ClientTester
import com.wasmo.testing.framework.ResponseBodySnapshot
import com.wasmo.wasm.AppLoader
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import okhttp3.HttpUrl
import wasmox.sql.transaction
import wit.wasmo.platform.v0_1_0.Wasmo
import wit.wasmo.sql.v0_1_0.SqlDatabase

/**
 * Tests an app installed on a specific computer.
 */
@AssistedInject
class InstalledAppTester private constructor(
  private val deployment: Deployment,
  private val wasmoDb: SqlDatabase,
  private val appLoader: AppLoader,
  private val installedAppStore: InstalledAppStore,
  @Assisted private val client: ClientTester,
  @Assisted val publishedApp: PublishedApp,
  @Assisted val computerSlug: ComputerSlug,
) {
  val slug: AppSlug
    get() = publishedApp.slug

  val url: HttpUrl
    get() = deployment.baseUrl.newBuilder()
      .host("${publishedApp.slug}-$computerSlug.${deployment.baseUrl.host}")
      .build()
  val iconUrl: HttpUrl
    get() = url.resolve("/maskable-icon.svg")!!

  suspend fun load(): Wasmo.Guest {
    val installedAppService = installedAppService()
    return appLoader.load(installedAppService.host, publishedApp.slug)
      ?: error("failed to load ${installedAppService.slug}")
  }

  private suspend fun installedAppService(): InstalledAppService {
    return wasmoDb.transaction {
      installedAppStore.getOrNull(
        client = client.clientAuthenticator.get(),
        computerSlug = computerSlug,
        appSlug = publishedApp.slug,
      )!!
    }
  }

  suspend fun call(path: String): Response<ResponseBodySnapshot> {
    return client.call().callApp(
      url = url.resolve(path)!!,
    )
  }

  @AssistedFactory
  interface Factory {
    fun create(
      client: ClientTester,
      publishedApp: PublishedApp,
      computerSlug: ComputerSlug,
    ): InstalledAppTester
  }
}
