package com.wasmo.wasi.p1

import com.wasmo.identifiers.InstalledAppScope
import com.wasmo.wasi.cli.AppStdio
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import java.io.IOException
import okio.Buffer
import wit.wasi.clocks.v0_3_0.MonotonicClock
import wit.wasi.clocks.v0_3_0.SystemClock
import wit.wasi.random.v0_3_0.Random
import wit.wasi.v0_1.ClockId
import wit.wasi.v0_1.Errno
import wit.wasi.v0_1.Event
import wit.wasi.v0_1.STDERR
import wit.wasi.v0_1.STDOUT
import wit.wasi.v0_1.Subscription
import wit.wasi.v0_1.Wasi

/**
 * A simplified implementation of Wasi P1.
 *
 * It handles a subset of performant calls but otherwise errors.
 * It handles:
 *  - getTime for `realtime` and `monotonic` only
 *  - write for `STDOUT` and `STDERR` only
 *  - randomGet up to the maximum bytes the underlying random implementation will support only
 *
 *  We purposely don't support poll as that call will not perform well as it blocks the whole app.
 */
@Inject
@SingleIn(InstalledAppScope::class)
class WasmoWasiP1Host(
  private val stdio: AppStdio,
  private val systemClock: SystemClock,
  private val monotonicClock: MonotonicClock,
  private val random: Random,
) : Wasi.Host {
  override fun getTime(clockId: ClockId): Long {
    return when (clockId) {
      ClockId.realtime -> {
        val now = systemClock.now()
        val seconds = now.epochSeconds
        val nanos = now.nanosecondsOfSecond
        seconds * 1_000_000_000L + nanos
      }
      ClockId.monotonic -> monotonicClock.now().value.toLong()
      else -> error("wasi.p1.getTime - unsupported clock: $clockId")
    }
  }

  override fun write(fd: Int, buffer: Buffer): Errno {
    val sink = when (fd) {
      STDOUT -> stdio.stdout
      STDERR -> stdio.stderr
      else -> return Errno.badf
    }
    try {
      sink.write(buffer, buffer.size)
      sink.flush()
      return Errno.success
    } catch (_: IOException) {
      return Errno.io
    }
  }

  override fun poll(subscriptions: List<Subscription>): List<Event> {
    error("unexpected call to wasi.p1.poll, subscriptions.size=${subscriptions.size}, subscriptions.first=${subscriptions.firstOrNull()}")
  }

  override fun randomGet(byteCount: Int): ByteArray {
    val bytes = random.getRandomBytes(byteCount.toULong()).toByteArray()
    check(bytes.size == byteCount) { "too many bytes requested by wasi.p1.randomGet, byteCount=$byteCount" }
    return bytes
  }

  override fun procExit(code: Int) {
    error("unexpected call to wasi.p1.proc_exit, code=$code")
  }
}
