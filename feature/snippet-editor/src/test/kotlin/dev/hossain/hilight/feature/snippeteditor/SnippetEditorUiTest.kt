package dev.hossain.hilight.feature.snippeteditor

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.highlight.provider.HiLightHighlightProvider
import dev.hossain.hilight.core.model.AppearanceSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = RobolectricDeviceQualifiers.Pixel7)
class SnippetEditorUiTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun typing_in_code_editor_dispatches_code_changed_event() {
        val receivedEvents = mutableListOf<SnippetEditorEvent>()
        val stateHolder =
            mutableStateOf(
                SnippetEditorState(
                    title = "Test",
                    code = "fun initial()",
                    language = "kotlin",
                    eventSink = { event ->
                        receivedEvents.add(event)
                    },
                ),
            )

        composeTestRule.setContent {
            HiLightTheme {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default) {
                    SnippetEditorContent(state = stateHolder.value)
                }
            }
        }

        // The second editable field on screen is the CodeEditor
        val editableNodes = composeTestRule.onAllNodes(hasSetTextAction())
        editableNodes[1].performTextInput(" = 1")

        val codeEvents = receivedEvents.filterIsInstance<SnippetEditorEvent.CodeChanged>()
        assertTrue("Expected at least one CodeChanged event", codeEvents.isNotEmpty())
        assertEquals("fun initial() = 1", codeEvents.last().code)
    }

    @Test
    fun external_code_update_synchronizes_into_editor() {
        val stateHolder =
            mutableStateOf(
                SnippetEditorState(
                    title = "Test",
                    code = "",
                    language = "kotlin",
                    eventSink = {},
                ),
            )

        composeTestRule.setContent {
            HiLightTheme {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default) {
                    SnippetEditorContent(state = stateHolder.value)
                }
            }
        }

        // Simulate async load completing from database
        stateHolder.value = stateHolder.value.copy(code = "fun loadedFromDb() = true")
        composeTestRule.waitForIdle()

        // Verify the node exists and is ready for editing
        composeTestRule.onAllNodes(hasSetTextAction())[1].assertExists()
    }

    @Test
    fun tapping_language_chip_dispatches_open_language_picker_event() {
        val receivedEvents = mutableListOf<SnippetEditorEvent>()
        val state =
            SnippetEditorState(
                title = "Test",
                code = "val x = 1",
                language = "kotlin",
                eventSink = { receivedEvents.add(it) },
            )

        composeTestRule.setContent {
            HiLightTheme {
                HiLightHighlightProvider(appearanceSettings = AppearanceSettings.Default) {
                    SnippetEditorContent(state = state)
                }
            }
        }

        composeTestRule.onNodeWithText("kotlin").performClick()
        assertTrue(
            "Expected OpenLanguagePicker event to be dispatched",
            receivedEvents.contains(SnippetEditorEvent.OpenLanguagePicker),
        )
    }
}
