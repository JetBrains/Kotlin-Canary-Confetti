plugins {
    id("base")
    alias(libs.plugins.composeai.preview) apply false
}

buildscript {
    dependencies {
        classpath("build-logic:build-logic")
    }
}

tasks.register("cleanupIOSKeychain") {
    doLast {
        if (System.getProperty("os.name").lowercase().contains("mac")) {
            println("Cleaning up iOS keychains to prevent TeamCity conflicts...")
            try {
                val keychainName = "custom.keychain-db"
                val process = ProcessBuilder("security", "list-keychains")
                    .redirectErrorStream(true)
                    .start()

                val output = process.inputStream.bufferedReader().readText()
                process.waitFor()

                if (output.contains(keychainName)) {
                    println("Found existing keychain '$keychainName', deleting it...")
                    val deleteProcess = ProcessBuilder("security", "delete-keychain", keychainName)
                        .redirectErrorStream(true)
                        .start()
                    deleteProcess.waitFor()
                    println("Keychain '$keychainName' deleted successfully")
                } else {
                    println("No conflicting keychain found")
                }
            } catch (e: Exception) {
                println("Warning: Could not clean up keychains: ${e.message}")
                // Don't fail the build if keychain cleanup fails
            }
        } else {
            println("Skipping keychain cleanup on non-macOS system")
        }
    }
}

tasks.register("setupCredentials") {
    dependsOn("cleanupIOSKeychain")
    val gcpServiceAccountKeyFile = file("backend/datastore/src/jvmMain/resources/gcp_service_account_key.json")
    val firebaseServiceAccountKeyFile = file("backend/service-graphql/src/main/resources/firebase_service_account_key.json")
    val apolloKeyFile = file("backend/service-graphql/src/main/resources/apollo.key")
    doLast {
        fun File.writeEnv(name: String) {
            parentFile.mkdirs()
            writeText(System.getenv(name))
        }
        if (System.getenv("CI")?.isNotEmpty() == true) {
            println("setting up google services...")
            gcpServiceAccountKeyFile.writeEnv("GOOGLE_SERVICES_JSON")
            firebaseServiceAccountKeyFile.writeEnv("FIREBASE_SERVICES_JSON")
            apolloKeyFile.writeEnv("APOLLO_KEY")
        }
    }
}

tasks.register("quickChecks") {
    dependsOn(
        ":backend:service-graphql:build",
        ":backend:service-import:build",
        ":androidApp:assembleDebug",
        ":wearApp:assembleDebug",
        ":wearApp:assembleDebugAndroidTest",
    )
}
