package com.wasmo.packaging

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import com.wasmo.support.issues.Issue
import com.wasmo.support.issues.IssueCollector
import com.wasmo.support.issues.Severity
import kotlin.test.Test
import kotlinx.serialization.encodeToString
import okio.Path.Companion.toPath
import okio.fakefilesystem.FakeFileSystem
import okio.openZip

class CreateWasmoFileTest {
  private val fileSystem = FakeFileSystem()

  @Test
  fun `happy path`() {
    val manifest = AppManifest(
      target = "https://wasmo.com/sdk/1",
      version = 35,
      app_wasm = "../../code/recipes-app.wasm",
      external_resource = listOf(
        ExternalResource(
          from = "../../external-sources",
          to = "/www/assets",
          include = listOf("**/*.png"),
        ),
      ),
    )

    fileSystem.createDirectories("/code".toPath())
    fileSystem.write("/code/recipes-app.wasm".toPath()) {
      writeUtf8("execute me for some wasm fun")
    }

    fileSystem.createDirectories("/external-sources/graphics".toPath())
    fileSystem.write("/external-sources/graphics/logo.png".toPath()) {
      writeUtf8("I am a logo PNG")
    }
    fileSystem.write("/external-sources/graphics/logo.svg".toPath()) {
      writeUtf8("I am a logo SVG (that isn't included in the file)")
    }

    fileSystem.createDirectories("/sources/music.wasmo".toPath())
    fileSystem.write("/sources/music.wasmo/wasmo-manifest.toml".toPath()) {
      writeUtf8(WasmoToml.encodeToString<AppManifest>(manifest))
    }
    fileSystem.createDirectories("/sources/music.wasmo/www".toPath())
    fileSystem.write("/sources/music.wasmo/www/index.html".toPath()) {
      writeUtf8("I am an HTML page")
    }

    val issues = IssueCollector.collect {
      CreateWasmoFile(
        fileSystem = fileSystem,
        inputDirectory = "/sources/music.wasmo".toPath(),
        outputFile = "/outputs/music.wasmo".toPath(),
      ).execute()
    }
    assertThat(issues).isEmpty()

    val output = fileSystem.openZip("/outputs/music.wasmo".toPath())

    assertThat(output.listRecursively("/".toPath()).toList()).containsExactly(
      "/app.wasm".toPath(),
      "/wasmo-manifest.toml".toPath(),
      "/www".toPath(),
      "/www/assets".toPath(),
      "/www/assets/graphics".toPath(),
      "/www/assets/graphics/logo.png".toPath(),
      "/www/index.html".toPath(),
    )

    assertThat(output.read("/wasmo-manifest.toml".toPath()) { readUtf8() })
      .isEqualTo(
        """
        |target = "https://wasmo.com/sdk/1"
        |version = 35
        |external_resource = [  ]
        """.trimMargin(),
      )
    assertThat(output.read("/app.wasm".toPath()) { readUtf8() })
      .isEqualTo("execute me for some wasm fun")
    assertThat(output.read("/www/index.html".toPath()) { readUtf8() })
      .isEqualTo("I am an HTML page")
    assertThat(output.read("/www/assets/graphics/logo.png".toPath()) { readUtf8() })
      .isEqualTo("I am a logo PNG")
  }

  @Test
  fun `default app wasm is copied`() {
    val manifest = AppManifest(
      target = "https://wasmo.com/sdk/1",
      version = 35,
    )

    fileSystem.createDirectories("/sources/music.wasmo".toPath())
    fileSystem.write("/sources/music.wasmo/app.wasm".toPath()) {
      writeUtf8("execute me for some wasm fun")
    }
    fileSystem.write("/sources/music.wasmo/wasmo-manifest.toml".toPath()) {
      writeUtf8(WasmoToml.encodeToString<AppManifest>(manifest))
    }

    val issues = IssueCollector.collect {
      CreateWasmoFile(
        fileSystem = fileSystem,
        inputDirectory = "/sources/music.wasmo".toPath(),
        outputFile = "/outputs/music.wasmo".toPath(),
      ).execute()
    }
    assertThat(issues).isEmpty()

    val output = fileSystem.openZip("/outputs/music.wasmo".toPath())
    assertThat(output.read("/app.wasm".toPath()) { readUtf8() })
      .isEqualTo("execute me for some wasm fun")
  }

  @Test
  fun `default app wasm is absent`() {
    val manifest = AppManifest(
      target = "https://wasmo.com/sdk/1",
      version = 35,
    )

    fileSystem.createDirectories("/sources/music.wasmo".toPath())
    fileSystem.write("/sources/music.wasmo/wasmo-manifest.toml".toPath()) {
      writeUtf8(WasmoToml.encodeToString<AppManifest>(manifest))
    }

    val issues = IssueCollector.collect {
      CreateWasmoFile(
        fileSystem = fileSystem,
        inputDirectory = "/sources/music.wasmo".toPath(),
        outputFile = "/outputs/music.wasmo".toPath(),
      ).execute()
    }
    assertThat(issues).isEmpty()

    val output = fileSystem.openZip("/outputs/music.wasmo".toPath())
    assertThat(output.listRecursively("/".toPath()).toList()).containsExactly(
      "/wasmo-manifest.toml".toPath(),
    )
  }

  @Test
  fun `app wasm specified but absent`() {
    val manifest = AppManifest(
      target = "https://wasmo.com/sdk/1",
      version = 35,
      app_wasm = "../../code/recipes-app.wasm",
    )

    fileSystem.createDirectories("/sources/music.wasmo".toPath())
    fileSystem.write("/sources/music.wasmo/wasmo-manifest.toml".toPath()) {
      writeUtf8(WasmoToml.encodeToString<AppManifest>(manifest))
    }

    val issues = IssueCollector.collect {
      CreateWasmoFile(
        fileSystem = fileSystem,
        inputDirectory = "/sources/music.wasmo".toPath(),
        outputFile = "/outputs/music.wasmo".toPath(),
      ).execute()
    }
    assertThat(issues).containsExactly(
      Issue(
        message = "App wasm file not found",
        path = "/code/recipes-app.wasm",
        severity = Severity.Fatal,
      ),
    )
  }

  @Test
  fun `warning when external resources are empty`() {
    val manifest = AppManifest(
      target = "https://wasmo.com/sdk/1",
      version = 35,
      external_resource = listOf(
        ExternalResource(
          from = "../../external-sources",
          to = "/www/assets",
          include = listOf("**/*.png"),
        ),
      ),
    )

    fileSystem.createDirectories("/sources/music.wasmo".toPath())
    fileSystem.write("/sources/music.wasmo/wasmo-manifest.toml".toPath()) {
      writeUtf8(WasmoToml.encodeToString<AppManifest>(manifest))
    }

    val issues = IssueCollector.collect {
      CreateWasmoFile(
        fileSystem = fileSystem,
        inputDirectory = "/sources/music.wasmo".toPath(),
        outputFile = "/outputs/music.wasmo".toPath(),
      ).execute()
    }
    assertThat(issues).containsExactly(
      Issue(
        message = "No files found",
        path = "/external-sources",
        severity = Severity.Warning,
      ),
    )

    val output = fileSystem.openZip("/outputs/music.wasmo".toPath())
    assertThat(output.listRecursively("/".toPath()).toList()).containsExactly(
      "/wasmo-manifest.toml".toPath(),
    )
  }
}
