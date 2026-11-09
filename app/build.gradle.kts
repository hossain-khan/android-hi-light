import java.util.Properties

plugins {
    alias(libs.plugins.hilight.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.metro)
    alias(libs.plugins.androidx.baselineprofile)
}

android {
    namespace = "dev.hossain.hilight"

    defaultConfig {
        applicationId = "dev.hossain.codesnippet"
        versionCode = 31
        versionName = "0.26.2"

        // Read key or other properties from local.properties
        val localProperties =
            project.rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use {
                Properties().apply { load(it) }
            }
        val apiKey = localProperties?.getProperty("SERVICE_API_KEY") ?: "MISSING-KEY"
        buildConfigField("String", "SERVICE_API_KEY", "\"$apiKey\"")
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(project(":core:screens"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:highlight"))
    implementation(project(":core:data"))
    implementation(project(":core:database"))
    implementation(project(":core:datastore"))
    implementation(project(":core:model"))
    implementation(project(":core:network"))
    implementation(project(":feature:snippet-list"))
    implementation(project(":feature:snippet-detail"))
    implementation(project(":feature:snippet-editor"))
    implementation(project(":feature:settings"))
    implementation(project(":feature:showcase"))
    implementation(project(":feature:chat"))
    implementation(project(":feature:gist"))
    baselineProfile(project(":benchmark"))
    implementation(libs.androidx.profileinstaller)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material3.adaptive)
    implementation(libs.androidx.material3.adaptive.layout)
    implementation(libs.androidx.material3.adaptive.navigation)
    implementation(libs.androidx.material3.adaptive.navigation.suite)
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.text.google.fonts)
    implementation(libs.androidx.ui.tooling.preview)

    implementation(libs.circuit.codegen.annotations)
    implementation(libs.circuit.foundation)
    implementation(libs.circuit.overlay)
    implementation(libs.circuit.serialization)
    implementation(libs.circuitx.android)
    implementation(libs.circuitx.effects)
    implementation(libs.circuitx.gestureNav)
    implementation(libs.circuitx.overlays)

    implementation(libs.javax.inject)

    implementation(libs.room.runtime)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.work)

    // Networking
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.retrofit)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.retrofit.kotlinx.serialization.converter)

    // Testing
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.ui.test.junit4)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    debugImplementation(libs.androidx.ui.test.manifest)
    debugImplementation(libs.androidx.ui.tooling)
    testImplementation(project(":core:testing"))
    testImplementation(libs.robolectric)
    testImplementation(libs.junit)
    // Circuit test utilities: presenterTestOf(), Presenter.test(), FakeNavigator, TestEventSink
    // See https://slackhq.github.io/circuit/testing/
    testImplementation(libs.circuit.test)
    // Required for runTest in presenter unit tests
    testImplementation(libs.kotlinx.coroutines.test)
}

metro {
    // Enable Metro debug mode for better logging and debugging support
    // When enabled, Metro will emit detailed debug information about the dependency graph
    // See https://zacsweers.github.io/metro/latest/
    debug.set(true)

    // Enable Metro's built-in Circuit codegen support (introduced in Metro 0.13.0).
    // This replaces the circuit-codegen KSP processor and the circuit.codegen.mode=metro KSP arg.
    // See https://zacsweers.github.io/metro/latest/circuit/
    @Suppress("DelicateApi")
    enableCircuitCodegen.set(true)

    // https://zacsweers.github.io/metro/latest/graph-analysis/
    // Leave this disabled by default. Generating reports can be verbose and expensive.
    // ./gradlew :app:analyzeMetroGraph :app:generateMetroGraphHtml
    reportsDestination.set(layout.buildDirectory.dir("reports/metro"))

    // Validate that no upstream module contributions are hidden from compile classpath (new in Metro 1.5.0)
    @OptIn(dev.zacsweers.metro.gradle.ExperimentalMetroGradleApi::class)
    hiddenDependencies {
        checkOnCompile.set(true)
    }
}

composeCompiler {
    val stabilityConfigFile = rootProject.layout.projectDirectory.file("compose-stability.conf")
    if (stabilityConfigFile.asFile.exists()) {
        stabilityConfigurationFiles.add(stabilityConfigFile)
    }
    if (providers.gradleProperty("composeReports").orNull == "true") {
        reportsDestination.set(layout.buildDirectory.dir("compose_compiler"))
        metricsDestination.set(layout.buildDirectory.dir("compose_compiler"))
    }
}