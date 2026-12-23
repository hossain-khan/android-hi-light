package dev.hossain.hilight.feature.showcase

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.TextFieldValue
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.runtime.Navigator
import dev.hossain.hilight.core.data.SettingsRepository
import dev.hossain.hilight.core.data.SnippetRepository
import dev.hossain.hilight.core.highlight.theme.HiLightThemeRegistry
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.SnippetDraft
import dev.hossain.hilight.core.model.SnippetSource
import dev.hossain.hilight.core.screens.ShowcaseScreen
import dev.hossain.hilight.core.screens.SnippetEditorScreen
import dev.hossain.hilight.feature.showcase.model.ComposableApiRecipes
import dev.hossain.hilight.feature.showcase.model.ComposableRecipeId
import dev.hossain.hilight.feature.showcase.model.ShowcaseSample
import dev.hossain.hilight.feature.showcase.model.ShowcaseSamples
import dev.zacsweers.metro.AppScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@CircuitInject(ShowcaseScreen::class, AppScope::class)
@Composable
fun ShowcasePresenter(
    navigator: Navigator,
    snippetRepository: SnippetRepository,
    settingsRepository: SettingsRepository,
): ShowcaseState {
    val coroutineScope = rememberCoroutineScope()
    val appearanceSettings by settingsRepository.settings.collectAsState(initial = AppearanceSettings.Default)

    var selectedSection by remember { mutableStateOf(ShowcaseSection.THEMES) }
    var selectedThemeId by remember { mutableStateOf(HiLightThemeRegistry.DEFAULT_DARK_ID) }
    var selectedSample by remember { mutableStateOf<ShowcaseSample>(ShowcaseSamples.pythonSample) }

    val fullStreamingCode = remember { ShowcaseSamples.streamingSample }
    var streamingProgressIndex by remember { mutableIntStateOf(0) }
    var isStreamingActive by remember { mutableStateOf(false) }
    var streamingSpeed by remember { mutableFloatStateOf(1.0f) }
    var isLineRangeCropped by remember { mutableStateOf(true) }

    var parseDurationMs by remember { mutableStateOf<Long?>(null) }
    var userMessage by remember { mutableStateOf<String?>(null) }

    var isApiRecipesSheetVisible by remember { mutableStateOf(false) }
    var selectedRecipeId by remember { mutableStateOf(ComposableRecipeId.SYNTAX_HIGHLIGHTED_CODE) }
    var recipeEditorCode by remember {
        mutableStateOf(
            TextFieldValue(
                ComposableApiRecipes.getRecipe(ComposableRecipeId.SYNTAX_HIGHLIGHTED_TEXT_EDITOR).sampleCode,
            ),
        )
    }

    // Streaming simulation loop
    LaunchedEffect(isStreamingActive, streamingSpeed, streamingProgressIndex) {
        if (!isStreamingActive) return@LaunchedEffect
        if (streamingProgressIndex >= fullStreamingCode.length) {
            isStreamingActive = false
            return@LaunchedEffect
        }
        val delayInterval = (40L / streamingSpeed).toLong().coerceAtLeast(10L)
        delay(delayInterval)
        val chunkSize = (3..8).random().coerceAtMost(fullStreamingCode.length - streamingProgressIndex)
        streamingProgressIndex = (streamingProgressIndex + chunkSize).coerceAtMost(fullStreamingCode.length)
    }

    val activeHighlightTheme =
        remember(selectedThemeId) {
            HiLightThemeRegistry.resolveOrDefault(id = selectedThemeId, isDark = true)
        }

    val currentStreamingCode =
        remember(streamingProgressIndex) {
            if (streamingProgressIndex == 0) "" else fullStreamingCode.take(streamingProgressIndex)
        }

    return ShowcaseState(
        selectedSection = selectedSection,
        availableThemes = HiLightThemeRegistry.themes,
        selectedThemeId = selectedThemeId,
        activeHighlightTheme = activeHighlightTheme,
        availableSamples = ShowcaseSamples.allSamples,
        selectedSample = selectedSample,
        appearanceSettings = appearanceSettings,
        streamingCode = currentStreamingCode,
        isStreamingActive = isStreamingActive,
        streamingSpeedMultiplier = streamingSpeed,
        isLineRangeCropped = isLineRangeCropped,
        parseDurationMs = parseDurationMs,
        isEngineWarmed = true,
        isApiRecipesSheetVisible = isApiRecipesSheetVisible,
        selectedRecipeId = selectedRecipeId,
        recipeEditorCode = recipeEditorCode,
        userMessage = userMessage,
        eventSink = { event ->
            when (event) {
                is ShowcaseEvent.SelectSection -> {
                    selectedSection = event.section
                }

                is ShowcaseEvent.SelectTheme -> {
                    selectedThemeId = event.themeId
                }

                is ShowcaseEvent.SelectSample -> {
                    val found = ShowcaseSamples.allSamples.find { it.id == event.sampleId }
                    if (found != null) {
                        selectedSample = found
                    }
                }

                ShowcaseEvent.ToggleStreaming -> {
                    if (streamingProgressIndex >= fullStreamingCode.length) {
                        streamingProgressIndex = 0
                        isStreamingActive = true
                    } else {
                        isStreamingActive = !isStreamingActive
                    }
                }

                ShowcaseEvent.ResetStreaming -> {
                    streamingProgressIndex = 0
                    isStreamingActive = false
                }

                is ShowcaseEvent.SetStreamingSpeed -> {
                    streamingSpeed = event.multiplier
                }

                ShowcaseEvent.ToggleLineRangeCrop -> {
                    isLineRangeCropped = !isLineRangeCropped
                }

                is ShowcaseEvent.RecordHighlightMetrics -> {
                    parseDurationMs = event.durationMs
                }

                is ShowcaseEvent.OpenInEditor -> {
                    navigator.goTo(SnippetEditorScreen(seedCode = event.code))
                }

                is ShowcaseEvent.SaveToNotebook -> {
                    coroutineScope.launch {
                        val sample = event.sample
                        snippetRepository.saveSnippet(
                            draft =
                                SnippetDraft(
                                    title = sample.title,
                                    code = sample.code,
                                    language = sample.language,
                                    source = SnippetSource.AUTHORED,
                                ),
                            tags = listOf("showcase", sample.language),
                            isSaved = true,
                        )
                        userMessage = "Saved \"${sample.title}\" to notebook!"
                    }
                }

                is ShowcaseEvent.SetApiRecipesSheetVisible -> {
                    isApiRecipesSheetVisible = event.visible
                }

                is ShowcaseEvent.SelectApiRecipe -> {
                    selectedRecipeId = event.recipeId
                }

                is ShowcaseEvent.UpdateRecipeEditorCode -> {
                    recipeEditorCode = event.code
                }

                is ShowcaseEvent.ShowMessage -> {
                    userMessage = event.message
                }

                ShowcaseEvent.DismissMessage -> {
                    userMessage = null
                }

                ShowcaseEvent.NavigateUp -> {
                    navigator.pop()
                }
            }
        },
    )
}
