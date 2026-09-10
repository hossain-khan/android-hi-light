package dev.hossain.hilight.buildlogic

import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.library")
                apply("org.jmailen.kotlinter")
            }

            extensions.configure<LibraryExtension> {
                if (namespace == null) {
                    val moduleName = project.path.removePrefix(":").replace(":", ".").replace("-", "")
                    namespace = "dev.hossain.hilight.$moduleName"
                }

                configureKotlinAndroid(this)

                defaultConfig.testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

                testOptions {
                    unitTests.isReturnDefaultValues = true
                }
            }

            configureKover()
        }
    }
}
