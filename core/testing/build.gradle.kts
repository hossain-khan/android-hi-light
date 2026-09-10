plugins {
    alias(libs.plugins.hilight.android.library)
}

android {
    namespace = "dev.hossain.hilight.core.testing"
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:database"))
    implementation(project(":core:data"))
    implementation(project(":core:datastore"))
    implementation(libs.circuit.test)
    implementation(libs.kotlinx.coroutines.test)
    implementation(libs.truth)
    implementation(libs.turbine)
}
