package com.wasmo.wasi.cli

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import dev.wasmo.brevity.Result
import dev.wasmo.brevity.Stream
import dev.wasmo.brevity.okio.StreamSink
import kotlin.test.Test
import kotlinx.coroutines.test.runTest
import okio.Buffer
import okio.ByteString.Companion.encodeUtf8
import okio.ForwardingSink
import okio.IOException
import okio.blackholeSink
import wit.wasi.cli.v0_3_0.ErrorCode

class SystemStreamTest {

  @Test
  fun `guest bytes reach the delegate`() = runTest {
    val delegate = Buffer()
    val stream = Stream<UByte>()
    val result = SystemStream(backgroundScope, delegate).writeViaStream(stream.receiver)

    val guest = StreamSink(stream.sender)
    guest.write(Buffer().write("Hello World".encodeUtf8()))
    guest.close()

    assertThat(result.await()).isInstanceOf<Result.Ok<*, *>>()
    assertThat(delegate.readUtf8()).isEqualTo("Hello World")
  }

  @Test
  fun `consecutive writes are concatenated`() = runTest {
    val delegate = Buffer()
    val stream = Stream<UByte>()
    val result = SystemStream(backgroundScope, delegate).writeViaStream(stream.receiver)

    val guest = StreamSink(stream.sender)
    guest.write(Buffer().write("foo".encodeUtf8()))
    guest.write(Buffer().write("bar".encodeUtf8()))
    guest.close()

    assertThat(result.await()).isInstanceOf<Result.Ok<*, *>>()
    assertThat(delegate.readUtf8()).isEqualTo("foobar")
  }

  @Test
  fun `empty stream succeeds`() = runTest {
    val delegate = Buffer()
    val stream = Stream<UByte>()
    val result = SystemStream(backgroundScope, delegate).writeViaStream(stream.receiver)

    val guest = StreamSink(stream.sender)
    guest.close()

    assertThat(result.await()).isInstanceOf<Result.Ok<*, *>>()
    assertThat(delegate.readUtf8()).isEqualTo("")
  }

  @Test
  fun `IOExceptions are forwarded`() = runTest {
    val delegate = object : ForwardingSink(blackholeSink()) {
      override fun write(source: Buffer, byteCount: Long) {
        throw IOException("boom")
      }
    }
    val stream = Stream<UByte>()
    val result = SystemStream(backgroundScope, delegate).writeViaStream(stream.receiver)

    val guest = StreamSink(stream.sender)
    guest.write(Buffer().write("will it send".encodeUtf8()))

    assertThat(result.await()).isEqualTo(Result.Error<Unit, ErrorCode>(ErrorCode.Io))
  }
}
