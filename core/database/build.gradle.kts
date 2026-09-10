plugins {
    alias(libs.plugins.hilight.android.room)
}

android {
    namespace = "dev.hossain.hilight.core.database"
}

dependencies {
    implementation(project(":core:model"))
}
