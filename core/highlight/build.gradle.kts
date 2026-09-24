plugins {
    alias(libs.plugins.hilight.android.library.compose)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "dev.hossain.hilight.core.highlight"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        buildConfigField("String", "COMPOSE_HIGHLIGHT_VERSION", "\"${libs.versions.composeHighlight.get()}\"")
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
}

roborazzi {
    outputDir.set(file("src/test/screenshots"))
}

dependencies {
    api(libs.compose.highlight)
    api(libs.androidx.webkit)
    api(libs.multiplatform.markdown.renderer)
    api(libs.multiplatform.markdown.renderer.m3)
    implementation(project(":core:model"))
    implementation(project(":core:designsystem"))

    testImplementation(libs.junit)
    testImplementation(libs.truth)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)
    testImplementation(libs.androidx.ui.test.junit4)
}



