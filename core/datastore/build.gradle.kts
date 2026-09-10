plugins {
    alias(libs.plugins.hilight.android.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.metro)
}

android {
    namespace = "dev.hossain.hilight.core.datastore"
}

dependencies {
    implementation(libs.androidx.datastore.preferences)
    implementation(project(":core:model"))

    testImplementation(libs.junit)
    testImplementation(libs.truth)
    testImplementation(libs.turbine)
    testImplementation(libs.kotlinx.coroutines.test)
}
