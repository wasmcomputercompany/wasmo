plugins {
  alias(libs.plugins.kotlin.multiplatform)
  alias(libs.plugins.kotlin.serialization)
  alias(libs.plugins.brevity)
  id("wasmo-build")
}

wasmoBuild {
  library(
    jvm = true,
    wasm = true,
    publish = true,
  )
}

brevity {
  ociPackages.addAll(
    "wasi:cli@0.3.0",
    "wasi:clocks@0.3.0",
    "wasi:filesystem@0.3.0",
    "wasi:http@0.3.0",
    "wasi:random@0.3.0",
    "wasi:sockets@0.3.0",
  )
  customTypeMappings.put("wasmo:uuid/types.uuid@0.1.0", "kotlin.uuid.Uuid")
  customTypeMappings.put("wasmo:object-store/types.key@0.1.0", "wasmo.objectstore.Key")
  customTypeMappings.put("wasi:clocks/system-clock.instant@0.3.0", "kotlin.time.Instant")
  exceptionTypes.add("wasmo:http/types.error-code@0.1.0")
  exceptionTypes.add("wasmo:jobs/types.job-error@0.1.0")
  exceptionTypes.add("wasmo:object-store/types.error-code@0.1.0")
  exceptionTypes.add("wasmo:sql/types.sql-error@0.1.0")
  exceptionTypes.add("wasmo:transfers/types.error-code@0.1.0")
  worlds.add("wasmo:platform/wasmo")

  publish {
    isWorkspace = true
    config = project.layout.projectDirectory.file("config.toml")
  }
}

kotlin {
  sourceSets {
    val commonMain by getting {
      dependencies {
        implementation(libs.brevity)
        implementation(libs.jetbrains.annotations)
        implementation(libs.kotlinx.serialization.core)
        implementation(libs.kotlinx.serialization.json)
        implementation(libs.okio)
      }
    }
    val jvmMain by getting {
      dependencies {
        implementation(libs.okhttp)
        implementation(libs.tomlkt)
      }
    }
  }
}
