package com.wasmo.wasm

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.wasmo.identifiers.AppSlug
import dev.wasmo.brevity.testing.TestHostThread
import kotlin.test.Test
import kotlinx.coroutines.test.runTest
import wasmo.app.FakePlatform
import wasmo.sql.FakeSqlDatabaseFactory
import wit.wasmo.http.v0_1_0.HttpRequest
import wit.wasmo.http.v0_1_0.Url

class WasmAppLoaderTest {
  @Test
  fun `happy path`() = runTest {
    val appLoader = WasmAppLoader(
      TestHostThread(),
    )
    val sqlDatabaseFactory = FakeSqlDatabaseFactory(
      databaseName = "wal_journal_test", // WasmAppLoaderJournalTest
      testScope = this,
    )
    val platform = FakePlatform(
      sqlDatabaseFactory,
    )
    val app = appLoader.load(platform, AppSlug("journal"))!!
    val httpRequest = HttpRequest(
      method = "GET",
      url = Url("https://hello/admin"),
      headers = listOf(),
      body = null,
    )
    val httpResponse = app.httpService.execute(httpRequest)
    assertThat(httpResponse.code).isEqualTo(200U)
  }
}
