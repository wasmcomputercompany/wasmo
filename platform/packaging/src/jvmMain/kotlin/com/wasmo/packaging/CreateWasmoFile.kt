package com.wasmo.packaging

import com.wasmo.support.issues.IssueCollector
import com.wasmo.support.issues.Severity
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath
import okio.buffer
import okio.sink

/**
 * Builds a `.wasmo` archive from a local directory.
 */
class CreateWasmoFile(
  private val fileSystem: FileSystem,
  private val inputDirectory: Path,
  private val outputFile: Path,
) {
  context(issueCollector: IssueCollector)
  fun execute() {
    var baseDir = inputDirectory
    var path = inputDirectory / "wasmo-manifest.toml"

    val source = try {
      fileSystem.source(path)
    } catch (_: IOException) {
      baseDir = inputDirectory.resolve("..")
      path = inputDirectory
      fileSystem.source(path)
    }

    val originalAppManifest = try {
      source.buffer().use {
        WasmoToml.decodeFromString<AppManifest>(it.readUtf8())
      }
    } catch (e: SerializationException) {
      issueCollector.path(path.toString()).add("Reading manifest failed", e)
      return
    }

    val checker = AppManifestChecker(allowExternalResources = true)
    checker.check(originalAppManifest)

    if (issueCollector.hasFatalIssues) return

    val updatedAppManifest = originalAppManifest.copy(
      app_wasm = null,
      external_resource = listOf(),
    )

    fileSystem.createDirectories(outputFile.resolve("..", normalize = true))
    fileSystem.write(outputFile) {
      ZipOutputStream(outputStream()).use { zipOutputStream ->
        zipOutputStream.putNextEntry(ZipEntry("wasmo-manifest.toml"))
        val wasmoManifestToml = zipOutputStream.sink().buffer()
        wasmoManifestToml.writeUtf8(WasmoToml.encodeToString<AppManifest>(updatedAppManifest))
        wasmoManifestToml.emit()

        writeAppWasm(
          zipOutputStream = zipOutputStream,
          baseDir = baseDir,
          appWasm = originalAppManifest.app_wasm,
        )

        writeExternalResource(
          zipOutputStream = zipOutputStream,
          baseDir = baseDir,
          externalResource = ExternalResource(from = ".", to = "/"),
          warnIfEmpty = false,
        )

        for (externalResource in originalAppManifest.external_resource) {
          writeExternalResource(
            zipOutputStream = zipOutputStream,
            baseDir = baseDir,
            externalResource = externalResource,
          )
        }
      }
    }
  }

  context(issueCollector: IssueCollector)
  private fun writeExternalResource(
    zipOutputStream: ZipOutputStream,
    baseDir: Path,
    externalResource: ExternalResource,
    warnIfEmpty: Boolean = true,
  ) {
    val includePatterns = externalResource.include.map { IncludePattern(it) }
    val fromDir = baseDir.resolve(externalResource.from, normalize = true)

    var fromDirFileCount = 0
    var packagedFileCount = 0

    // Eagerly resolve the otherwise-lazy listRecursively() so we can trigger exceptions.
    val paths = try {
      fileSystem.listRecursively(fromDir).toList()
    } catch (_: IOException) {
      // Report "No files found" below.
      listOf()
    }

    for (path in paths) {
      fromDirFileCount++
      val relativePath = path.relativeTo(fromDir)

      // Skip files that don't match includes.
      if (
        includePatterns.isNotEmpty() &&
        includePatterns.none { it.matches(relativePath.toString()) }
      ) continue

      val toPath = (externalResource.to.removePrefix("/").toPath() / relativePath).toString()

      // Skip special files, we'll write them without an external_resources clause.
      if (toPath == "wasmo-manifest.toml") continue
      if (toPath == "app.wasm") continue

      try {
        fileSystem.read(path) {
          zipOutputStream.putNextEntry(ZipEntry(toPath))
          readAll(zipOutputStream.sink())
        }
      } catch (e: IOException) {
        // Don't zip directory entries.
        if (fileSystem.metadataOrNull(path)?.isDirectory != true) {
          throw e
        }
      }

      packagedFileCount++
    }

    if (packagedFileCount == 0 && warnIfEmpty) {
      issueCollector
        .path(fromDir.toString())
        .severity(Severity.Warning)
        .add(
          when {
            fromDirFileCount > 0 -> "No files match pattern ${externalResource.include}"
            else -> "No files found"
          },
        )
    }
  }

  context(issueCollector: IssueCollector)
  private fun writeAppWasm(
    zipOutputStream: ZipOutputStream,
    baseDir: Path,
    appWasm: String?,
  ) {
    val fromPath = baseDir.resolve(appWasm ?: "app.wasm", normalize = true)
    val toPath = "app.wasm"
    try {
      fileSystem.read(fromPath) {
        zipOutputStream.putNextEntry(ZipEntry(toPath))
        readAll(zipOutputStream.sink())
      }
    } catch (e: IOException) {
      if (fileSystem.exists(fromPath)) throw e

      // If an app_wasm is present, the file must exist.
      if (appWasm != null) {
        issueCollector
          .path(fromPath.toString())
          .severity(Severity.Fatal)
          .add("App wasm file not found")
      }
    }
  }
}
