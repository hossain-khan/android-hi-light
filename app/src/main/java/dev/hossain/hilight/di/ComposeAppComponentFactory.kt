package dev.hossain.hilight.di

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.annotation.Keep
import androidx.annotation.RequiresApi
import androidx.annotation.VisibleForTesting
import androidx.core.app.AppComponentFactory
import dev.hossain.hilight.HilightApp
import kotlin.reflect.KClass

/**
 * Custom implementation of [AppComponentFactory] used to inject Android components
 * (specifically Activities) via Metro using constructor injection. This factory
 * allows the Android system to delegate activity instantiation to Metro's dependency
 * graph, enabling constructor injection instead of field injection.
 *
 * This is a powerful Metro pattern that enables:
 * - Constructor injection for Activities (instead of field injection)
 * - Type-safe dependency injection
 * - Better testing support (easier to mock dependencies in constructors)
 *
 * This class is referenced in the `AndroidManifest.xml` within the `<application>` tag.
 *
 * Usage in AndroidManifest.xml:
 * ```xml
 * <application
 *     android:appComponentFactory=".di.ComposeAppComponentFactory"
 *     ... />
 * ```
 *
 * How it works:
 * 1. When Android needs to create an Activity, it calls [instantiateActivityCompat]
 * 2. This method looks up the Activity class in the Metro-provided `activityProviders` map
 * 3. If found, Metro creates the Activity with all its constructor dependencies injected
 * 4. If not found, falls back to Android's default Activity creation
 *
 * See official Metro example at:
 * https://github.com/ZacSweers/metro/blob/main/samples/compose-navigation-app/src/main/kotlin/dev/zacsweers/metro/sample/androidviewmodel/components/MetroAppComponentFactory.kt
 *
 * See https://zacsweers.github.io/metro/latest/injection-types/#constructor-injection for more on constructor injection.
 * See https://zacsweers.github.io/metro/latest/bindings/#multibindings for more on multibindings.
 */
@RequiresApi(Build.VERSION_CODES.P)
@Keep
class ComposeAppComponentFactory : AppComponentFactory() {
    /**
     * Retrieves an instance of the specified class (typically an Activity) from the provided
     * Metro providers map. If a provider exists for the class, it uses that provider to
     * obtain the instance; otherwise, it returns null.
     *
     * @param T The type of the class being retrieved.
     * @param classLoader The ClassLoader used to load the class.
     * @param className The fully qualified name of the class to be instantiated.
     * @param providers A map containing Metro providers for the available classes.
     * @return The instance of the class if found in the providers map, or null if not.
     */
    private inline fun <reified T : Any> getInstance(
        classLoader: ClassLoader,
        className: String,
        providers: Map<KClass<out T>, () -> T>,
    ): T? {
        // Load the class using the provided ClassLoader and attempt to retrieve the instance.
        val clazz = Class.forName(className, false, classLoader).asSubclass(T::class.java)
        val modelProvider = providers[clazz.kotlin] ?: return null
        return modelProvider()
    }

    /**
     * Called by the Android system to instantiate an activity. This method checks if the
     * activity can be provided by the Metro dependency graph. If the Metro graph can provide
     * the activity, it returns the injected instance; otherwise, it falls back to the
     * default system behavior.
     *
     * @param classLoader The ClassLoader used to load the activity class.
     * @param className The fully qualified name of the activity to be instantiated.
     * @param intent The intent that was used to start the activity.
     * @return The activity instance, either from Metro or from the system.
     */
    override fun instantiateActivityCompat(
        classLoader: ClassLoader,
        className: String,
        intent: Intent?,
    ): Activity {
        val activity = getInstance(classLoader, className, activityProviders)
        if (activity != null) return activity

        if (activityProviders.isEmpty()) {
            Log.d(
                TAG,
                "activityProviders is empty; falling back to default instantiation for $className.",
            )
        } else {
            Log.d(
                TAG,
                "Activity $className not found in Metro activityProviders; falling back to default instantiation.",
            )
        }
        return super.instantiateActivityCompat(classLoader, className, intent)
    }

    /**
     * Called by the Android system to instantiate the Application class. When the instantiated
     * application is [HilightApp], this method initializes the Metro dependency graph and
     * retrieves the map of activity providers for activity injection.
     *
     * In scenarios such as restricted backup mode (full backup or restore), Android instantiates
     * the base [Application] class instead, leaving [activityProviders] defaulted to an empty map.
     *
     * @param classLoader The ClassLoader used to load the Application class.
     * @param className The fully qualified name of the Application class.
     * @return The Application instance.
     */
    override fun instantiateApplicationCompat(
        classLoader: ClassLoader,
        className: String,
    ): Application {
        val app = super.instantiateApplicationCompat(classLoader, className)
        // Android creates a plain Application when it starts the app for restricted backup mode
        // (full backup or restore). Safely extract activity providers only when the instantiated app is HilightApp.
        if (app is HilightApp) {
            activityProviders = app.appGraph().activityProviders
        } else {
            activityProviders = emptyMap()
            Log.w(
                TAG,
                "Instantiated ${app.javaClass.name} instead of HilightApp; activity providers are unavailable.",
            )
        }
        return app
    }

    /**
     * Companion object to store activity providers. This object holds the Metro-provided
     * map of activity classes to their corresponding providers. It's used to inject activities
     * upon instantiation.
     *
     * Defaults to an empty map when the application is not [HilightApp] (e.g. during restricted
     * backup mode) and is populated via the Metro dependency graph during normal [HilightApp] startup.
     */
    companion object {
        private const val TAG = "ComposeAppComponentFactory"

        internal var activityProviders: Map<KClass<out Activity>, () -> Activity> = emptyMap()
            private set

        /**
         * Test-only helper to override [activityProviders] in unit tests.
         */
        @VisibleForTesting
        internal fun setActivityProvidersForTesting(providers: Map<KClass<out Activity>, () -> Activity>) {
            activityProviders = providers
        }
    }
}
