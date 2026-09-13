package dev.hossain.hilight.benchmark

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Generates Baseline Profiles for the HiLight application.
 *
 * Captures critical startup and user interaction execution paths so ART ahead-of-time (AOT)
 * compiles them into native machine code upon app install on user devices.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class BaselineProfileGenerator {
    @get:Rule
    val baselineProfileRule = BaselineProfileRule()

    @Test
    fun generateBaselineProfile() {
        baselineProfileRule.collect(
            packageName = TARGET_PACKAGE,
            includeInStartupProfile = true,
        ) {
            // 1. Cold startup: Launch MainActivity to SnippetListScreen
            pressHome()
            startActivityAndWait()

            // 2. Wait for Compose UI root to settle
            device.wait(Until.hasObject(By.pkg(TARGET_PACKAGE).depth(0)), 5_000)

            // 3. Scroll snippet feed if scrollable
            val scrollable = device.findObject(By.scrollable(true))
            scrollable?.fling(Direction.DOWN)
            device.waitForIdle()
            scrollable?.fling(Direction.UP)
            device.waitForIdle()

            // 4. Navigate through bottom navigation tabs
            val chatTab = device.findObject(By.text("Chat"))
            chatTab?.click()
            device.waitForIdle()

            val settingsTab = device.findObject(By.text("Settings"))
            settingsTab?.click()
            device.waitForIdle()

            val snippetsTab = device.findObject(By.text("Snippets"))
            snippetsTab?.click()
            device.waitForIdle()
        }
    }

    companion object {
        private const val TARGET_PACKAGE = "dev.hossain.hilight"
    }
}
