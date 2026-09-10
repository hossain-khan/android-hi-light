package dev.hossain.hilight.buildlogic

import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

internal fun Project.configureKover() {
    pluginManager.apply("org.jetbrains.kotlinx.kover")

    afterEvaluate {
        extensions.configure<KoverProjectExtension> {
            reports {
                filters {
                    excludes {
                        androidGeneratedClasses()
                        classes(
                            "*$$$*",
                            "*_Factory*",
                            "*Factory$*",
                            "*JsonAdapter*",
                            "*Serializer*",
                            "*Circuit*",
                            "*.ui.theme.*",
                            "*ScreenKt*",
                            "*ViewKt*",
                            "*ContentKt*",
                            "*ComponentsKt*",
                            "*BottomSheetKt*",
                            "*PreviewKt*",
                            "*ComposableSingletons*",
                            "*Activity*",
                            "*Application*",
                        )
                        annotatedBy(
                            "androidx.compose.runtime.Composable",
                            "androidx.compose.ui.tooling.preview.Preview",
                            "*Composable",
                            "*Parcelize",
                            "*Preview",
                            "javax.annotation.processing.Generated",
                        )
                    }
                }

                variant("release") {
                    verify {
                        rule {
                            minBound(50)
                        }
                    }
                }
            }
        }
    }
}
