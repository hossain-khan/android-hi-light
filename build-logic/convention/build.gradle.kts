plugins {
    `kotlin-dsl`
}

group = "dev.hossain.hilight.buildlogic"

dependencies {
    implementation(libs.android.gradlePlugin)
    implementation(libs.kotlin.gradlePlugin)
    implementation(libs.compose.compiler.gradlePlugin)
    implementation(libs.ksp.gradlePlugin)
    implementation(libs.kotlinter.gradlePlugin)
    implementation(libs.kover.gradlePlugin)
    implementation(libs.metro.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "hilight.android.application"
            implementationClass = "dev.hossain.hilight.buildlogic.AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = "hilight.android.library"
            implementationClass = "dev.hossain.hilight.buildlogic.AndroidLibraryConventionPlugin"
        }
        register("androidLibraryCompose") {
            id = "hilight.android.library.compose"
            implementationClass = "dev.hossain.hilight.buildlogic.AndroidLibraryComposeConventionPlugin"
        }
        register("androidFeature") {
            id = "hilight.android.feature"
            implementationClass = "dev.hossain.hilight.buildlogic.AndroidFeatureConventionPlugin"
        }
        register("jvmLibrary") {
            id = "hilight.jvm.library"
            implementationClass = "dev.hossain.hilight.buildlogic.JvmLibraryConventionPlugin"
        }
        register("androidRoom") {
            id = "hilight.android.room"
            implementationClass = "dev.hossain.hilight.buildlogic.AndroidRoomConventionPlugin"
        }
    }
}
