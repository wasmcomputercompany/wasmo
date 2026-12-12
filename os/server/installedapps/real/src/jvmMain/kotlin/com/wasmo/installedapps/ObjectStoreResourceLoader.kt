package com.wasmo.installedapps

import com.wasmo.identifiers.ForInstalledApp
import com.wasmo.identifiers.InstalledAppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import okio.ByteString
import wasmo.objectstore.GetObjectRequest
import wit.wasmo.objectstore.v0_1_0.ObjectStore

@Inject
@SingleIn(InstalledAppScope::class)
class ObjectStoreResourceLoader(
  private val appManifestLoader: AppManifestLoader,
  @ForInstalledApp private val objectStore: ObjectStore,
) : ResourceLoader {
  override suspend fun loadOrNull(resourcePath: String): ByteString? {
    check(resourcePath.startsWith("/"))

    val appManifest = appManifestLoader.load()
    val getObjectResponse = objectStore.get(
      request = GetObjectRequest(
        key = "resources/v${appManifest.version}$resourcePath",
      ),
    )

    val responseBody = getObjectResponse.value
      ?: return null

    return responseBody
  }
}
