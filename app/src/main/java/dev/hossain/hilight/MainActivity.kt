package dev.hossain.hilight

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.lifecycleScope
import com.slack.circuit.foundation.Circuit
import com.slack.circuit.foundation.CircuitCompositionLocals
import com.slack.circuit.foundation.NavigableCircuitContent
import com.slack.circuit.foundation.navstack.rememberSaveableNavStack
import com.slack.circuit.foundation.rememberCircuitNavigator
import com.slack.circuit.overlay.ContentWithOverlays
import com.slack.circuit.retained.CircuitRetainedSettings
import com.slack.circuit.retained.ExperimentalCircuitRetainedApi
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.sharedelements.SharedElementTransitionLayout
import com.slack.circuitx.gesturenavigation.GestureNavigationDecorationFactory
import dev.hossain.hilight.core.data.SettingsRepository
import dev.hossain.hilight.core.data.SnippetRepository
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.highlight.provider.HiLightHighlightProvider
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.ThemeMode
import dev.hossain.hilight.core.screens.ChatScreen
import dev.hossain.hilight.core.screens.GistListScreen
import dev.hossain.hilight.core.screens.SnippetDetailScreen
import dev.hossain.hilight.core.screens.SnippetListScreen
import dev.hossain.hilight.di.ActivityKey
import dev.hossain.hilight.intent.IntentHandler
import dev.hossain.hilight.navigation.calculateNavigationSuiteType
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.binding
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/**
 * Root activity and primary host for the HiLight application.
 *
 * ### Architectural Responsibilities:
 * 1. **Metro Dependency Injection**: Instantiated via [ComposeAppComponentFactory] with Metro constructor injection
 *    ([ActivityKey], [ContributesIntoMap]).
 * 2. **Edge-to-Edge & Theming**: Applies [enableEdgeToEdge] and observes [SettingsRepository.settings] to dynamically
 *    switch between Light, Dark, and System theme modes wrapped in [HiLightTheme] and [HiLightHighlightProvider].
 * 3. **Circuit Navigation & Adaptive Scaffold**:
 *    - Uses Material 3 Expressive [NavigationSuiteScaffold] to adapt between navigation bar (compact/phone)
 *      and navigation rail (expanded/tablet).
 *    - Top-level tabs ([SnippetListScreen], [ChatScreen], [GistListScreen]) are managed by
 *      resetting the navigation stack root via `navigator.resetRoot(screen)` to prevent unbounded backstack growth.
 *    - Screen transitions and predictive/gesture back navigation are decorated via [SharedElementTransitionLayout]
 *      and [GestureNavigationDecorationFactory].
 *    - In-app overlays (dialogs, sheets) are hosted globally via [ContentWithOverlays].
 * 4. **System Intent Handling**: Intercepts Android [Intent.ACTION_SEND] and [Intent.ACTION_VIEW] sharing intents
 *    (both in [onCreate] and [onNewIntent]) via [IntentHandler], saving incoming code snippets to the repository
 *    and smoothly navigating directly to [SnippetDetailScreen]. Also accepts debug configuration intent extras for chat.
 */
