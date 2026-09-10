package dev.hossain.hilight.buildlogic

import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.application")
                apply("org.jmailen.kotlinter")
            }

            val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

            extensions.configure<ApplicationExtension> {
                configureKotlinAndroid(this)

                defaultConfig.targetSdk = libs.findVersion("targetSdk").get().toString().toInt()
                defaultConfig.testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

                signingConfigs {
                    getByName("debug") {
                        storeFile = file("../keystore/debug.keystore")
                        storePassword = "android"
                        keyAlias = "androiddebugkey"
                        keyPassword = "android"
                    }
                    create("release") {
                        val keystoreFile = System.getenv("KEYSTORE_FILE")?.let { rootProject.file(it) }
                            ?: file("../keystore/debug.keystore")
                        val keystorePassword = System.getenv("KEYSTORE_PASSWORD") ?: "android"
                        val keyAliasValue = System.getenv("KEY_ALIAS") ?: "androiddebugkey"

                        storeFile = keystoreFile
                        storePassword = keystorePassword
                        keyAlias = keyAliasValue
                        keyPassword = keystorePassword
                    }
                }

                buildTypes {
                    getByName("debug") {
                        signingConfig = signingConfigs.getByName("debug")
                    }
                    getByName("release") {
                        isMinifyEnabled = false
                        proguardFiles(
                            getDefaultProguardFile("proguard-android-optimize.txt"),
                            "proguard-rules.pro",
                        )
                        signingConfig = signingConfigs.getByName("release")
                    }
                }

                buildFeatures {
                    buildConfig = true
                }

                lint {
                    disable += "Instantiatable"
                }

                testOptions {
                    unitTests.isReturnDefaultValues = true
                }
            }

            configureKover()
        }
    }
}
