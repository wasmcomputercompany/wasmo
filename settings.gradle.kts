rootProject.name = "wasmo"

includeBuild("wasmo-build")
includeBuild("support/dom-tester/gradle-plugin")

pluginManagement {
  repositories {
    google {
      mavenContent {
        includeGroupAndSubgroups("androidx")
        includeGroupAndSubgroups("com.android")
        includeGroupAndSubgroups("com.google")
      }
    }
    mavenCentral()
    gradlePluginPortal()
    // Allow sqldelight snapshot releases.
    maven("https://central.sonatype.com/repository/maven-snapshots/") {
      mavenContent {
        includeGroup("app.cash.sqldelight")
        snapshotsOnly()
      }
    }
  }
}

dependencyResolutionManagement {
  repositories {
    google {
      mavenContent {
        includeGroupAndSubgroups("androidx")
        includeGroupAndSubgroups("com.android")
        includeGroupAndSubgroups("com.google")
      }
    }
    mavenCentral()
    // Allow sqldelight snapshot releases.
    maven("https://central.sonatype.com/repository/maven-snapshots/") {
      mavenContent {
        includeGroup("app.cash.sqldelight")
        snapshotsOnly()
      }
    }
  }
}

include(":apps:journal:admin-web-app")
include(":apps:journal:api")
include(":apps:journal:db")
include(":apps:journal:wasmo-app")
include(":apps:samples")
include(":identifiers")
include(":os:api")
include(":os:distributions:homelab")
include(":os:distributions:hosted")
include(":os:distributions:sandbox")
include(":os:catalog")
include(":os:cli")
include(":os:client:app")
include(":os:client:app-homelab")
include(":os:client:app-hosted")
include(":os:client:app-sandbox")
include(":os:client:compose")
include(":os:client:framework")
include(":os:client:identifiers")
include(":os:client:passkeys:api")
include(":os:client:passkeys:real")
include(":os:client:smartphoneframe")
include(":os:client:style")
include(":os:framework")
include(":os:json")
include(":os:logging")
include(":os:routes")
include(":os:server:accounts:api")
include(":os:server:accounts:real")
include(":os:server:calls:api")
include(":os:server:calls:real")
include(":os:server:calls:wiring")
include(":os:server:computers:api")
include(":os:server:computers:real")
include(":os:server:db")
include(":os:server:emails:attachments")
include(":os:server:emails:messages")
include(":os:server:emails:real")
include(":os:server:events:api")
include(":os:server:events:logging")
include(":os:server:identifiers")
include(":os:server:installedapps:api")
include(":os:server:installedapps:real")
include(":os:server:jobs:absurd")
include(":os:server:jobs:api")
include(":os:server:ktor:api")
include(":os:server:ktor:real")
include(":os:server:objectstore:api")
include(":os:server:objectstore:fs")
include(":os:server:objectstore:s3")
include(":os:server:okhttpclient")
include(":os:server:passkeys:api")
include(":os:server:passkeys:real")
include(":os:server:passwords:api")
include(":os:server:passwords:real")
include(":os:server:payments:api")
include(":os:server:payments:stripe")
include(":os:server:permits:api")
include(":os:server:permits:real")
include(":os:server:postgresqloperator:api")
include(":os:server:postgresqloperator:exec")
include(":os:server:postgresqloperator:external")
include(":os:server:sendemail:api")
include(":os:server:sendemail:postmark")
include(":os:server:sql:api")
include(":os:server:sql:real")
include(":os:server:sql:testing")
include(":os:server:testing")
include(":os:server:transfers:real")
include(":os:server:usernames:real")
include(":os:server:vault")
include(":os:server:wallpapers")
include(":os:server:wasi:cli:api")
include(":os:server:wasi:cli:real")
include(":os:server:wasi:clocks:real")
include(":os:server:wasi:p1:real")
include(":os:server:wasi:random:real")
include(":os:server:wasm:api")
include(":os:server:wasm:jvm")
include(":os:server:wasm:real")
include(":os:server:website:api")
include(":os:server:website:real")
include(":os:server:wiring")
include(":platform:api")
include(":platform:packaging")
include(":platform:testing")
include(":support:absurd")
include(":support:close-tracker")
include(":support:dom-tester")
include(":support:issues")
include(":support:okio-html")
include(":support:router")
include(":support:tokens")
include(":wasmox:wasmox-sql")
include(":wasmox:wasmox-sqldelight")

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
