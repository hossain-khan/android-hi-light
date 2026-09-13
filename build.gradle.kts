// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    // Applies the Android application plugin.
    // Project: https://developer.android.com/build
    alias(libs.plugins.android.application) apply false

    // Kotlin support is built into AGP 9.1+ - kotlin-android plugin is no longer needed
    // See: https://developer.android.com/build/migrate-to-built-in-kotlin

    // Applies the Kotlin Compose plugin.
    // Project: https://developer.android.com/jetpack/compose
    alias(libs.plugins.kotlin.compose) apply false

    // Applies the Kotlin Parcelize plugin.
    // Project: https://developer.android.com/kotlin/parcelize
    alias(libs.plugins.kotlin.parcelize) apply false

    // Applies the Kotlin Symbol Processing (KSP) plugin.
    // Project: https://github.com/google/ksp
    alias(libs.plugins.ksp) apply false

    // Applies the Metro plugin for dependency injection.
    // Metro is a multiplatform Kotlin dependency injection framework with familiar semantics,
    // compile-time validation, and excellent performance. It combines the best features of
    // Dagger (lean generated code), kotlin-inject (simple API), and Anvil (aggregation).
    // Project: https://zacsweers.github.io/metro/latest/
    alias(libs.plugins.metro) apply false

    // Applies the Kotlinter plugin for Kotlin code formatting and linting.
    // Project: https://github.com/jeremymailen/kotlinter-gradle
    alias(libs.plugins.kotlinter) apply false

    // Applies the Kotlin Code Coverage (Kover) plugin.
    // Project: https://github.com/Kotlin/kotlinx-kover
    alias(libs.plugins.kotlinx.kover) apply false

    // Applies Roborazzi for screenshot testing
    alias(libs.plugins.roborazzi) apply false

    // Applies the Android Test plugin for Macrobenchmark
    alias(libs.plugins.android.test) apply false

    // Applies the Baseline Profile plugin
    alias(libs.plugins.androidx.baselineprofile) apply false
}

tasks.register("checkModuleBoundaries") {
    group = "verification"
    description = "Enforces that feature modules cannot depend directly on other feature modules."

    doLast {
        val violations = mutableListOf<String>()
        subprojects {
            val currentProject = this
            if (currentProject.path.startsWith(":feature:")) {
                currentProject.configurations.configureEach {
                    dependencies.withType<ProjectDependency>().configureEach {
                        val targetPath = path
                        if (targetPath.startsWith(":feature:") && targetPath != currentProject.path) {
                            violations.add(
                                "Module boundary violation: '${currentProject.path}' depends on '$targetPath'.\n" +
                                "Feature modules cannot depend directly on other feature modules.\n" +
                                "Per Decision D10, use ':core:screens' as the seam for cross-feature navigation."
                            )
                        }
                    }
                }
            }
        }
        if (violations.isNotEmpty()) {
            throw GradleException(violations.distinct().joinToString("\n\n"))
        }
    }
}

subprojects {
    tasks.matching { it.name == "check" }.configureEach {
        dependsOn(rootProject.tasks.named("checkModuleBoundaries"))
    }
}

val recordRoborazziDebugTask =
    tasks.register("recordRoborazziDebug") {
        group = "verification"
        description = "Records Roborazzi screenshots across all modules."
    }

val verifyRoborazziDebugTask =
    tasks.register("verifyRoborazziDebug") {
        group = "verification"
        description = "Verifies Roborazzi screenshots across all modules."
    }

subprojects {
    tasks.matching { it.name == "recordRoborazziDebug" }.configureEach {
        recordRoborazziDebugTask.configure { dependsOn(this@configureEach) }
    }
    tasks.matching { it.name == "verifyRoborazziDebug" }.configureEach {
        verifyRoborazziDebugTask.configure { dependsOn(this@configureEach) }
    }
}

