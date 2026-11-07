package dev.hossain.hilight

import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowInsetsControllerCompat
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MainActivitySystemBarStyleTest {
    @Test
    fun enableEdgeToEdge_withDarkTheme_setsLightStatusAndNavigationBars() {
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        val style = resolveSystemBarStyle(darkTheme = true)
        activity.enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)

        val insetsController = WindowInsetsControllerCompat(activity.window, activity.window.decorView)
        // In dark theme, system bar icons must be light (isAppearanceLightStatusBars = false)
        assertFalse(insetsController.isAppearanceLightStatusBars)
        assertFalse(insetsController.isAppearanceLightNavigationBars)
    }

    @Test
    fun enableEdgeToEdge_withLightTheme_setsDarkStatusAndNavigationBars() {
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        val style = resolveSystemBarStyle(darkTheme = false)
        activity.enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)

        val insetsController = WindowInsetsControllerCompat(activity.window, activity.window.decorView)
        // In light theme, system bar icons must be dark (isAppearanceLightStatusBars = true)
        assertTrue(insetsController.isAppearanceLightStatusBars)
        assertTrue(insetsController.isAppearanceLightNavigationBars)
    }
}
