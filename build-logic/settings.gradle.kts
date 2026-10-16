dependencyResolutionManagement {
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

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
            gradlePluginPortal()
            exclusiveContent {
                forRepository { it.maven("https://storage.googleapis.com/apollo-snapshots/m2") }
                filter {
                    includeVersionByRegex("com.apollographql.execution", ".*", ".*SNAPSHOT.*")
                }
            }
        }
    }
}
