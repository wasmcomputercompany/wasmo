package com.wasmo.wasi.cli

import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isInstanceOf
import assertk.assertions.isNotSameInstanceAs
import assertk.assertions.isTrue
import dev.wasmo.brevity.Result
import kotlin.test.Test
import kotlinx.coroutines.test.runTest

class AutoClosingStdinTest {
  @Test
  fun `result is closed and done`() = runTest {
    val stdin = AutoClosingStdin(backgroundScope)
    val [stream, result] = stdin.readViaStream()

    assertThat(stream.receive()).isEmpty()
    assertThat(result.await()).isInstanceOf<Result.Ok<*, *>>()
  }

  @Test
  fun `stream has ended before anything runs`() = runTest {
    val stdin = AutoClosingStdin(backgroundScope)
    val stream = stdin.readViaStream().first

    assertThat(stream.senderClosed).isTrue()
  }

  @Test
  fun `each call gets its own stream and result`() = runTest {
    val stdin = AutoClosingStdin(backgroundScope)
    val [stream1, result1] = stdin.readViaStream()
    val [stream2, result2] = stdin.readViaStream()

    assertThat(result1).isNotSameInstanceAs(result2)
    assertThat(stream1.receive()).isEmpty()
    assertThat(stream2.receive()).isEmpty()
    assertThat(result1.await()).isInstanceOf<Result.Ok<*, *>>()
    assertThat(result2.await()).isInstanceOf<Result.Ok<*, *>>()
  }

}
