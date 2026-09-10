plugins {
    alias(libs.plugins.hilight.android.feature)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "dev.hossain.hilight.feature.snippetlist"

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
    implementation(project(":core:data"))
    implementation(project(":core:highlight"))

    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)
    testImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.test.manifest)
}
