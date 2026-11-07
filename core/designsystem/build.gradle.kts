plugins {
    alias(libs.plugins.hilight.android.library.compose)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "dev.hossain.hilight.core.designsystem"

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
    implementation(project(":core:model"))
    implementation(libs.androidx.material3.adaptive.navigation.suite)

    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)
    testImplementation(libs.androidx.ui.test.junit4)
    testImplementation(libs.junit)
}

