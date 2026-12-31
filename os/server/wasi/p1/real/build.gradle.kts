plugins {
  alias(libs.plugins.kotlin.multiplatform)
  alias(libs.plugins.metro)
  id("wasmo-build")
}

wasmoBuild {
  libraryJvm()
}

kotlin {
  sourceSets {
    val jvmMain by getting {
      dependencies {
        implementation(libs.brevity)
        implementation(libs.brevity.wasi.p1)
        implementation(libs.okio)
        implementation(projects.os.server.identifiers)
        implementation(projects.os.server.wasi.cli.api)
        implementation(projects.platform.api)
      }
    }
    val jvmTest by getting {
      dependencies {
        implementation(projects.os.server.testing)
        implementation(projects.os.server.wasi.clocks.real)
        implementation(projects.os.server.wasi.random.real)
        implementation(projects.platform.testing)
      }
    }
  }
}
