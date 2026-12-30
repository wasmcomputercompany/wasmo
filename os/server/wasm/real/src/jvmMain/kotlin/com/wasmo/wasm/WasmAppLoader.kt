package com.wasmo.wasm

import com.wasmo.identifiers.AppSlug
import com.wasmo.identifiers.OsScope
import dev.wasmo.brevity.HostThread
import dev.wasmo.brevity.WasmInstance
import dev.wasmo.brevity.wasi.p1.wasiP1World
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import okio.Buffer
import okio.FileSystem
import okio.Path.Companion.toPath
import wit.wasi.v0_1.ClockId
import wit.wasi.v0_1.Errno
import wit.wasi.v0_1.Event
import wit.wasi.v0_1.Subscription
import wit.wasmo.platform.v0_1_0.Wasmo
import wit.wasmo.platform.v0_1_0.World

@Inject
@SingleIn(OsScope::class)
class WasmAppLoader(
  private val hostThread: HostThread,
) : AppLoader {
  override suspend fun load(
    host: Wasmo.Host,
    appSlug: AppSlug,
  ): Wasmo.Guest? {
    val wasmoRoot = System.getenv("WASMO_ROOT") ?: error("WASMO_ROOT is not set")
    val path = "$wasmoRoot/apps/journal/wasmo-app/build/compileSync/wasmWasi/main/developmentExecutable/kotlin/wasmo-apps-journal-wasmo-app.wasm".toPath()
    val wasiP1 = FakeWasiP1()
    val wasiP1World = wasiP1World { wasiP1 }
    val wasmoWorld = Wasmo.World { host }
    WasmInstance(
      hostThread = hostThread,
      fileSystem = FileSystem.SYSTEM,
      path = path,
      name = appSlug.value,
      worlds = listOf(wasiP1World, wasmoWorld),
    )

    val guest = wasmoWorld.guest
    guest.afterInstall(0L, 1L)
    return guest
  }
}

class FakeWasiP1 : wit.wasi.v0_1.Wasi.Host {
  override fun getTime(clockId: ClockId): Long {
    TODO("Not yet implemented")
  }

  override fun poll(subscriptions: List<Subscription>): List<Event> {
    TODO("Not yet implemented")
  }

  override fun procExit(code: Int) {
    TODO("Not yet implemented")
  }

  override fun randomGet(byteCount: Int): ByteArray {
    TODO("Not yet implemented")
  }

  override fun write(fd: Int, buffer: Buffer): Errno {
    TODO("Not yet implemented")
  }
}
