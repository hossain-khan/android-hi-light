plugins {
    alias(libs.plugins.hilight.android.library)
}

android {
    namespace = "dev.hossain.hilight.core.datastore"
}

dependencies {
    implementation(libs.androidx.datastore.preferences)
    implementation(project(":core:model"))
}
