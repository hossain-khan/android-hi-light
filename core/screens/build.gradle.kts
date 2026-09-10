plugins {
    alias(libs.plugins.hilight.android.library)
    alias(libs.plugins.kotlin.parcelize)
}

android {
    namespace = "dev.hossain.hilight.core.screens"
}

dependencies {
    api(libs.circuit.foundation)
}
