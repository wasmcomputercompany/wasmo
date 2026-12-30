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
        implementation(libs.kotlinx.coroutines.core)
        implementation(libs.okhttp)
        implementation(libs.okio)
        implementation(projects.identifiers)
        implementation(projects.os.server.identifiers)
        implementation(projects.os.server.wasm.api)
        implementation(projects.platform.api)
        implementation(projects.platform.packaging)
      }
    }
    val jvmTest by getting {
      dependencies {
        implementation(libs.brevity.testing)
        implementation(libs.kotlinx.coroutines.test)
        implementation(projects.os.server.testing)
        implementation(projects.platform.testing)
        runtimeOnly(projects.apps.journal.wasmoApp)
      }
    }
  }
}
