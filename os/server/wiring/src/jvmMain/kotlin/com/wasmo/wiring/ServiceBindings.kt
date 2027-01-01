package com.wasmo.wiring

import com.wasmo.api.routes.RouteCodec
import com.wasmo.common.routes.RealRouteCodec
import com.wasmo.computers.AppCatalog
import com.wasmo.computers.loadDefaultAppCatalogFromResources
import com.wasmo.framework.ContentTypeDatabase
import com.wasmo.framework.MDN
import com.wasmo.http.OkHttpClientHttpService
import com.wasmo.identifiers.AppSlug
import com.wasmo.identifiers.Deployment
import com.wasmo.identifiers.HostnamePatterns
import com.wasmo.identifiers.OsScope
import com.wasmo.identifiers.hostnamePatterns
import com.wasmo.journal.server.JournalWasmoApp
import com.wasmo.wasm.AppLoader
import com.wasmo.wasm.JvmAppLoader
import com.wasmo.wasm.WasmAppLoader
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import io.ktor.server.application.Application
import io.ktor.server.engine.EmbeddedServer
import kotlin.time.Clock
import kotlin.time.TimeSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import okhttp3.Call
import okhttp3.Dns
import okhttp3.OkHttpClient
import okio.FileSystem
import wasmo.app.WasmoAppFactory
import wit.wasmo.http.v0_1_0.HttpService

@BindingContainer
abstract class ServiceBindings {
  @Binds
  abstract fun bindCallFactory(real: OkHttpClient): Call.Factory

  @Binds
  abstract fun bindHttpClient(real: OkHttpClientHttpService): HttpService

  @Binds
  abstract fun bindRouteCodecFactory(real: RealRouteCodec.Factory): RouteCodec.Factory

  companion object {

    @Provides
    @SingleIn(OsScope::class)
    fun provideClock(): Clock = Clock.System

    @Provides
    @SingleIn(OsScope::class)
    fun provideTimeSource(): TimeSource = TimeSource.Monotonic

    @Provides
    @SingleIn(OsScope::class)
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
      .dns(LocalhostSubdomainsDns(Dns.SYSTEM))
      .build()

    @Provides
    @SingleIn(OsScope::class)
    fun provideApplication(
      server: EmbeddedServer<*, *>,
    ): Application = server.application

    @Provides
    @SingleIn(OsScope::class)
    fun provideCoroutineScope(): CoroutineScope = CoroutineScope(Dispatchers.Default)

    @Provides
    @SingleIn(OsScope::class)
    fun provideAppCatalog(deployment: Deployment): AppCatalog =
      loadDefaultAppCatalogFromResources(deployment.baseUrl)

    @Provides
    @SingleIn(OsScope::class)
    fun provideFileSystem(): FileSystem = FileSystem.SYSTEM

    @Provides
    @SingleIn(OsScope::class)
    fun provideWasmoAppFactories(): Map<AppSlug, WasmoAppFactory> = mapOf(
      AppSlug("journal") to JournalWasmoApp.Factory(),
    )

    @Provides
    @SingleIn(OsScope::class)
    fun provideContentTypeDatabase(): ContentTypeDatabase = ContentTypeDatabase.MDN

    @Provides
    @SingleIn(OsScope::class)
    fun provideHostnamePatterns(deployment: Deployment): HostnamePatterns =
      deployment.hostnamePatterns()

    @Provides
    @SingleIn(OsScope::class)
    fun provideAppLoader(jvm: JvmAppLoader, wasm: WasmAppLoader): AppLoader =
      if (System.getenv("WASMO_ROOT") != null) wasm else jvm
  }
}