@ActivityKey(MainActivity::class)
@ContributesIntoMap(AppScope::class, binding = binding<Activity>())
class MainActivity
    constructor(
        private val circuit: Circuit,
        private val settingsRepository: SettingsRepository,
        private val snippetRepository: SnippetRepository,
    ) : ComponentActivity() {
        private val pendingSnippetIdFlow = MutableStateFlow<Long?>(null)

        @OptIn(
            ExperimentalSharedTransitionApi::class,
            ExperimentalCircuitRetainedApi::class,
            ExperimentalLayoutApi::class,
        )
        override fun onCreate(savedInstanceState: Bundle?) {
            CircuitRetainedSettings.useFirstParty = true
            enableEdgeToEdge()
            super.onCreate(savedInstanceState)
            processIntent(intent)

            setContent {
                val pendingSnippetId by pendingSnippetIdFlow.collectAsState()
                val settings by settingsRepository.settings.collectAsState(initial = AppearanceSettings.Default)
                val darkTheme =
                    when (settings.themeMode) {
                        ThemeMode.LIGHT -> false
                        ThemeMode.DARK -> true
                        ThemeMode.SYSTEM -> isSystemInDarkTheme()
                    }

                DisposableEffect(darkTheme) {
                    val style = resolveSystemBarStyle(darkTheme)
                    enableEdgeToEdge(
                        statusBarStyle = style,
                        navigationBarStyle = style,
                    )
                    onDispose {}
                }

                HiLightTheme(darkTheme = darkTheme) {
                    HiLightHighlightProvider(
                        appearanceSettings = settings,
                        darkTheme = darkTheme,
                        onResetStoredThemeId = { isDark, fallbackId ->
                            lifecycleScope.launch {
                                if (isDark) {
                                    settingsRepository.setDarkThemeId(fallbackId)
                                } else {
                                    settingsRepository.setLightThemeId(fallbackId)
                                }
                            }
                        },
                    ) {
                        CircuitCompositionLocals(circuit) {
                            val navStack = rememberSaveableNavStack(root = SnippetListScreen)
                            val navigator = rememberCircuitNavigator(navStack)
                            val currentDestination by remember {
                                computedStateOf { navStack.rootRecord?.screen ?: SnippetListScreen }
                            }
                            val currentTopScreen by remember {
                                computedStateOf { navStack.topRecord?.screen }
                            }

                            BackHandler(enabled = currentDestination != SnippetListScreen && navStack.size == 1) {
                                navigator.resetRoot(
                                    SnippetListScreen,
                                    Navigator.StateOptions.SaveAndRestore,
                                )
                            }

                            LaunchedEffect(pendingSnippetId) {
                                pendingSnippetId?.let { id ->
                                    navigator.resetRoot(SnippetListScreen)
                                    navigator.goTo(SnippetDetailScreen(id))
                                    pendingSnippetIdFlow.value = null
                                }
                            }

                            SharedElementTransitionLayout {
                                ContentWithOverlays {
                                    val isImeVisible = WindowInsets.isImeVisible
                                    val adaptiveLayoutType =
                                        NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(
                                            currentWindowAdaptiveInfoV2(),
                                        )
                                    val layoutType =
                                        calculateNavigationSuiteType(
                                            topScreen = currentTopScreen,
                                            stackSize = navStack.size,
                                            isImeVisible = isImeVisible,
                                            adaptiveLayoutType = adaptiveLayoutType,
                                        )

                                    NavigationSuiteScaffold(
                                        layoutType = layoutType,
                                        navigationSuiteItems = {
                                            item(
                                                selected = currentDestination == SnippetListScreen,
                                                onClick = {
                                                    if (currentDestination != SnippetListScreen) {
                                                        navigator.resetRoot(
                                                            SnippetListScreen,
                                                            Navigator.StateOptions.SaveAndRestore,
                                                        )
                                                    } else if (navStack.size > 1) {
                                                        navigator.resetRoot(SnippetListScreen)
                                                    }
                                                },
                                                icon = {
                                                    Icon(
                                                        painter = painterResource(R.drawable.code_24dp),
                                                        contentDescription = "Snippets",
                                                    )
                                                },
                                                label = { Text("Snippets") },
                                            )
                                            item(
                                                selected = currentDestination is ChatScreen,
                                                onClick = {
                                                    if (currentDestination !is ChatScreen) {
                                                        navigator.resetRoot(
                                                            ChatScreen(),
                                                            Navigator.StateOptions.SaveAndRestore,
                                                        )
                                                    } else if (navStack.size > 1) {
                                                        navigator.resetRoot(ChatScreen())
                                                    }
                                                },
                                                icon = {
                                                    Icon(
                                                        painter = painterResource(R.drawable.chatbot_24dp),
                                                        contentDescription = "Chat",
                                                    )
                                                },
                                                label = { Text("Chat") },
                                            )
                                            item(
                                                selected = currentDestination == GistListScreen,
                                                onClick = {
                                                    if (currentDestination != GistListScreen) {
                                                        navigator.resetRoot(
                                                            GistListScreen,
                                                            Navigator.StateOptions.SaveAndRestore,
                                                        )
                                                    } else if (navStack.size > 1) {
                                                        navigator.resetRoot(GistListScreen)
                                                    }
                                                },
                                                icon = {
                                                    Icon(
                                                        painter =
                                                            painterResource(R.drawable.github_outline_bold_24),
                                                        contentDescription = "Gists",
                                                    )
                                                },
                                                label = { Text("Gists") },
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

        override fun onNewIntent(intent: Intent) {
            super.onNewIntent(intent)
            setIntent(intent)
            processIntent(intent)
        }

        private fun processIntent(intent: Intent?) {
            if (intent == null) return
            intent.getStringExtra("set_api_key")?.let { key ->
                lifecycleScope.launch {
                    settingsRepository.setChatApiKey(key)
                }
            }
            intent.getStringExtra("set_provider")?.let { providerStr ->
                runCatching { ChatProvider.valueOf(providerStr) }.getOrNull()?.let { provider ->
                    lifecycleScope.launch {
                        settingsRepository.setChatProvider(provider)
                    }
                }
            }
            intent.getStringExtra("set_model")?.let { model ->
                lifecycleScope.launch {
                    settingsRepository.setChatCustomModel(model)
                }
            }
            intent.getStringExtra("set_endpoint")?.let { endpoint ->
                lifecycleScope.launch {
                    settingsRepository.setChatCustomEndpoint(endpoint)
                }
            }
            lifecycleScope.launch {
                when (val result = IntentHandler.handleIntent(intent, contentResolver, snippetRepository)) {
                    is IntentHandler.IntentResult.Success -> {
                        pendingSnippetIdFlow.value = result.snippetId
                    }

                    is IntentHandler.IntentResult.Failure -> {
                        Toast.makeText(this@MainActivity, result.message, Toast.LENGTH_LONG).show()
                    }

                    is IntentHandler.IntentResult.Ignored -> {
                        // No-op
                    }
                }
            }
        }
    }

/**
 * Resolves the [SystemBarStyle] for the status and navigation bars matching the active theme mode.
 *
 * Configures transparent system bars with appropriate icon tinting so system icons (time, battery,
 * wifi, and gesture handle) remain clearly visible regardless of whether the user overrides the theme
 * to light or dark mode.
 */
internal fun resolveSystemBarStyle(darkTheme: Boolean): SystemBarStyle =
    if (darkTheme) {
        SystemBarStyle.dark(Color.TRANSPARENT)
    } else {
        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
    }
