// Explicit root project name for the included build. Without it Gradle warns that the
// generated type-safe project accessors depend on the checkout folder name, which changes
// the build-logic buildscript classpath across machines/CI and breaks build-cache reuse.
rootProject.name = "build-logic"

dependencyResolutionManagement {
    val kotlinVersion: String? = providers.gradleProperty("kotlin_version").orNull

    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))

            kotlinVersion?.let {
                version("kotlin", it)
            }
        }
    }
}

pluginManagement {
    val kotlinRepoUrl: String? = providers.gradleProperty("kotlin_repo_url").orNull

    listOf(repositories, dependencyResolutionManagement.repositories).forEach {
        it.apply {
            google {
                content {
                    includeGroupByRegex(".*google.*")
                    includeGroupByRegex(".*android.*")
                }
            }
            mavenCentral()
            gradlePluginPortal()
            exclusiveContent {
                forRepository { it.maven("https://storage.googleapis.com/apollo-snapshots/m2") }
                filter {
                    includeVersionByRegex("com.apollographql.execution", ".*", ".*SNAPSHOT.*")
                }
            }

            kotlinRepoUrl?.also { maven(it) }
        }
    }
}
