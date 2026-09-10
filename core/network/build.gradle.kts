plugins {
    alias(libs.plugins.hilight.android.library)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "dev.hossain.hilight.core.network"
}

dependencies {
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.retrofit)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.retrofit.kotlinx.serialization.converter)
    implementation(project(":core:model"))
}
