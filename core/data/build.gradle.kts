import java.util.Properties

plugins {
    alias(libs.plugins.hilight.android.library)
    alias(libs.plugins.metro)
}

android {
    namespace = "dev.hossain.hilight.core.data"

    buildFeatures {
        buildConfig = true
    }

    val localProperties =
        Properties().apply {
            val file = rootProject.file("local.properties")
            if (file.exists()) {
                file.inputStream().use { load(it) }
            }
        }
    val defaultToken =
        (project.findProperty("PLAYGROUND_AUTH_TOKEN") as? String)
            ?: localProperties.getProperty("PLAYGROUND_AUTH_TOKEN")
            ?: System.getenv("PLAYGROUND_AUTH_TOKEN")
            ?: ""

    defaultConfig {
        buildConfigField("String", "DEFAULT_PLAYGROUND_AUTH_TOKEN", "\"$defaultToken\"")
    }
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.retrofit)
    implementation(project(":core:model"))
    implementation(project(":core:database"))
    implementation(project(":core:datastore"))
    implementation(project(":core:network"))

    testImplementation(project(":core:testing"))
    testImplementation(libs.junit)
    testImplementation(libs.truth)
    testImplementation(libs.turbine)
    testImplementation(libs.kotlinx.coroutines.test)
}
