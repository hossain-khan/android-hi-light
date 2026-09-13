package dev.hossain.hilight.data

import android.content.Context
import dev.hossain.hilight.BuildConfig
import dev.hossain.hilight.core.data.AppVersionService
import dev.hossain.hilight.di.ApplicationContext
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn

/**
 * Implementation of [AppVersionService] that retrieves the application version name
 * and build type from the runtime [Context] and [BuildConfig].
 */
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class HiLightVersionService
    constructor(
        @ApplicationContext context: Context,
    ) : AppVersionService {
        private val versionName: String =
            try {
                context.packageManager.getPackageInfo(context.packageName, 0).versionName
                    ?: BuildConfig.VERSION_NAME
            } catch (_: Exception) {
                BuildConfig.VERSION_NAME
            }

        private val buildType: String = BuildConfig.BUILD_TYPE

        private val fullVersion: String = "$versionName ($buildType)"

        override fun getApplicationVersion(): String = fullVersion
    }
