package dev.hossain.hilight.feature.chat

import com.google.common.truth.Truth.assertThat
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.presenterTestOf
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.model.ChatMessage
import dev.hossain.hilight.core.model.ChatProvider
import dev.hossain.hilight.core.model.ChatRole
import dev.hossain.hilight.core.model.ChatSegment
import dev.hossain.hilight.core.model.ChatSettings
import dev.hossain.hilight.core.model.ChatThread
import dev.hossain.hilight.core.model.PlaygroundExecutionResult
import dev.hossain.hilight.core.model.PlaygroundSettings
import dev.hossain.hilight.core.model.RunnabilityStatus
import dev.hossain.hilight.core.model.snippetFingerprint
import dev.hossain.hilight.core.screens.AiTutorSettingsScreen
import dev.hossain.hilight.core.screens.ChatScreen
import dev.hossain.hilight.core.screens.SnippetEditorScreen
import dev.hossain.hilight.core.testing.FakeChatRepository
import dev.hossain.hilight.core.testing.FakePlaygroundRepository
import dev.hossain.hilight.core.testing.FakeSettingsRepository
import dev.hossain.hilight.core.testing.FakeSnippetMetadataEnricher
import dev.hossain.hilight.core.testing.FakeSnippetRepository
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ChatPresenterTest {
    private val settingsRepo = FakeSettingsRepository()
    private val metadataEnricher = FakeSnippetMetadataEnricher()

    private fun fakeChatRepo(
        tokens: List<String> = listOf("Hello", " from", " AI"),
        shouldFail: Boolean = false,
        failureMessage: String = "Inference failed",
    ): FakeChatRepository =
        FakeChatRepository().apply {
            promptHandler = { _, _, _, _ ->
                if (shouldFail) {
                    flow { throw RuntimeException(failureMessage) }
                } else {
                    flow {
                        val acc = StringBuilder()
                        for (token in tokens) {
                            acc.append(token)
                            emit(acc.toString())
                        }
                    }
                }
            }
        }

    @Test
    fun initial_state_defaults_toFreshNewChat() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen())
            val chatRepo = fakeChatRepo()
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf({
                ChatPresenter(ChatScreen(), navigator, chatRepo, snippetRepo, settingsRepo, FakePlaygroundRepository(), metadataEnricher)
            }) {
                val state = awaitItem()
                assertThat(state.activeThreadId).isNull()
                assertThat(state.activeThreadTitle).isNull()
                assertThat(state.messages).isEmpty()
                assertThat(state.currentInput).isEmpty()
                assertThat(state.selectedLanguage).isNull()
                assertThat(state.isStreaming).isFalse()
                assertThat(state.errorMessage).isNull()
            }
        }

    @Test
    fun updateInput_updatesCurrentInput() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen())
            val chatRepo = fakeChatRepo()
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf({
                ChatPresenter(ChatScreen(), navigator, chatRepo, snippetRepo, settingsRepo, FakePlaygroundRepository(), metadataEnricher)
            }) {
                val initial = awaitItem()
                initial.eventSink(ChatEvent.UpdateInput("What is a Flow?"))

                val updated = awaitItem()
                assertThat(updated.currentInput).isEqualTo("What is a Flow?")
            }
        }

    @Test
    fun selectLanguage_updatesLanguage() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen())
            val chatRepo = fakeChatRepo()
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf({
                ChatPresenter(ChatScreen(), navigator, chatRepo, snippetRepo, settingsRepo, FakePlaygroundRepository(), metadataEnricher)
            }) {
                val initial = awaitItem()
                initial.eventSink(ChatEvent.SelectLanguage("rust"))

                val updated = awaitItem()
                assertThat(updated.selectedLanguage).isEqualTo("rust")
            }
        }

    @Test
    fun sendMessage_createsThreadPersistsMessagesAndStreamsSegments() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen())
            val chatRepo =
                fakeChatRepo(
                    tokens =
                        listOf(
                            "Code:\n```kotlin\n",
                            "val x = 1\n",
                            "```\nDone!",
                        ),
                )
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf({
                ChatPresenter(ChatScreen(), navigator, chatRepo, snippetRepo, settingsRepo, FakePlaygroundRepository(), metadataEnricher)
            }) {
                val initial = awaitItem()
                initial.eventSink(ChatEvent.UpdateInput("Give me code"))

                val typingState = awaitItem()
                typingState.eventSink(ChatEvent.SendMessage)

                var state = awaitItem()
                while (state.messages.size < 2 || state.isStreaming || state.messages.any { it.isStreaming }) {
                    state = awaitItem()
                }

                assertThat(state.activeThreadId).isNotNull()
                assertThat(state.activeThreadTitle).isEqualTo("Give me code")
                assertThat(state.threads).hasSize(1)
                assertThat(state.isStreaming).isFalse()
                assertThat(state.messages).hasSize(2)

                val userMsg = state.messages[0]
                val assistantMsg = state.messages[1]
                assertThat(userMsg.isUser).isTrue()
                assertThat(userMsg.rawText).isEqualTo("Give me code")
                assertThat(assistantMsg.isUser).isFalse()
                assertThat(assistantMsg.isStreaming).isFalse()
                val codeSegment = assistantMsg.segments.filterIsInstance<ChatSegment.Code>().firstOrNull()
                assertThat(codeSegment).isNotNull()
                assertThat(codeSegment?.language).isEqualTo("kotlin")
                assertThat(codeSegment?.isComplete).isTrue()
            }
        }

    @Test
    fun startNewChat_resetsToDraftWhilePreservingSavedThread() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen())
            val chatRepo = fakeChatRepo()
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf({
                ChatPresenter(ChatScreen(), navigator, chatRepo, snippetRepo, settingsRepo, FakePlaygroundRepository(), metadataEnricher)
            }) {
                val initial = awaitItem()
                initial.eventSink(ChatEvent.UpdateInput("Question"))
                val updated = awaitItem()
                updated.eventSink(ChatEvent.SendMessage)

                var state = awaitItem()
                while (state.messages.size < 2 || state.isStreaming || state.messages.any { it.isStreaming }) {
                    state = awaitItem()
                }

                val createdThreadId = state.activeThreadId
                assertThat(createdThreadId).isNotNull()

                state.eventSink(ChatEvent.StartNewChat)
                var fresh = awaitItem()
                while (fresh.activeThreadId != null || fresh.messages.isNotEmpty()) {
                    fresh = awaitItem()
                }

                assertThat(fresh.activeThreadId as String?).isNull()
                assertThat(fresh.messages).isEmpty()
                assertThat(fresh.threads).hasSize(1)
                assertThat(
                    fresh.threads
                        .first()
                        .thread.id,
                ).isEqualTo(createdThreadId)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun selectThread_loadsPersistedMessagesAndLanguage() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen())
            val chatRepo =
                fakeChatRepo().apply {
                    seedThread(
                        thread =
                            ChatThread(
                                id = "saved-1",
                                title = "Rust Lifetimes",
                                language = "rust",
                            ),
                        messages =
                            listOf(
                                ChatMessage("m1", ChatRole.USER, "Explain lifetimes"),
                                ChatMessage("m2", ChatRole.ASSISTANT, "Lifetimes ensure valid references."),
                            ),
                    )
                }
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf({
                ChatPresenter(ChatScreen(), navigator, chatRepo, snippetRepo, settingsRepo, FakePlaygroundRepository(), metadataEnricher)
            }) {
                var state = awaitItem()
                while (state.threads.isEmpty()) {
                    state = awaitItem()
                }
                assertThat(state.activeThreadId).isNull()

                state.eventSink(ChatEvent.SelectThread("saved-1"))
                var loaded = awaitItem()
                while (loaded.messages.size < 2 || loaded.selectedLanguage != "rust") {
                    loaded = awaitItem()
                }

                assertThat(loaded.activeThreadId).isEqualTo("saved-1")
                assertThat(loaded.activeThreadTitle).isEqualTo("Rust Lifetimes")
                assertThat(loaded.selectedLanguage).isEqualTo("rust")
                assertThat(loaded.messages.map { it.rawText })
                    .containsExactly("Explain lifetimes", "Lifetimes ensure valid references.")
                    .inOrder()
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun renamePinAndDeleteThread_updatesState() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen())
            val chatRepo =
                fakeChatRepo().apply {
                    seedThread(
                        thread = ChatThread(id = "t1", title = "Old Title", language = "kotlin"),
                        messages = listOf(ChatMessage("m1", ChatRole.USER, "Hello")),
                    )
                }
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf({
                ChatPresenter(ChatScreen(), navigator, chatRepo, snippetRepo, settingsRepo, FakePlaygroundRepository(), metadataEnricher)
            }) {
                var state = awaitItem()
                while (state.threads.isEmpty()) {
                    state = awaitItem()
                }
                state.eventSink(ChatEvent.SelectThread("t1"))
                while (state.activeThreadId != "t1" || state.activeThreadTitle != "Old Title") {
                    state = awaitItem()
                }

                state.eventSink(ChatEvent.RenameThread("t1", "New Title"))
                while (state.activeThreadTitle != "New Title") {
                    state = awaitItem()
                }
                assertThat(state.activeThreadTitle).isEqualTo("New Title")

                state.eventSink(ChatEvent.TogglePinThread("t1", true))
                while (!state.isActiveThreadPinned) {
                    state = awaitItem()
                }
                assertThat(state.isActiveThreadPinned).isTrue()

                state.eventSink(ChatEvent.DeleteThread("t1"))
                while (state.activeThreadId != null || state.threads.isNotEmpty()) {
                    state = awaitItem()
                }
                assertThat(state.activeThreadId as String?).isNull()
                assertThat(state.threads).isEmpty()
            }
        }

    @Test
    fun saveToNotebook_savesSnippetToRepository() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen())
            val chatRepo = fakeChatRepo()
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf({
                ChatPresenter(ChatScreen(), navigator, chatRepo, snippetRepo, settingsRepo, FakePlaygroundRepository(), metadataEnricher)
            }) {
                val initial = awaitItem()
                initial.eventSink(ChatEvent.SaveToNotebook("val x = 42", "kotlin"))

                var updated = awaitItem()
                while (updated.snackbarMessage == null) {
                    updated = awaitItem()
                }
                assertThat(updated.snackbarMessage).isEqualTo("Saved to Notebook")
                assertThat(updated.savedSnippetFingerprints).contains(snippetFingerprint("val x = 42"))
            }
        }

    @Test
    fun saveToNotebook_togglesSaveAndRemovalOnRepeatedTap() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen())
            val chatRepo = fakeChatRepo()
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf({
                ChatPresenter(ChatScreen(), navigator, chatRepo, snippetRepo, settingsRepo, FakePlaygroundRepository(), metadataEnricher)
            }) {
                val initial = awaitItem()
                initial.eventSink(ChatEvent.SaveToNotebook("val x = 42", "kotlin"))

                var updated = awaitItem()
                while (updated.snackbarMessage == null) {
                    updated = awaitItem()
                }
                assertThat(updated.snackbarMessage).isEqualTo("Saved to Notebook")
                assertThat(updated.savedSnippetFingerprints).contains(snippetFingerprint("val x = 42"))

                updated.eventSink(ChatEvent.SaveToNotebook("val x = 42", "kotlin"))

                var removed = awaitItem()
                while (removed.snackbarMessage != "Removed from Notebook") {
                    removed = awaitItem()
                }
                assertThat(removed.snackbarMessage).isEqualTo("Removed from Notebook")
                assertThat(removed.savedSnippetFingerprints).doesNotContain(snippetFingerprint("val x = 42"))
            }
        }

    @Test
    fun openInEditor_navigatesToSnippetEditorScreen() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen())
            val chatRepo = fakeChatRepo()
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf({
                ChatPresenter(ChatScreen(), navigator, chatRepo, snippetRepo, settingsRepo, FakePlaygroundRepository(), metadataEnricher)
            }) {
                val initial = awaitItem()
                initial.eventSink(ChatEvent.OpenInEditor("fun hello() {}"))

                val goToScreen = navigator.awaitNextScreen()
                assertThat(goToScreen).isEqualTo(SnippetEditorScreen(seedCode = "fun hello() {}"))
            }
        }

    @Test
    fun errorHandling_surfacesErrorMessage() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen())
            val chatRepo =
                fakeChatRepo(
                    shouldFail = true,
                    failureMessage = "Daily learning limit reached. Please try again tomorrow.",
                )
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf({
                ChatPresenter(ChatScreen(), navigator, chatRepo, snippetRepo, settingsRepo, FakePlaygroundRepository(), metadataEnricher)
            }) {
                val initial = awaitItem()
                initial.eventSink(ChatEvent.UpdateInput("Fail prompt"))
                val typing = awaitItem()
                typing.eventSink(ChatEvent.SendMessage)

                var state = awaitItem()
                while (state.errorMessage == null || state.isStreaming || state.messages.isEmpty()) {
                    state = awaitItem()
                }

                assertThat(state.isStreaming).isFalse()
                assertThat(state.errorMessage).contains("Daily learning limit reached")
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun appearance_settings_are_observed_and_passed_to_state() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen())
            val chatRepo = fakeChatRepo()
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf({
                ChatPresenter(ChatScreen(), navigator, chatRepo, snippetRepo, settingsRepo, FakePlaygroundRepository(), metadataEnricher)
            }) {
                val state = awaitItem()
                assertThat(state.appearanceSettings).isEqualTo(AppearanceSettings.Default)

                val custom = AppearanceSettings.Default.copy(fontSize = 18, showLineNumbers = false)
                settingsRepo.updateSettings(custom)

                val updatedState = awaitItem()
                assertThat(updatedState.appearanceSettings.fontSize).isEqualTo(18)
                assertThat(updatedState.appearanceSettings.showLineNumbers).isFalse()
            }
        }

    @Test
    fun openAiTutorSettings_navigatesToAiTutorSettingsScreen() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen())
            val chatRepo = fakeChatRepo()
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf({
                ChatPresenter(ChatScreen(), navigator, chatRepo, snippetRepo, settingsRepo, FakePlaygroundRepository(), metadataEnricher)
            }) {
                val initial = awaitItem()
                initial.eventSink(ChatEvent.OpenAiTutorSettings)

                assertThat(navigator.awaitNextScreen()).isEqualTo(AiTutorSettingsScreen)
            }
        }

    @Test
    fun initialCode_attachesContextAndPreselectsLanguage() =
        runTest {
            val screen =
                ChatScreen(
                    initialCode = "fun greet() = println(\"Hi\")",
                    initialLanguage = "kotlin",
                    initialTitle = "Greeter",
                )
            val navigator = FakeNavigator(root = screen)
            val chatRepo = fakeChatRepo()
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf(
                { ChatPresenter(screen, navigator, chatRepo, snippetRepo, settingsRepo, FakePlaygroundRepository(), metadataEnricher) },
            ) {
                val state = awaitItem()
                assertThat(state.canNavigateBack).isTrue()
                assertThat(state.selectedLanguage).isEqualTo("kotlin")
                assertThat(state.attachedContext).isNotNull()
                assertThat(state.attachedContext?.title).isEqualTo("Greeter")
                assertThat(state.attachedContext?.lineCount).isEqualTo(1)

                state.eventSink(ChatEvent.DismissAttachedContext)
                val dismissed = awaitItem()
                assertThat(dismissed.attachedContext).isNull()
            }
        }

    @Test
    fun quickActionClicked_prependsCodeContextCreatesThreadAndClearsContext() =
        runTest {
            val screen =
                ChatScreen(
                    initialCode = "fn add(a: i32, b: i32) -> i32 { a + b }",
                    initialLanguage = "rust",
                    initialTitle = "add.rs",
                )
            val navigator = FakeNavigator(root = screen)
            val chatRepo = fakeChatRepo()
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf(
                { ChatPresenter(screen, navigator, chatRepo, snippetRepo, settingsRepo, FakePlaygroundRepository(), metadataEnricher) },
            ) {
                val initial = awaitItem()
                initial.eventSink(
                    ChatEvent.QuickActionClicked(
                        actionLabel = "Explain this code",
                        prompt = "Explain what this code does.",
                    ),
                )

                var state = awaitItem()
                while (state.messages.size < 2 || state.isStreaming || state.messages.any { it.isStreaming }) {
                    state = awaitItem()
                }

                assertThat(state.attachedContext).isNull()
                assertThat(state.activeThreadTitle).isEqualTo("Explain this code: add.rs")
                assertThat(state.messages.first().rawText).contains("fn add(a: i32, b: i32)")
                assertThat(chatRepo.lastPrompt).contains("```rust")
            }
        }

    @Test
    fun navigateBack_popsNavigator() =
        runTest {
            val screen = ChatScreen(initialCode = "val x = 1", initialLanguage = "kotlin", initialTitle = "X")
            val navigator = FakeNavigator(root = screen)
            val chatRepo = fakeChatRepo()
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf(
                { ChatPresenter(screen, navigator, chatRepo, snippetRepo, settingsRepo, FakePlaygroundRepository(), metadataEnricher) },
            ) {
                val initial = awaitItem()
                initial.eventSink(ChatEvent.NavigateBack)
                navigator.awaitPop()
            }
        }

    @Test
    fun shareActiveThread_formatsMarkdownAndClearsOnDismiss() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen())
            val chatRepo =
                fakeChatRepo().apply {
                    seedThread(
                        thread = ChatThread(id = "t-share", title = "Kotlin Flow", language = "kotlin"),
                        messages =
                            listOf(
                                ChatMessage("m1", ChatRole.USER, "How does Flow work?"),
                                ChatMessage("m2", ChatRole.ASSISTANT, "Flows emit sequentially."),
                            ),
                    )
                }
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf({
                ChatPresenter(ChatScreen(), navigator, chatRepo, snippetRepo, settingsRepo, FakePlaygroundRepository(), metadataEnricher)
            }) {
                var state = awaitItem()
                while (state.threads.isEmpty()) {
                    state = awaitItem()
                }
                state.eventSink(ChatEvent.SelectThread("t-share"))
                while (state.messages.size < 2) {
                    state = awaitItem()
                }

                state.eventSink(ChatEvent.ShareActiveThread)
                while (state.shareMarkdownPayload == null) {
                    state = awaitItem()
                }
                val payload = requireNotNull(state.shareMarkdownPayload)
                assertThat(payload.first).isEqualTo("Kotlin Flow")
                assertThat(payload.second).contains("# Kotlin Flow")
                assertThat(payload.second).contains("## You\n\nHow does Flow work?")
                assertThat(payload.second).contains("## Assistant\n\nFlows emit sequentially.")

                state.eventSink(ChatEvent.DismissShareMarkdown)
                val dismissed = awaitItem()
                assertThat(dismissed.shareMarkdownPayload).isNull()
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun clearUnpinnedAndClearAllHistory_manageThreadsAndActiveSelection() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen())
            val chatRepo =
                fakeChatRepo().apply {
                    seedThread(
                        thread = ChatThread(id = "t-pin", title = "Pinned", isPinned = true),
                        messages = listOf(ChatMessage("m1", ChatRole.USER, "Keep me")),
                    )
                    seedThread(
                        thread = ChatThread(id = "t-unpin", title = "Unpinned", isPinned = false),
                        messages = listOf(ChatMessage("m2", ChatRole.USER, "Delete me")),
                    )
                }
            val snippetRepo = FakeSnippetRepository()

            presenterTestOf({
                ChatPresenter(ChatScreen(), navigator, chatRepo, snippetRepo, settingsRepo, FakePlaygroundRepository(), metadataEnricher)
            }) {
                var state = awaitItem()
                while (state.threads.size < 2) {
                    state = awaitItem()
                }
                state.eventSink(ChatEvent.SelectThread("t-unpin"))
                while (state.activeThreadId != "t-unpin") {
                    state = awaitItem()
                }

                state.eventSink(ChatEvent.ClearUnpinnedHistory)
                while (state.threads.size != 1 || state.activeThreadId != null) {
                    state = awaitItem()
                }
                assertThat(
                    state.threads
                        .first()
                        .thread.id,
                ).isEqualTo("t-pin")

                state.eventSink(ChatEvent.ClearAllHistory)
                while (state.threads.isNotEmpty()) {
                    state = awaitItem()
                }
                assertThat(state.threads).isEmpty()
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun runCodeBlock_missingMainEntryPoint_triggersRunnabilityDialogAndMakeRunnable() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen())
            val chatRepo = fakeChatRepo()
            val snippetRepo = FakeSnippetRepository()
            val playgroundRepo =
                FakePlaygroundRepository(
                    initialSettings = PlaygroundSettings(isEnabled = true, hasAcceptedDisclaimer = true),
                )

            presenterTestOf({
                ChatPresenter(ChatScreen(), navigator, chatRepo, snippetRepo, settingsRepo, playgroundRepo, metadataEnricher)
            }) {
                var state = awaitItem()
                while (!state.isPlaygroundEnabled) {
                    state = awaitItem()
                }

                // Unsupported language should be ignored
                state.eventSink(ChatEvent.RunCodeBlock("{\"a\":1}", "json"))
                expectNoEvents()

                // Missing main() in Rust should surface runnability warning dialog
                state.eventSink(ChatEvent.RunCodeBlock("let x = 1;", "rust"))
                val warningState = awaitItem()
                assertThat(warningState.runnabilityPromptTarget?.result?.status)
                    .isEqualTo(RunnabilityStatus.MISSING_ENTRY_POINT)

                warningState.eventSink(ChatEvent.AskAiToMakeRunnable("let x = 1;", "rust"))
                var followUpState = awaitItem()
                while (followUpState.messages.size < 2 || followUpState.isStreaming || followUpState.messages.any { it.isStreaming }) {
                    followUpState = awaitItem()
                }
                assertThat(followUpState.runnabilityPromptTarget).isNull()
                assertThat(chatRepo.lastPrompt).contains("main")
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun runCodeBlock_executesRunnableCodeAndSupportsFixWithAi() =
        runTest {
            val navigator = FakeNavigator(root = ChatScreen())
            val chatRepo = fakeChatRepo()
            val snippetRepo = FakeSnippetRepository()
            val playgroundRepo =
                FakePlaygroundRepository(
                    initialSettings = PlaygroundSettings(isEnabled = true, hasAcceptedDisclaimer = true),
                ).apply {
                    executionResult = PlaygroundExecutionResult.CompilationError(diagnostic = "unresolved reference: foo")
                }

            presenterTestOf({
                ChatPresenter(ChatScreen(), navigator, chatRepo, snippetRepo, settingsRepo, playgroundRepo, metadataEnricher)
            }) {
                var state = awaitItem()
                while (!state.isPlaygroundEnabled) {
                    state = awaitItem()
                }

                state.eventSink(ChatEvent.RunCodeBlock("fun main() { foo() }", "kotlin"))
                var resultState = awaitItem()
                while (resultState.activePlaygroundExecution?.result == null) {
                    resultState = awaitItem()
                }
                val exec = requireNotNull(resultState.activePlaygroundExecution)
                assertThat(exec.result)
                    .isInstanceOf(PlaygroundExecutionResult.CompilationError::class.java)

                resultState.eventSink(
                    ChatEvent.AskAiToFixError(
                        code = "fun main() { foo() }",
                        language = "kotlin",
                        diagnostic = "unresolved reference: foo",
                    ),
                )
                var fixedState = awaitItem()
                while (fixedState.messages.size < 2 || fixedState.isStreaming || fixedState.messages.any { it.isStreaming }) {
                    fixedState = awaitItem()
                }
                assertThat(fixedState.activePlaygroundExecution).isNull()
                assertThat(chatRepo.lastPrompt).contains("unresolved reference: foo")
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `SaveToNotebook schedules metadata enrichment when Cloudflare provider and setting enabled`() =
        runTest {
            val chatRepo = fakeChatRepo()
            val snippetRepo = FakeSnippetRepository()
            val enricher = FakeSnippetMetadataEnricher()
            val navigator = FakeNavigator(root = ChatScreen())

            presenterTestOf({
                ChatPresenter(
                    ChatScreen(),
                    navigator,
                    chatRepo,
                    snippetRepo,
                    settingsRepo,
                    FakePlaygroundRepository(),
                    enricher,
                )
            }) {
                val initial = awaitItem()
                initial.eventSink(ChatEvent.SaveToNotebook(code = "use std::fs::File;\nfn main() {}", language = "rust"))
                var savedState = awaitItem()
                while (savedState.snackbarMessage == null) {
                    savedState = awaitItem()
                }
                assertThat(savedState.snackbarMessage).isEqualTo("Saved to Notebook")
                assertThat(enricher.scheduledEnrichments).hasSize(1)
                assertThat(enricher.scheduledEnrichments.first().initialTitle).isEqualTo("use std::fs::File;")
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `SaveToNotebook skips metadata enrichment when BYOK provider is active`() =
        runTest {
            val chatRepo =
                FakeChatRepository(
                    initialSettings = ChatSettings(provider = ChatProvider.OPENROUTER_BYOK, apiKey = "sk-or-test"),
                )
            val snippetRepo = FakeSnippetRepository()
            val enricher = FakeSnippetMetadataEnricher()
            val navigator = FakeNavigator(root = ChatScreen())

            presenterTestOf({
                ChatPresenter(
                    ChatScreen(),
                    navigator,
                    chatRepo,
                    snippetRepo,
                    settingsRepo,
                    FakePlaygroundRepository(),
                    enricher,
                )
            }) {
                var state = awaitItem()
                while (!state.providerSubtitle.contains("OpenRouter")) {
                    state = awaitItem()
                }
                state.eventSink(ChatEvent.SaveToNotebook(code = "fun main() {}", language = "kotlin"))
                var savedState = awaitItem()
                while (savedState.snackbarMessage == null) {
                    savedState = awaitItem()
                }
                assertThat(savedState.snackbarMessage).isEqualTo("Saved to Notebook")
                assertThat(enricher.scheduledEnrichments).isEmpty()
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `SaveToNotebook skips metadata enrichment when autoTitleAndTagging is disabled`() =
        runTest {
            val chatRepo =
                FakeChatRepository(
                    initialSettings = ChatSettings(provider = ChatProvider.CLOUDFLARE_DEMO, autoTitleAndTagging = false),
                )
            val snippetRepo = FakeSnippetRepository()
            val enricher = FakeSnippetMetadataEnricher()
            val navigator = FakeNavigator(root = ChatScreen())

            presenterTestOf({
                ChatPresenter(
                    ChatScreen(),
                    navigator,
                    chatRepo,
                    snippetRepo,
                    settingsRepo,
                    FakePlaygroundRepository(),
                    enricher,
                )
            }) {
                val initial = awaitItem()
                initial.eventSink(ChatEvent.SaveToNotebook(code = "fun main() {}", language = "kotlin"))
                var savedState = awaitItem()
                while (savedState.snackbarMessage == null) {
                    savedState = awaitItem()
                }
                assertThat(savedState.snackbarMessage).isEqualTo("Saved to Notebook")
                assertThat(enricher.scheduledEnrichments).isEmpty()
                cancelAndIgnoreRemainingEvents()
            }
        }
}
