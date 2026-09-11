plugins {
    alias(libs.plugins.hilight.android.room)
    alias(libs.plugins.metro)
}

android {
    namespace = "dev.hossain.hilight.core.database"
}

dependencies {
    implementation(project(":core:model"))

    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.truth)
    androidTestImplementation(libs.turbine)
    androidTestImplementation(libs.kotlinx.coroutines.test)
}
