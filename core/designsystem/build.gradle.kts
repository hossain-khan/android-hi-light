plugins {
    alias(libs.plugins.hilight.android.library.compose)
}

android {
    namespace = "dev.hossain.hilight.core.designsystem"
}

dependencies {
    implementation(libs.androidx.material3.adaptive.navigation.suite)
}
