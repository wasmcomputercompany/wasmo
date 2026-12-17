package com.wasmo.wasi.cli

import dev.wasmo.brevity.Future
import dev.wasmo.brevity.Result
import dev.wasmo.brevity.Stream
import kotlinx.coroutines.launch
import kotlinx.coroutines.CoroutineScope
import wit.wasi.cli.v0_3_0.ErrorCode
import wit.wasi.cli.v0_3_0.Stdin

/**
 * This currently returns a closed empty input stream that is complete.
 */
class AutoClosingStdin(
  private val scope: CoroutineScope,
) : Stdin {
  override fun readViaStream(): Pair<Stream.Receiver<UByte>, Future.Receiver<Result<*, ErrorCode>>> {
    val [streamSender, streamReceiver] = Stream<UByte>()
    val [resultSender, resultReceiver] = Future<Result<*, ErrorCode>>()
    streamSender.close() // We can close the stream synchronously and immediately.
    scope.launch {
      resultSender.complete(Result.Ok(Unit))
    }
    return streamReceiver to resultReceiver
  }
}
