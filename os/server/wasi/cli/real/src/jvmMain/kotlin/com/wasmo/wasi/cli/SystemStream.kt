package com.wasmo.wasi.cli

import dev.wasmo.brevity.Future
import dev.wasmo.brevity.Result
import dev.wasmo.brevity.Stream
import dev.wasmo.brevity.okio.readAll
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import okio.IOException
import okio.Sink
import wit.wasi.cli.v0_3_0.ErrorCode
import wit.wasi.cli.v0_3_0.Stderr
import wit.wasi.cli.v0_3_0.Stdout

class SystemStream(
  private val scope: CoroutineScope,
  private val delegate: Sink,
) : Stderr, Stdout {
  override fun writeViaStream(data_: Stream.Receiver<UByte>): Future.Receiver<Result<*, ErrorCode>> {
    val [sender, receiver] = Future<Result<*, ErrorCode>>()
    scope.launch {
      try {
        data_.readAll(delegate)
        sender.complete(Result.Ok(Unit))
      } catch (_: IOException) {
        sender.complete(Result.Error<Unit, ErrorCode>(ErrorCode.Io))
      }
    }
    return receiver
  }
}

