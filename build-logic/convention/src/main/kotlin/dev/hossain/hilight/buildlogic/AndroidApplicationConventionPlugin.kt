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

            val localProperties =
                rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use {
                    java.util.Properties().apply { load(it) }
                }

            fun resolveSigningProperty(key: String): String? =
                System.getenv(key)
                    ?: (findProperty(key) as? String)
                    ?: localProperties?.getProperty(key)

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
                        val keystorePath = resolveSigningProperty("KEYSTORE_FILE")
                        val keystorePassword = resolveSigningProperty("KEYSTORE_PASSWORD")
                        val keyAliasValue = resolveSigningProperty("KEY_ALIAS")
                        val keyPasswordValue = resolveSigningProperty("KEY_PASSWORD") ?: keystorePassword

                        if (!keystorePath.isNullOrBlank()) {
                            storeFile = rootProject.file(keystorePath)
                            storePassword = keystorePassword
                            keyAlias = keyAliasValue
                            keyPassword = keyPasswordValue
                        }
                    }
                }

                buildTypes {
                    getByName("debug") {
                        signingConfig = signingConfigs.getByName("debug")
                    }
                    getByName("release") {
                        isMinifyEnabled = true
                        isShrinkResources = true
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

            val checkReleaseConfig =
                tasks.register("checkReleaseConfiguration") {
                    group = "verification"
                    description =
                        "Validates that release configuration is hardened: R8 minification enabled, " +
                        "resource shrinking enabled, and no debug keystore or debug passwords referenced."

                    doLast {
                        val appExt = project.extensions.getByType<ApplicationExtension>()
                        val releaseBuildType = appExt.buildTypes.getByName("release")

                        if (!releaseBuildType.isMinifyEnabled) {
                            throw org.gradle.api.GradleException(
                                "Unsafe release configuration: 'isMinifyEnabled' must be true for release build type.",
                            )
                        }

                        if (!releaseBuildType.isShrinkResources) {
                            throw org.gradle.api.GradleException(
                                "Unsafe release configuration: 'isShrinkResources' must be true for release build type.",
                            )
                        }

                        val releaseSigning = appExt.signingConfigs.getByName("release")
                        val storePath = releaseSigning.storeFile?.path
                        if (storePath != null &&
                            (storePath.contains("debug.keystore") || releaseSigning.storeFile?.name == "debug.keystore")
                        ) {
                            throw org.gradle.api.GradleException(
                                "Unsafe release configuration: Release signing config must NOT reference 'debug.keystore' ($storePath).",
                            )
                        }
                        if (releaseSigning.storePassword == "android" || releaseSigning.keyPassword == "android") {
                            throw org.gradle.api.GradleException(
                                "Unsafe release configuration: Release signing config must NOT use default debug password ('android').",
                            )
                        }
                        if (releaseSigning.keyAlias == "androiddebugkey") {
                            throw org.gradle.api.GradleException(
                                "Unsafe release configuration: Release signing config must NOT use default debug key alias ('androiddebugkey').",
                            )
                        }
                    }
                }

            tasks.matching { it.name == "check" }.configureEach {
                dependsOn(checkReleaseConfig)
            }

            tasks.matching { it.name == "validateSigningRelease" }.configureEach {
                dependsOn(checkReleaseConfig)
                doFirst {
                    val appExt = project.extensions.getByType<ApplicationExtension>()
                    val releaseSigning = appExt.signingConfigs.getByName("release")
                    val store = releaseSigning.storeFile

                    if (store == null || releaseSigning.storePassword.isNullOrBlank() || releaseSigning.keyAlias.isNullOrBlank()) {
                        throw org.gradle.api.GradleException(
                            """
                            |========================================================================================
                            | RELEASE SIGNING ERROR: Release signing credentials are not configured!
                            |
                            | Release builds fail closed and will NEVER fall back to debug signing.
                            |
                            | To build a release APK or App Bundle, provide credentials via environment variables,
                            | Gradle properties (-P), or local.properties:
                            |   - KEYSTORE_FILE     (path to release keystore file, e.g. keystore/app-release.keystore)
                            |   - KEYSTORE_PASSWORD (keystore password)
                            |   - KEY_ALIAS         (key alias)
                            |   - KEY_PASSWORD      (optional, defaults to KEYSTORE_PASSWORD)
                            |
                            | See RELEASE.md and keystore/RELEASE-SETUP.md for setup instructions.
                            |========================================================================================
                            """.trimMargin(),
                        )
                    }

                    if (store.path.contains("debug.keystore") || store.name == "debug.keystore") {
                        throw org.gradle.api.GradleException(
                            "Unsafe release signing: Release builds must NOT reference 'debug.keystore' (${store.path}).",
                        )
                    }

                    if (releaseSigning.storePassword == "android" || releaseSigning.keyPassword == "android") {
                        throw org.gradle.api.GradleException(
                            "Unsafe release signing: Release builds must NOT use default debug password ('android').",
                        )
                    }

                    if (releaseSigning.keyAlias == "androiddebugkey") {
                        throw org.gradle.api.GradleException(
                            "Unsafe release signing: Release builds must NOT use default debug key alias ('androiddebugkey').",
                        )
                    }

                    if (!store.exists()) {
                        throw org.gradle.api.GradleException(
                            "Release keystore file does not exist at: ${store.absolutePath}",
                        )
                    }
                }
            }
        }
    }
}
