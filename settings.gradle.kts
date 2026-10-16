@file:Suppress("UnstableApiUsage")

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    listOf(repositories, dependencyResolutionManagement.repositories).forEach {
        it.apply {
            google {
                content {
                    includeGroupByRegex(".*google.*")
                    includeGroupByRegex(".*android.*")
                }
            }
            // Mirrors first to avoid HTTP 429 from repo.maven.apache.org on CI; mavenCentral() stays as fallback.
            // Dev builds (e.g. Kotlin 2.x-dev-N) are not on Central, so never ask it (a 429 on HEAD would fail resolution).
            maven("https://cache-redirector.jetbrains.com/repo.maven.apache.org/maven2") {
                content { excludeVersionByRegex(".*", ".*", ".*[-+]dev.*") }
            }
            maven("https://maven-central.storage-download.googleapis.com/maven2/") {
                content { excludeVersionByRegex(".*", ".*", ".*[-+]dev.*") }
            }
            mavenCentral {
                content { excludeVersionByRegex(".*", ".*", ".*[-+]dev.*") }
            }
            maven("https://packages.jetbrains.team/maven/p/cmp/dev")
            maven("https://packages.jetbrains.team/maven/p/kt/dev")
            exclusiveContent {
                forRepository { it.maven("https://storage.googleapis.com/apollo-snapshots/m2") }
                filter {
                    includeVersionByRegex("com.apollographql.execution", ".*", ".*SNAPSHOT.*")
                }
            }
        }
    }

    resolutionStrategy {
        eachPlugin {
            when (requested.id.id) {
                // Appengine plugin doesn't publish the marker
                "com.google.cloud.tools.appengine" -> useModule("com.google.cloud.tools:appengine-gradle-plugin:${requested.version}")
            }
        }
    }
}

rootProject.name = "Confetti"
include(":androidApp")
//include(":androidBenchmark")
//include(":automotiveApp")
include(":common:car")
include(":shared")
include(":backend")
include(":backend:service-graphql")
include(":backend:datastore")
include(":backend:service-import")
include(":backend:terraform")
include(":landing-page")
include(":wearApp")
//include(":wearBenchmark")
include(":compose-desktop")
include(":compose-web")
include(":proto")

check(JavaVersion.current().isCompatibleWith(JavaVersion.VERSION_17)) {
    "This project needs to be run with Java 17 or higher (found: ${JavaVersion.current()})."
}

includeBuild("build-logic")
