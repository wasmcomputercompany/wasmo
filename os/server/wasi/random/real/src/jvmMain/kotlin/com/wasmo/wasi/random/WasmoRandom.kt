package com.wasmo.wasi.random

import com.wasmo.identifiers.OsScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import java.security.SecureRandom
import kotlin.random.Random
import kotlin.random.asKotlinRandom
import kotlin.random.nextULong
import okio.ByteString
import okio.ByteString.Companion.toByteString
import wit.wasi.random.v0_3_0.Insecure
import wit.wasi.random.v0_3_0.InsecureSeed
import wit.wasi.random.v0_3_0.Random as WasiV3Random

@Inject
@SingleIn(OsScope::class)
class WasmoRandom: WasiV3Random, Insecure, InsecureSeed {
  private val secureRandom = SecureRandom().asKotlinRandom()

  override fun getRandomBytes(maxLen: ULong): ByteString {
    return secureRandom.nextBytes(coerceMaxLen(maxLen)).toByteString()
  }

  override fun getRandomU64(): ULong {
    return secureRandom.nextULong()
  }

  override fun getInsecureRandomBytes(maxLen: ULong): ByteString {
    return Random.nextBytes(coerceMaxLen(maxLen)).toByteString()
  }

  override fun getInsecureRandomU64(): ULong {
    return Random.nextULong()
  }

  override fun getInsecureSeed(): Pair<ULong, ULong> {
    return Pair(Random.nextULong(), Random.nextULong())
  }

  private fun coerceMaxLen(maxLen: ULong): Int {
    return maxLen.coerceAtMost(MAX_RANDOM_BYTES).toInt()
  }

  companion object {
    /** The most bytes returned in one call. Asking for more returns a short result. */
    internal const val MAX_RANDOM_BYTES = 65_536uL
  }
}
