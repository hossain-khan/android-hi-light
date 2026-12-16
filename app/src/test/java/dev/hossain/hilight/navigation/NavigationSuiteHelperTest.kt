package dev.hossain.hilight.navigation

import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import dev.hossain.hilight.core.screens.AiTutorSettingsScreen
import dev.hossain.hilight.core.screens.ChatScreen
import dev.hossain.hilight.core.screens.GistDetailScreen
import dev.hossain.hilight.core.screens.GistEditorScreen
import dev.hossain.hilight.core.screens.GistListScreen
import dev.hossain.hilight.core.screens.GitHubAuthScreen
import dev.hossain.hilight.core.screens.OssLicensesScreen
import dev.hossain.hilight.core.screens.SettingsScreen
import dev.hossain.hilight.core.screens.ShowcaseScreen
import dev.hossain.hilight.core.screens.SnippetDetailScreen
import dev.hossain.hilight.core.screens.SnippetEditorScreen
import dev.hossain.hilight.core.screens.SnippetListScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationSuiteHelperTest {
    @Test
    fun shouldShowNavigationSuite_returnsTrue_forTopLevelDestinationsAtRoot() {
        // SnippetListScreen at root with no IME
        assertTrue(shouldShowNavigationSuite(SnippetListScreen, stackSize = 1, isImeVisible = false))

        // ChatScreen at root with no IME
        assertTrue(shouldShowNavigationSuite(ChatScreen(), stackSize = 1, isImeVisible = false))

        // GistListScreen at root with no IME
        assertTrue(shouldShowNavigationSuite(GistListScreen, stackSize = 1, isImeVisible = false))
    }

    @Test
    fun shouldShowNavigationSuite_returnsFalse_whenImeIsVisible() {
        // Even top-level screens hide navigation suite when software keyboard is open
        assertFalse(shouldShowNavigationSuite(SnippetListScreen, stackSize = 1, isImeVisible = true))
        assertFalse(shouldShowNavigationSuite(ChatScreen(), stackSize = 1, isImeVisible = true))
        assertFalse(shouldShowNavigationSuite(GistListScreen, stackSize = 1, isImeVisible = true))
    }

    @Test
    fun shouldShowNavigationSuite_returnsFalse_forSecondaryAndDetailScreens() {
        val secondaryScreens =
            listOf(
                SnippetDetailScreen(1L),
                SnippetEditorScreen(),
                ShowcaseScreen,
                SettingsScreen,
                AiTutorSettingsScreen,
                OssLicensesScreen,
                GistDetailScreen("test-gist-id"),
                GistEditorScreen(),
                GitHubAuthScreen,
                ChatScreen(initialCode = "fun main() {}", initialLanguage = "kotlin", initialTitle = "Sample"),
            )

        for (screen in secondaryScreens) {
            // When pushed onto stack (stackSize > 1)
            assertFalse(
                "Expected navigation suite hidden for $screen when pushed (stackSize = 2)",
                shouldShowNavigationSuite(screen, stackSize = 2, isImeVisible = false),
            )

            // When deep-linked directly at root (stackSize = 1)
            assertFalse(
                "Expected navigation suite hidden for $screen even at root (stackSize = 1)",
                shouldShowNavigationSuite(screen, stackSize = 1, isImeVisible = false),
            )
        }
    }

    @Test
    fun shouldShowNavigationSuite_returnsFalse_forTopLevelScreensWhenPushedDeepInStack() {
        // In the rare event a top-level screen is pushed on top of another screen (stackSize > 1)
        assertFalse(shouldShowNavigationSuite(ChatScreen(), stackSize = 2, isImeVisible = false))
        assertFalse(shouldShowNavigationSuite(SnippetListScreen, stackSize = 3, isImeVisible = false))
    }

    @Test
    fun shouldShowNavigationSuite_returnsFalse_whenScreenIsNull() {
        assertFalse(shouldShowNavigationSuite(null, stackSize = 1, isImeVisible = false))
    }

    @Test
    fun calculateNavigationSuiteType_returnsAdaptiveType_whenShouldShow() {
        val adaptiveType = NavigationSuiteType.NavigationBar

        val result =
            calculateNavigationSuiteType(
                topScreen = SnippetListScreen,
                stackSize = 1,
                isImeVisible = false,
                adaptiveLayoutType = adaptiveType,
            )

        assertEquals(adaptiveType, result)
    }

    @Test
    fun calculateNavigationSuiteType_returnsNone_whenShouldNotShow() {
        val adaptiveType = NavigationSuiteType.NavigationBar

        // Secondary screen pushed on stack
        val result =
            calculateNavigationSuiteType(
                topScreen = ShowcaseScreen,
                stackSize = 2,
                isImeVisible = false,
                adaptiveLayoutType = adaptiveType,
            )

        assertEquals(NavigationSuiteType.None, result)
    }

    @Test
    fun calculateNavigationSuiteType_returnsNone_whenImeVisible() {
        val adaptiveType = NavigationSuiteType.NavigationBar

        val result =
            calculateNavigationSuiteType(
                topScreen = ChatScreen(),
                stackSize = 1,
                isImeVisible = true,
                adaptiveLayoutType = adaptiveType,
            )

        assertEquals(NavigationSuiteType.None, result)
    }
}
