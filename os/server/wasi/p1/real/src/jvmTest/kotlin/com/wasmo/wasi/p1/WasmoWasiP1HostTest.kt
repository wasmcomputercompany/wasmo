package com.wasmo.wasi.p1

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.messageContains
import com.wasmo.wasi.cli.AppStdio
import com.wasmo.wasi.clocks.WasmoMonotonicClock
import com.wasmo.wasi.random.WasmoRandom
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlin.time.TestTimeSource
import okio.Buffer
import wasmo.time.FakeClock
import wit.wasi.v0_1.ClockId
import wit.wasi.v0_1.Errno
import wit.wasi.v0_1.STDERR
import wit.wasi.v0_1.STDOUT
import wit.wasi.v0_1.Subscription

class WasmoWasiP1HostTest {
  private val stdout = Buffer()
  private val stderr = Buffer()
  private val clock = FakeClock()
  private val timeSource = TestTimeSource()
  private val host = WasmoWasiP1Host(
    stdio = AppStdio(stdout = stdout, stderr = stderr),
    systemClock = clock,
    monotonicClock = WasmoMonotonicClock(timeSource),
    random = WasmoRandom(),
  )

  @Test
  fun `io lands in the right streams`() {
    val errResponse = host.write(STDERR, Buffer().writeUtf8("boom"))
    val outResponse = host.write(STDOUT, Buffer().writeUtf8("shakalaka"))
    assertThat(errResponse).isEqualTo(Errno.success)
    assertThat(outResponse).isEqualTo(Errno.success)
    assertThat(stderr.readUtf8()).isEqualTo("boom")
    assertThat(stdout.readUtf8()).isEqualTo("shakalaka")
  }

  @Test
  fun `unknown fd write returns error and writes nothing`() {
    val errno = host.write(22, Buffer().writeUtf8("to nowhere"))
    assertThat(errno).isEqualTo(Errno.badf)
    assertThat(stderr.size).isEqualTo(0L)
    assertThat(stdout.size).isEqualTo(0L)
  }

  @Test
  fun `test the realtime clock`() {
    clock.now = Instant.fromEpochSeconds(1, 500)
    val realtime = host.getTime(ClockId.realtime)
    assertThat(realtime).isEqualTo(1_000_000_500L)
  }

  @Test
  fun `test the monotonic clock`() {
    val markOne = host.getTime(ClockId.monotonic)
    assertThat(markOne).isEqualTo(0L)
    timeSource.plusAssign(5.seconds)
    val markTwo = host.getTime(ClockId.monotonic)
    assertThat(markTwo).isEqualTo(5_000_000_000L)
  }

  @Test
  fun `unsupported clocks fail`() {
    val e1 = assertFailsWith<IllegalStateException> {
      host.getTime(ClockId.process_cputime_id)
    }
    assertThat(e1).messageContains("process_cputime_id")
    val e2 = assertFailsWith<IllegalStateException> {
      host.getTime(ClockId.thread_cputime_id)
    }
    assertThat(e2).messageContains("thread_cputime_id")
  }

  @Test
  fun `random works up to a point`() {
    val bytes = host.randomGet(21)
    assertThat(bytes.size).isEqualTo(21)
    val e = assertFailsWith<IllegalStateException> {
      host.randomGet(65_537)
    }
    assertThat(e).messageContains("too many bytes requested by wasi.p1.randomGet")
  }

  @Test
  fun `poll fails`() {
    val e1 = assertFailsWith<IllegalStateException> {
      host.poll(listOf())
    }
    assertThat(e1).messageContains("subscriptions.size=0")
    val e2 = assertFailsWith<IllegalStateException> {
      host.poll(listOf(Subscription.Read(userdata = 42uL)))
    }
    assertThat(e2).messageContains("subscriptions.size=1")
  }

  @Test
  fun `procExit fails`() {
    val e = assertFailsWith<IllegalStateException> {
      host.procExit(0)
    }
    assertThat(e).messageContains("unexpected call to wasi.p1.proc_exit")
  }
}
