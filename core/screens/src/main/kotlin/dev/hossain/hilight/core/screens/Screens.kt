package dev.hossain.hilight.core.screens

import android.os.Parcelable
import com.slack.circuit.runtime.screen.Screen
import kotlinx.parcelize.Parcelize

/*
 * Centralized Circuit Screen Registry
 *
 * This file serves as the single source of truth for all Circuit Screen destinations
 * across the HiLight application.
 *
 * Architectural Rationale:
 * 1. Feature Decoupling & Module Boundaries:
 *    In HiLight's multi-module architecture, feature modules (`:feature:*`) depend strictly on `:core:*`
 *    modules. Feature-to-feature dependencies are strictly forbidden and enforced by Gradle boundary checks
 *    (`./gradlew checkModuleBoundaries`).
 * 2. Type-Safe Cross-Feature Navigation:
 *    Because features cannot depend on each other directly, navigating between features (e.g. from
 *    `:feature:snippet-list` to `:feature:snippet-detail`, or from `:feature:chat` to `:feature:snippet-editor`)
 *    requires that navigation screen keys are defined in a shared core module (`:core:screens`).
 * 3. Circuit UDF Flow:
 *    Every feature depends on `:core:screens`. Presenters and UIs bind to these screens using `@CircuitInject`,
 *    and presenters dispatch navigation calls using Circuit's `Navigator.goTo(Screen)` with full compile-time
 *    type safety, zero reflection, and zero coupling between feature implementations.
 */

/**
 * Navigation destination for the personal code snippet notebook list screen.
 *
 * Serves as the primary landing destination in the app navigation suite. Displays saved snippets,
 * tag filters, search capabilities, and provides entry points to snippet details and the editor.
 *
 * Owned and rendered by `:feature:snippet-list`.
 */
@Parcelize
data object SnippetListScreen : Screen, Parcelable

/**
 * Navigation destination for viewing a single code snippet in full detail.
 *
 * Displays the complete syntax-highlighted code block, title, language metadata, creation/update
 * timestamps, associated tags, delete/edit actions, and the offscreen image export sheet.
 *
 * Owned and rendered by `:feature:snippet-detail`.
 *
 * @property id The database primary key identifier of the [dev.hossain.hilight.core.model.Snippet] to load.
 */
@Parcelize
data class SnippetDetailScreen(
    val id: Long,
) : Screen,
    Parcelable

/**
 * Navigation destination for creating a new code snippet or editing an existing one.
 *
 * Supports live syntax highlighting during typing, manual and auto-detected language selection,
 * tag management, and external content ingestion (such as system share intents or saved chat blocks).
 *
 * Owned and rendered by `:feature:snippet-editor`.
 *
 * @property id The database primary key identifier of an existing snippet to edit, or `null` to create a new snippet.
 * @property seedCode Optional initial source code to pre-populate into the editor (e.g. from shared text or chat actions).
 */
@Parcelize
data class SnippetEditorScreen(
    val id: Long? = null,
    val seedCode: String? = null,
) : Screen,
    Parcelable

/**
 * Navigation destination for the interactive AI coding assistant chat screen.
 *
 * Provides live token streaming, markdown rendering, syntax-highlighted code blocks,
 * persistent Room threads, and optional pre-attached code context from Snippets or Gists.
 *
 * Owned and rendered by `:feature:chat`.
 *
 * @property initialCode Optional source code pre-attached from Snippet Detail, Editor, or Gist Detail.
 * @property initialLanguage Optional programming language identifier for the attached code.
 * @property initialTitle Optional title or filename for the attached code context.
 */
@Parcelize
data class ChatScreen(
    val initialCode: String? = null,
    val initialLanguage: String? = null,
    val initialTitle: String? = null,
) : Screen,
    Parcelable

/**
 * Navigation destination for the interactive `compose-highlight` feature showcase.
 *
 * Demonstrates syntax highlighting capabilities, all 190+ supported languages, bundled highlighting
 * themes (light and dark), streaming debouncing benchmarks, and edge-case rendering scenarios.
 *
 * Owned and rendered by `:feature:showcase`.
 */
@Parcelize
data object ShowcaseScreen : Screen, Parcelable

/**
 * Navigation destination for the application settings and preferences screen.
 *
 * Accessed via the Settings action in the Snippet notebook top app bar. Allows configuring editor
 * appearance (theme, font size, line numbers, soft wrap), AI chat model preferences, API keys,
 * cache clearance, and legal disclosures.
 *
 * Owned and rendered by `:feature:settings`.
 */
@Parcelize
data object SettingsScreen : Screen, Parcelable

/**
 * Navigation destination for open-source software license notices and legal disclosures.
 *
 * Renders third-party library licenses and attribution notices.
 *
 * Owned and rendered by `:feature:settings`.
 */
@Parcelize
data object OssLicensesScreen : Screen, Parcelable

/**
 * Navigation destination for the dedicated AI Coding Tutor (BYOK) configuration screen.
 *
 * Displays available AI chat providers (Cloudflare AI, OpenRouter, OpenCode, Custom endpoint)
 * with status badges, saved snippet settings, and chat history management.
 *
 * Owned and rendered by `:feature:settings`.
 */
@Parcelize
data object AiTutorSettingsScreen : Screen, Parcelable

/**
 * Navigation destination for configuring a specific AI coding tutor provider in full screen.
 *
 * Displays provider-specific overview, API key / endpoint configuration, model discovery,
 * and connection validation with a clear action to activate the provider.
 *
 * Owned and rendered by `:feature:settings`.
 *
 * @property providerName The `ChatProvider.name` identifier of the provider to configure.
 */
@Parcelize
data class AiProviderConfigScreen(
    val providerName: String,
) : Screen,
    Parcelable

/**
 * Navigation destination for Code Playground execution settings, FTUE disclaimer,
 * runner status, and upstream playground attributions.
 *
 * Owned and rendered by `:feature:settings`.
 */
@Parcelize
data object PlaygroundSettingsScreen : Screen, Parcelable

/**
 * Navigation destination for browsing, searching, and managing GitHub Gists.
 *
 * Top-level destination in the primary bottom navigation suite alongside Snippets and Chat.
 *
 * Owned and rendered by `:feature:gist`.
 */
@Parcelize
data object GistListScreen : Screen, Parcelable

/**
 * Navigation destination for viewing a multi-file GitHub Gist with syntax highlighting.
 *
 * Owned and rendered by `:feature:gist`.
 *
 * @property gistId The unique alphanumeric ID of the GitHub Gist.
 */
@Parcelize
data class GistDetailScreen(
    val gistId: String,
) : Screen,
    Parcelable

/**
 * Navigation destination for creating a new GitHub Gist or editing an existing one.
 *
 * Owned and rendered by `:feature:gist`.
 *
 * @property gistId The ID of the existing Gist to edit, or null to create a new Gist.
 * @property initialSnippetId Optional local snippet ID to prefill code/title from for export.
 */
@Parcelize
data class GistEditorScreen(
    val gistId: String? = null,
    val initialSnippetId: Long? = null,
) : Screen,
    Parcelable

/**
 * Navigation destination for setting up and managing GitHub Personal Access Token (PAT) authentication.
 *
 * Owned and rendered by `:feature:gist`.
 */
@Parcelize
data object GitHubAuthScreen : Screen, Parcelable
