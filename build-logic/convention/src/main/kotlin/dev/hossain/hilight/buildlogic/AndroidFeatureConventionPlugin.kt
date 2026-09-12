package dev.hossain.hilight.buildlogic

import dev.zacsweers.metro.gradle.MetroPluginExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

/**
 * Gradle convention plugin applied to all feature modules (`:feature:*`).
 *
 * ### Architectural Rules & Conventions:
 * 1. **Strict Feature Isolation**:
 *    - Feature modules encapsulate discrete user experiences (e.g., `:feature:snippet-list`, `:feature:chat`).
 *    - Feature-to-feature dependencies are strictly forbidden and enforced by `./gradlew checkModuleBoundaries`.
 *    - Cross-feature navigation is achieved exclusively via type-safe screen keys defined in `:core:screens` (Decision D10).
 * 2. **Standard Core Wiring**:
 *    - Automatically configures Compose, Parcelize, and common design contracts (`:core:designsystem`, `:core:model`, `:core:screens`).
 * 3. **KSP-Free Circuit Codegen**:
 *    - Enables [MetroPluginExtension.enableCircuitCodegen] in Metro's FIR compiler plugin.
 *    - Metro directly generates Circuit UI and Presenter factories during compilation, removing the build-time
 *      overhead of separate KSP annotation processing in feature modules.
 * 4. **Standard Test Harness**:
 *    - Automatically configures testing infrastructure including `:core:testing`, `circuit-test`, `truth`,
 *      and `turbine` for testing Circuit UDF presenter event pipelines.
 */
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("hilight.android.library.compose")
                apply("org.jetbrains.kotlin.plugin.parcelize")
                apply("dev.zacsweers.metro")
            }

            extensions.configure<MetroPluginExtension> {
                debug.set(true)
                @Suppress("DelicateApi", "DEPRECATION")
                enableCircuitCodegen.set(true)
            }

            val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
            dependencies {
                add("implementation", libs.findLibrary("circuit-foundation").get())
                add("implementation", libs.findLibrary("circuit-codegen-annotations").get())
                add("implementation", libs.findLibrary("circuit-overlay").get())
                add("implementation", libs.findLibrary("circuitx-android").get())

                add("implementation", project(":core:screens"))
                add("implementation", project(":core:designsystem"))
                add("implementation", project(":core:model"))

                add("testImplementation", project(":core:testing"))
                add("testImplementation", libs.findLibrary("circuit-test").get())
                add("testImplementation", libs.findLibrary("kotlinx-coroutines-test").get())
                add("testImplementation", libs.findLibrary("truth").get())
                add("testImplementation", libs.findLibrary("turbine").get())
            }
        }
    }
}
