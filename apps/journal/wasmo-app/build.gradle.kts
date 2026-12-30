plugins {
  alias(libs.plugins.kotlin.multiplatform)
  alias(libs.plugins.burst)
  id("wasmo-build")
}

wasmoBuild {
  libraryJvmWasm()
  consumeJsResources("static/journal/assets")
}

val journalDotWasmo = wasmoBuild.createWasmoFileTask("journal")
  .apply {
    // Force the JS artifacts to build. This is pretty clumsy because we also package the .js in the
    // server artifact, which it doesn't need.
    configure {
      dependsOn("copyJsResources")
      dependsOn("compileDevelopmentExecutableKotlinWasmWasi")
    }
  }

kotlin {
  wasmWasi {
    binaries.executable()
  }

  sourceSets {
    val commonMain by getting {
      dependencies {
        implementation(libs.brevity)
        implementation(libs.kotlinx.html)
        implementation(libs.kotlinx.serialization.json)
        implementation(libs.okio)
        implementation(projects.apps.journal.api)
        implementation(projects.apps.journal.db)
        implementation(projects.platform.api)
        implementation(projects.support.okioHtml)
        implementation(projects.wasmox.wasmoxSqldelight)
      }
    }
    val jvmMain by getting {
      dependencies {
        implementation(libs.okhttp)
      }
      resources.srcDir(journalDotWasmo)
    }
    val commonTest by getting {
      dependencies {
        implementation(libs.kotlinx.coroutines.test)
      }
    }
    val jvmTest by getting {
      dependencies {
        implementation(libs.brevity.testing)
        implementation(libs.burst.coroutines)
        implementation(libs.commons.dbcp2)
        implementation(libs.kotlinx.coroutines.reactive)
        implementation(projects.platform.testing)
        implementation(projects.os.server.sql.api)
        implementation(projects.os.server.sql.real)
      }
    }
  }
}

dependencies {
  add("jsResources", projects.apps.journal.adminWebApp)
}
