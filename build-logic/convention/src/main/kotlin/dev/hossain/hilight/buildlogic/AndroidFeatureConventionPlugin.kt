package dev.hossain.hilight.buildlogic

import dev.zacsweers.metro.gradle.MetroPluginExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("hilight.android.library.compose")
                apply("org.jetbrains.kotlin.plugin.parcelize")
                apply("com.google.devtools.ksp")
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
