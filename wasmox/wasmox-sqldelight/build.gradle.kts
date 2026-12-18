plugins {
  alias(libs.plugins.kotlin.multiplatform)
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
        implementation(libs.kotlinx.coroutines.core)
        implementation(libs.okio)
        implementation(libs.sqldelight.runtime)
        implementation(projects.platform.api)
      }
    }
  }
}
