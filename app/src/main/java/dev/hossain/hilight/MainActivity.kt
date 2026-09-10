package dev.hossain.hilight

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource
import com.slack.circuit.foundation.Circuit
import com.slack.circuit.foundation.CircuitCompositionLocals
import com.slack.circuit.foundation.NavigableCircuitContent
import com.slack.circuit.foundation.navstack.rememberSaveableNavStack
import com.slack.circuit.foundation.rememberCircuitNavigator
import com.slack.circuit.overlay.ContentWithOverlays
import com.slack.circuit.retained.CircuitRetainedSettings
import com.slack.circuit.retained.ExperimentalCircuitRetainedApi
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.sharedelements.SharedElementTransitionLayout
import com.slack.circuitx.gesturenavigation.GestureNavigationDecorationFactory
import dev.hossain.hilight.core.screens.ChatScreen
import dev.hossain.hilight.core.screens.SettingsScreen
import dev.hossain.hilight.core.screens.ShowcaseScreen
import dev.hossain.hilight.core.screens.SnippetListScreen
import dev.hossain.hilight.data.preferences.ThemeMode
import dev.hossain.hilight.data.preferences.UserPreferencesRepository
import dev.hossain.hilight.di.ActivityKey
import dev.hossain.hilight.ui.theme.HilightAppTheme
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.binding

/**
 * Main activity for the application, demonstrating Metro constructor injection for Activities.
 */
@ActivityKey(MainActivity::class)
@ContributesIntoMap(AppScope::class, binding = binding<Activity>())
class MainActivity
    constructor(
        private val circuit: Circuit,
        private val userPreferencesRepository: UserPreferencesRepository,
    ) : ComponentActivity() {
        @OptIn(ExperimentalSharedTransitionApi::class, ExperimentalCircuitRetainedApi::class)
        override fun onCreate(savedInstanceState: Bundle?) {
            CircuitRetainedSettings.useFirstParty = true
            enableEdgeToEdge()
            super.onCreate(savedInstanceState)

            setContent {
                val themeMode by userPreferencesRepository.themeMode.collectAsState(initial = ThemeMode.SYSTEM)
                val darkTheme =
                    when (themeMode) {
                        ThemeMode.LIGHT -> false
                        ThemeMode.DARK -> true
                        ThemeMode.SYSTEM -> isSystemInDarkTheme()
                    }

                HilightAppTheme(darkTheme = darkTheme) {
                    CircuitCompositionLocals(circuit) {
                        val navStack = rememberSaveableNavStack(root = SnippetListScreen)
                        val navigator = rememberCircuitNavigator(navStack)
                        var currentDestination: Screen by rememberSaveable { mutableStateOf(SnippetListScreen) }

                        SharedElementTransitionLayout {
                            ContentWithOverlays {
                                NavigationSuiteScaffold(
                                    navigationSuiteItems = {
                                        item(
                                            selected = currentDestination == SnippetListScreen,
                                            onClick = {
                                                if (currentDestination != SnippetListScreen) {
                                                    currentDestination = SnippetListScreen
                                                    navigator.resetRoot(SnippetListScreen)
                                                }
                                            },
                                            icon = {
                                                Icon(
                                                    painter = painterResource(R.drawable.baseline_info_24),
                                                    contentDescription = "Snippets",
                                                )
                                            },
                                            label = { Text("Snippets") },
                                        )
                                        item(
                                            selected = currentDestination == ChatScreen,
                                            onClick = {
                                                if (currentDestination != ChatScreen) {
                                                    currentDestination = ChatScreen
                                                    navigator.resetRoot(ChatScreen)
                                                }
                                            },
                                            icon = {
                                                Icon(
                                                    painter = painterResource(R.drawable.add_24dp),
                                                    contentDescription = "Chat",
                                                )
                                            },
                                            label = { Text("Chat") },
                                        )
                                        item(
                                            selected = currentDestination == ShowcaseScreen,
                                            onClick = {
                                                if (currentDestination != ShowcaseScreen) {
                                                    currentDestination = ShowcaseScreen
                                                    navigator.resetRoot(ShowcaseScreen)
                                                }
                                            },
                                            icon = {
                                                Icon(
                                                    painter = painterResource(R.drawable.search_24dp),
                                                    contentDescription = "Showcase",
                                                )
                                            },
                                            label = { Text("Showcase") },
                                        )
                                        item(
                                            selected = currentDestination == SettingsScreen,
                                            onClick = {
                                                if (currentDestination != SettingsScreen) {
                                                    currentDestination = SettingsScreen
                                                    navigator.resetRoot(SettingsScreen)
                                                }
                                            },
                                            icon = {
                                                Icon(
                                                    painter = painterResource(R.drawable.edit_24dp),
                                                    contentDescription = "Settings",
                                                )
                                            },
                                            label = { Text("Settings") },
                                        )
                                    },
                                ) {
                                    NavigableCircuitContent(
                                        navigator = navigator,
                                        navStack = navStack,
                                        decoratorFactory =
                                            remember {
                                                GestureNavigationDecorationFactory()
                                            },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
