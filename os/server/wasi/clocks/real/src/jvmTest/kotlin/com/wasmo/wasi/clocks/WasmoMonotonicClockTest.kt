package com.wasmo.wasi.clocks

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isGreaterThan
import assertk.assertions.isLessThan
import assertk.assertions.isTrue
import kotlin.test.Test
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.testTimeSource
import wit.wasi.clocks.v0_3_0.Duration
import wit.wasi.clocks.v0_3_0.MonotonicClock.Mark


@OptIn(ExperimentalCoroutinesApi::class)
class WasmoMonotonicClockTest {

  @Test
  fun `starts at zero and follows time`() = runTest {
    val clock = WasmoMonotonicClock(testTimeSource)
    assertThat(clock.now()).isEqualTo(Mark(0u))
    delay(5.seconds)
    assertThat(clock.now()).isEqualTo(5.seconds.toMark())
  }

  @Test
  fun `different clocks are different but relative`() = runTest {
    val clock1 = WasmoMonotonicClock(testTimeSource)
    delay(3.seconds)
    val clock2 = WasmoMonotonicClock(testTimeSource)
    assertThat(clock1.now().value).isEqualTo(clock2.now().value + 3.seconds.nanos)
  }

  @Test
  fun `waitFor waits the correct amount of time`() = runTest {
    val clock = WasmoMonotonicClock(testTimeSource)
    delay(7.seconds)
    val before = clock.now()

    clock.waitFor(Duration(2.seconds.nanos))

    val after = clock.now()
    assertThat(before.value).isLessThan(after.value)
    assertThat(before.value + 2.seconds.nanos).isEqualTo(after.value)
  }

  @Test
  fun `waitUntil waits but only waits if the mark is in the future`() = runTest {
    val clock = WasmoMonotonicClock(testTimeSource)
    delay(6.seconds)
    val mark = clock.now()
    val momentInTheFuture = Mark(mark.value + 10.seconds.nanos)

    // We wait until the right moment in the future
    clock.waitUntil(momentInTheFuture)
    assertThat(clock.now()).isEqualTo(momentInTheFuture)

    // Waiting for a past mark doesn't change where we are.
    clock.waitUntil(mark)
    assertThat(clock.now()).isEqualTo(momentInTheFuture)
  }

  @Test
  fun `a maximum wait clamps properly and waits at least a day`() = runTest {
    val clock = WasmoMonotonicClock(testTimeSource)
    val job = backgroundScope.launch { clock.waitFor(Duration(ULong.MAX_VALUE)) }

    delay(1.days)
    assertThat(job.isActive).isTrue()
  }

  private fun kotlin.time.Duration.toMark(): Mark = Mark(nanos)
  private val kotlin.time.Duration.nanos: ULong get() = inWholeNanoseconds.toULong()
}
