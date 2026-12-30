plugins {
  alias(libs.plugins.kotlin.multiplatform)
  id("wasmo-build")
}

wasmoBuild {
  libraryJvmWasm()
}

kotlin {
  sourceSets {
    val commonMain by getting {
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
