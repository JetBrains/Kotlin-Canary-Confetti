@file:OptIn(ExperimentalWasmDsl::class)

import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    kotlin("multiplatform")
    id("kotlinx-serialization")
    id("org.jetbrains.compose")
    alias(libs.plugins.compose.compiler)
}

group = "com.example"
version = "1.0-SNAPSHOT"

// CMP-10999 Workaround to save compatibility in e2e tests for 1.13 and 1.14 releases TODO Remove after 1.14.0 stable release
fun hasWebA11yActivationApi(version: String): Boolean {
    val (major, minor, patch) = version.substringBefore('+').substringBefore('-').split('.').map { it.toInt() }
    return major > 1 || (major == 1 && (minor > 13 || (minor == 13 && patch >= 10)))
}

// CMP-10999 Workaround to save compatibility in e2e tests for 1.13 and 1.14 releases TODO Remove after 1.14.0 stable release
val webA11yEager = hasWebA11yActivationApi(libs.plugins.jetbrainsCompose.get().version.requiredVersion)

kotlin {
    wasmJs {
        browser {
            commonWebpackConfig {
                outputFileName = "confetti.js"
            }
        }
        binaries.executable()

        tasks.named<ProcessResources>(compilations["main"].processResourcesTaskName) {
            from(project(projects.shared.path).file("src/commonMain/composeResources"))
        }
    }

    js {
        browser {
            commonWebpackConfig {
                outputFileName = "confetti.js"
            }
        }
        binaries.executable()

        tasks.named<ProcessResources>(compilations["main"].processResourcesTaskName) {
            from(project(projects.shared.path).file("src/commonMain/composeResources"))
        }
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(compose.ui)
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.material3)
                implementation(compose.components.resources)
                implementation(projects.shared)
            }
        }

        // CMP-10999 Workaround to save compatibility in e2e tests for 1.13 and 1.14 releases TODO Remove after 1.14.0 stable release
        configureEach {
            if (name == "webMain") {
                if (webA11yEager) kotlin.srcDir("src/a11yNew/kotlin") else kotlin.srcDir("src/a11yOld/kotlin")
            }
        }
    }
}
