package com.wasmo.wasi.random

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNotEqualTo
import kotlin.test.Test
import okio.ByteString


class WasmoRandomTest {

  @Test
  fun `return exactly as many bytes as requested`() {
    val random = WasmoRandom()
    assertThat(random.getRandomBytes(42uL).size).isEqualTo(42)
    assertThat(random.getInsecureRandomBytes(42uL).size).isEqualTo(42)
  }

  @Test
  fun `zero returns empty`() {
    val random = WasmoRandom()
    assertThat(random.getRandomBytes(0uL)).isEqualTo(ByteString.EMPTY)
    assertThat(random.getInsecureRandomBytes(0uL)).isEqualTo(ByteString.EMPTY)
  }

  @Test
  fun `large max bytes returns the cap`() {
    val random = WasmoRandom()
    val cap = WasmoRandom.MAX_RANDOM_BYTES
    assertThat(random.getRandomBytes(cap).size).isEqualTo(cap.toInt())
    assertThat(random.getInsecureRandomBytes(cap).size).isEqualTo(cap.toInt())
    assertThat(random.getRandomBytes(ULong.MAX_VALUE).size).isEqualTo(cap.toInt())
    assertThat(random.getInsecureRandomBytes(ULong.MAX_VALUE).size).isEqualTo(cap.toInt())
  }

  @Test
  fun `two byte pulls differ`() {
    val random = WasmoRandom()
    assertThat(random.getRandomBytes(24uL)).isNotEqualTo(random.getRandomBytes(24uL))
    assertThat(random.getInsecureRandomBytes(24uL)).isNotEqualTo(random.getInsecureRandomBytes(24uL))
  }

  @Test
  fun `u64 and seed draws differ`() {
    val random = WasmoRandom()
    assertThat(random.getRandomU64()).isNotEqualTo(random.getRandomU64())
    assertThat(random.getInsecureRandomU64()).isNotEqualTo(random.getInsecureRandomU64())
    assertThat(random.getInsecureSeed()).isNotEqualTo(random.getInsecureSeed())
  }
}
