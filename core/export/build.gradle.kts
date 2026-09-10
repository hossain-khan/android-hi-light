plugins {
    alias(libs.plugins.hilight.android.library.compose)
}

android {
    namespace = "dev.hossain.hilight.core.export"
}

dependencies {
    implementation(project(":core:model"))
}
