package com.wasmo.installedapps

import com.wasmo.api.InstalledAppSnapshot
import com.wasmo.identifiers.AppSlug
import okhttp3.HttpUrl
import wit.wasmo.platform.v0_1_0.Wasmo

interface InstalledAppService {
  val slug: AppSlug
  val appManifestLoader: AppManifestLoader
  val url: HttpUrl
  val httpService: InstalledAppHttpService
  val host: Wasmo.Host

  suspend fun <T> withApp(block: suspend (Wasmo.Guest) -> T): T?

  suspend fun homeUrl(): HttpUrl

  suspend fun maskableIconUrl(): HttpUrl

  suspend fun snapshot(): InstalledAppSnapshot
}
