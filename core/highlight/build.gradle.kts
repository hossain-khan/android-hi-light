plugins {
    alias(libs.plugins.hilight.android.library.compose)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "dev.hossain.hilight.core.highlight"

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



