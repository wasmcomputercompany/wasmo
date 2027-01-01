package com.wasmo.installedapps

import com.wasmo.api.InstalledAppSnapshot
import com.wasmo.identifiers.AppSlug
import com.wasmo.identifiers.ComputerSlug
import com.wasmo.identifiers.Deployment
import com.wasmo.identifiers.ForInstalledApp
import com.wasmo.identifiers.InstalledAppScope
import com.wasmo.wasm.AppLoader
import dev.wasmo.brevity.HostThread
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import wit.wasi.v0_1.Wasi
import wit.wasmo.platform.v0_1_0.Wasmo

@Inject
@SingleIn(InstalledAppScope::class)
class RealInstalledAppService(
  private val deployment: Deployment,
  private val computerSlug: ComputerSlug,
  private val httpServiceProvider: Lazy<InstalledAppHttpService>,
  private val loader: AppLoader,
  override val slug: AppSlug,
  override val appManifestLoader: AppManifestLoader,
  @ForInstalledApp override val host: Wasmo.Host,
  @ForInstalledApp private val hostThread: HostThread,
  private val wasiP1: Wasi.Host
) : InstalledAppService {
  override val url: HttpUrl
    get() = deployment.baseUrl.newBuilder()
      .host("$slug-$computerSlug.${deployment.baseUrl.host}")
      .build()

  override val httpService: InstalledAppHttpService
    get() = httpServiceProvider.value

  // TODO: memoize this properly.
  private val mutex = Mutex()
  private var loaded = false
  private var guest: Wasmo.Guest? = null
  override suspend fun <T> withApp(block: suspend (Wasmo.Guest) -> T): T? =
    mutex.withLock {
        withContext(hostThread.dispatcher) {
        if (!loaded) {
          guest = loader.load(host, slug, wasiP1, hostThread)
          loaded = true
        }
        guest?.let { block(it) }
      }
    }

  override suspend fun homeUrl(): HttpUrl {
    val appManifest = appManifestLoader.load()
    return appManifest.launcher?.home_path
      ?.let { url.resolve(it) }
      ?: url
  }

  override suspend fun maskableIconUrl(): HttpUrl {
    val appManifest = appManifestLoader.load()
    return appManifest.launcher?.maskable_icon_path
      ?.let { url.resolve(it) }
      ?: url.resolve("/maskable-icon.svg")!!
  }

  override suspend fun snapshot(): InstalledAppSnapshot {
    val appManifest = appManifestLoader.load()
    return InstalledAppSnapshot(
      slug = slug,
      launcherLabel = appManifest.launcher?.label ?: slug.value,
      maskableIconUrl = maskableIconUrl().toString(),
      homeUrl = homeUrl().toString(),
    )
  }
}
