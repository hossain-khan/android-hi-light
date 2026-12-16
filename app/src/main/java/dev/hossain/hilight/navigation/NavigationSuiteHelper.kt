package dev.hossain.hilight.navigation

import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import com.slack.circuit.runtime.screen.Screen
import dev.hossain.hilight.core.screens.ChatScreen
import dev.hossain.hilight.core.screens.GistListScreen
import dev.hossain.hilight.core.screens.SnippetListScreen

/**
 * Top-level destinations that host the primary navigation suite (bottom navigation bar / rail).
 */
val TOP_LEVEL_SCREENS: Set<Screen> =
    setOf(
        SnippetListScreen,
        ChatScreen(),
        GistListScreen,
    )

/**
 * Determines whether the navigation suite (e.g. bottom navigation bar or navigation rail)
 * should be displayed based on the active screen, stack depth, and IME visibility.
 *
 * Per Material 3 Navigation Guidelines:
 * "The navigation bar should only be present at top-level destinations. When navigating
 * down an app's hierarchy (to secondary, detail, or modal views), the navigation bar should be hidden."
 *
 * @param topScreen The screen currently at the top of the Circuit navigation stack.
 * @param stackSize The current size of the navigation stack.
 * @param isImeVisible Whether the software keyboard (IME) is currently open.
 * @return `true` if the navigation suite should be visible; `false` if it should be hidden.
 */
fun shouldShowNavigationSuite(
    topScreen: Screen?,
    stackSize: Int,
    isImeVisible: Boolean,
): Boolean {
    if (isImeVisible) return false
    if (stackSize > 1) return false
    if (topScreen is ChatScreen && topScreen.initialCode != null) return false
    return topScreen in TOP_LEVEL_SCREENS
}

/**
 * Resolves the active [NavigationSuiteType] taking into account top-level destination constraints.
 *
 * @param topScreen The screen currently at the top of the Circuit navigation stack.
 * @param stackSize The current size of the navigation stack.
 * @param isImeVisible Whether the software keyboard (IME) is currently open.
 * @param adaptiveLayoutType The adaptive layout type determined from window size info.
 * @return [adaptiveLayoutType] if the navigation suite should be shown, or [NavigationSuiteType.None] if hidden.
 */
fun calculateNavigationSuiteType(
    topScreen: Screen?,
    stackSize: Int,
    isImeVisible: Boolean,
    adaptiveLayoutType: NavigationSuiteType,
): NavigationSuiteType =
    if (shouldShowNavigationSuite(topScreen, stackSize, isImeVisible)) {
        adaptiveLayoutType
    } else {
        NavigationSuiteType.None
    }
