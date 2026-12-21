package com.wasmo.wasm

import com.wasmo.identifiers.AppSlug
import com.wasmo.identifiers.OsScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import wasmo.app.WasmoAppFactory
import wit.wasmo.platform.v0_1_0.Wasmo

/**
 * This app loader requires the [WamsoAppFactory] instance is callable in-process.
 */
@Inject
@SingleIn(OsScope::class)
class JvmAppLoader(
  private val factories: Map<AppSlug, WasmoAppFactory>,
) : AppLoader {
  override suspend fun load(
    host: Wasmo.Host,
    appSlug: AppSlug,
  ): Wasmo.Guest? {
    return factories[appSlug]?.create(host)
  }
}
