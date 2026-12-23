package dev.hossain.hilight.feature.showcase

import androidx.compose.ui.text.input.TextFieldValue
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import dev.hossain.highlight.engine.HighlightTheme
import dev.hossain.hilight.core.highlight.theme.HiLightThemeDescriptor
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.feature.showcase.model.ComposableApiRecipes
import dev.hossain.hilight.feature.showcase.model.ComposableRecipeId
import dev.hossain.hilight.feature.showcase.model.ShowcaseSample

enum class ShowcaseSection(
    val label: String,
) {
    THEMES("Themes"),
    LANGUAGES("Languages"),
    LINES("Lines"),
    STREAMING("Streaming"),
}

data class ShowcaseState(
    val selectedSection: ShowcaseSection = ShowcaseSection.THEMES,
    val availableThemes: List<HiLightThemeDescriptor>,
    val selectedThemeId: String,
    val activeHighlightTheme: HighlightTheme,
    val availableSamples: List<ShowcaseSample>,
    val selectedSample: ShowcaseSample,
    val appearanceSettings: AppearanceSettings = AppearanceSettings.Default,
    val streamingCode: String,
    val isStreamingActive: Boolean,
    val streamingSpeedMultiplier: Float = 1.0f,
    val isLineRangeCropped: Boolean = true,
    val parseDurationMs: Long? = null,
    val isEngineWarmed: Boolean = true,
    val isApiRecipesSheetVisible: Boolean = false,
    val selectedRecipeId: ComposableRecipeId = ComposableRecipeId.SYNTAX_HIGHLIGHTED_CODE,
    val recipeEditorCode: TextFieldValue =
        TextFieldValue(
            ComposableApiRecipes.getRecipe(ComposableRecipeId.SYNTAX_HIGHLIGHTED_TEXT_EDITOR).sampleCode,
        ),
    val userMessage: String? = null,
    val eventSink: (ShowcaseEvent) -> Unit,
) : CircuitUiState

sealed interface ShowcaseEvent : CircuitUiEvent {
    data class SelectSection(
        val section: ShowcaseSection,
    ) : ShowcaseEvent

    data class SelectTheme(
        val themeId: String,
    ) : ShowcaseEvent

    data class SelectSample(
        val sampleId: String,
    ) : ShowcaseEvent

    data object ToggleStreaming : ShowcaseEvent

    data object ResetStreaming : ShowcaseEvent

    data class SetStreamingSpeed(
        val multiplier: Float,
    ) : ShowcaseEvent

    data object ToggleLineRangeCrop : ShowcaseEvent

    data class RecordHighlightMetrics(
        val durationMs: Long,
    ) : ShowcaseEvent

    data class OpenInEditor(
        val code: String,
        val language: String,
    ) : ShowcaseEvent

    data class SaveToNotebook(
        val sample: ShowcaseSample,
    ) : ShowcaseEvent

    data class SetApiRecipesSheetVisible(
        val visible: Boolean,
    ) : ShowcaseEvent

    data class SelectApiRecipe(
        val recipeId: ComposableRecipeId,
    ) : ShowcaseEvent

    data class UpdateRecipeEditorCode(
        val code: TextFieldValue,
    ) : ShowcaseEvent

    data class ShowMessage(
        val message: String,
    ) : ShowcaseEvent

    data object DismissMessage : ShowcaseEvent

    data object NavigateUp : ShowcaseEvent
}
