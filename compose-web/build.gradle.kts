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
    }

    js {
        browser {
            commonWebpackConfig {
                outputFileName = "confetti.js"
            }
        }
        binaries.executable()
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

dependencies {
    // haze (blur effect, used by :shared) pulls cache4k 0.13.0 -> stately-*-wasm 2.0.6, whose
    // legacy "-wasm" artifacts depend on kotlin-stdlib-wasm:1.9.10. That collides with the
    // project's kotlin-stdlib-wasm-js and fails wasmJs linking with a duplicate klib error.
    // Newer cache4k/stately publish a proper wasmJs variant with no such legacy artifact.
    constraints {
        add("wasmJsRuntimeClasspath", libs.cache4k)
        add("wasmJsRuntimeClasspath", libs.stately.common)
        add("wasmJsRuntimeClasspath", libs.stately.isolate)
        add("wasmJsRuntimeClasspath", libs.stately.iso.collections)
    }
}
