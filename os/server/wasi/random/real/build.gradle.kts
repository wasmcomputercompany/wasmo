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
        implementation(libs.okio)
        implementation(projects.os.server.identifiers)
        implementation(projects.platform.api)
      }
    }
    val jvmTest by getting {
      dependencies {
      }
    }
  }
}
