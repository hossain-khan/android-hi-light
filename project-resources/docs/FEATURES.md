# Snippet - Current Feature Tour & Inventory

> **Version:** `0.28.0` (Current Release)  
> **Last Verified:** December 2026  
> This document details the **actual implemented and shipped features** currently present in the Snippet codebase.

---

## 📑 Table of Contents

1. [Personal Code Notebook & Library](#1-personal-code-notebook--library)
2. [Code Reader & Detail](#2-code-reader--detail)
3. [Syntax-Highlighted Code Editor](#3-syntax-highlighted-code-editor)
4. [AI Coding Assistant & Streaming Chat](#4-ai-coding-assistant--streaming-chat)
5. [Styled Image Export (Carbon / Ray.so Style)](#5-styled-image-export-carbon--rayso-style)
6. [GitHub Gist Cloud Integration](#6-github-gist-cloud-integration)
7. [System Ingestion & Android Intent Integration](#7-system-ingestion--android-intent-integration)
8. [Showcase & Theme Gallery](#8-showcase--theme-gallery)
9. [Settings, Appearance & AI Configuration](#9-settings-appearance--ai-configuration)
10. [Multi-Language Code Execution Playground](#10-multi-language-code-execution-playground)
11. [Architecture & Reliability Safeguards](#11-architecture--reliability-safeguards)

---

## 1. Personal Code Notebook & Library
**Modules:** [`:feature:snippet-list`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/feature/snippet-list), [`:core:database`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/core/database), [`:core:data`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/core/data)

- **Two-Tier Storage Architecture**:
  - **Saved Snippets (`isSaved = true`)**: The user's curated notebook. Persisted permanently in SQLite via Room.
  - **Recents (`isSaved = false`)**: Automatically captured history from incoming shares, opened files, and transient views. Bounded by **deterministic 50-row pruning** (`SnippetDao.pruneRecents`) to avoid unbounded storage growth.
- **Unified Feed & Quick Filters**:
  - Unified chronological stream displaying all snippets seamlessly without confusing tab switching.
  - Unsaved items display a subtle "Recent" badge chip alongside their language chip to clearly distinguish them from saved items, in addition to the filled/outlined favorite heart icon.
  - Horizontal filter strip offering 1-tap language and hashtag filters with instant clear actions.
- **SQLite FTS4 Full-Text Search**:
  - Virtual table index ([`SnippetFts`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/core/database/src/main/kotlin/dev/hossain/hilight/core/database/SnippetFts.kt)) indexing code snippets, titles, and notes.
  - Instant token and prefix matching across saved snippets, recents, or the entire collection.
- **Tagging & Filtering**:
  - Many-to-many relationship ([`SnippetTagCrossRef`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/core/database/src/main/kotlin/dev/hossain/hilight/core/database/SnippetTagCrossRef.kt)) with cascading deletes.
  - Filter snippets by tag chip or programming language identifier.
- **Material 3 Expressive UI**:
  - Surface container tiers, formatted timestamps, language badges, and expressive empty states with direct entry points for creating new snippets, pasting code, or asking AI.

---

## 2. Code Reader & Detail
**Modules:** [`:feature:snippet-detail`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/feature/snippet-detail), [`:core:highlight`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/core/highlight)

- **True Syntax Highlighting**:
  - Rendered via [`compose-highlight`](https://github.com/hossain-khan/android-compose-highlight) with automatic light/dark theme adaptation.
- **Customizable Typography & Ambient Settings**:
  - Automatically adapts to global appearance preferences via `LocalAppearanceSettings`: font size scaling (10sp-24sp), monospace font family resolution (`"default"`, `"monospace"`, `"sans-serif"`, `"serif"`, `"cursive"`), line numbering toggle, soft-wrap toggle, and syntax themes.
- **Quick Action Bar**:
  - **Run**: Executes code snippet remotely in Code Playground when remote execution is enabled.
  - **Edit**: Opens snippet in the syntax-highlighted editor.
  - **Save/Unsave Toggle**: One-tap promotion from recents to saved notebook (or demotion back).
  - **Copy**: Copies clean code to clipboard.
  - **Share**: Shares raw text via Android's native share sheet.
  - **Export Image**: Generates a high-res styled image card.
  - **Export to GitHub Gist**: 1-tap export that launches the Gist editor prefilled with the snippet title and source code.
  - **Delete**: Removes snippet with a confirmation alert dialog.

---

## 3. Syntax-Highlighted Code Editor
**Modules:** [`:feature:snippet-editor`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/feature/snippet-editor), [`:core:highlight`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/core/highlight)

- **Live Real-Time Syntax Highlighting**:
  - Built on `SyntaxHighlightedTextEditor` with live highlighting debouncing as the user types.
  - **Cursor Stability**: Uses `rememberSaveable` with `TextFieldValue.Saver` and non-destructive external state synchronization to ensure the cursor stays exactly where the user is typing.
- **Full 190+ Language Catalog**:
  - Bottom sheet picker ([`LanguagePickerSheet`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/core/designsystem/src/main/kotlin/dev/hossain/hilight/core/designsystem/component/LanguagePickerSheet.kt)) dynamically queried from the engine's official `supportedLanguages` API.
  - Searchable language list covering all 190+ languages bundled with Highlight.js.
- **Language Detection**:
  - Heuristic analyzer automatically guesses code language on import or seed code paste.
- **Tag Management & Discard Safety**:
  - Inline tag chips creation and deletion.
  - Discard confirmation dialog when navigating back with uncommitted edits.

---

## 4. AI Coding Assistant & Streaming Chat
**Modules:** [`:feature:chat`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/feature/chat), [`:core:network`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/core/network), [`:core:highlight`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/core/highlight)

- **SSE Token Streaming**:
  - Real-time Server-Sent Events (SSE) streaming using OkHttp with zero-overhead token ingestion.
- **Zero-Flicker Streaming Markdown**:
  - Powered by `multiplatform-markdown-renderer` (`v0.45.0`) with state hoisting (`retainState = true`).
  - **Defensive AST Interception**: Custom AST preprocessing safely handles in-flight unclosed code fences (```` ``` ````) during streaming, avoiding blank flashes or syntax tree layout thrashing.
- **Interactive Code Block Action Bar**:
  - **Content-Addressable Save/Unsave**: Computes normalized code fingerprints (`snippetFingerprint(code)`) to detect if generated code is already saved in the database.
  - Renders a green/primary checkmark with "Saved" when preserved, allowing instant toggle to save or remove snippets directly from the chat feed.
  - One-tap "Open in Editor", "Copy", "Export Image", and opt-in **"Run in Playground"** (strictly gated to enabled Playground settings and supported languages, with `main()` entry-point validation, "Make runnable with AI", and "Fix with AI" error recovery).
- **Intelligent Auto-Scroll with Instant User Takeover**:
  - Follows active token generation to the true bottom edge of tall messages.
  - User dragging/scrolling immediately disengages auto-follow so earlier text can be read without scroll fighting.
  - Floating action button ("Jump to bottom" / "New messages below") smoothly snaps back to follow mode.
- **Multi-Provider Support (BYOK)**:
  - **Cloudflare AI Tutor Proxy**: Built-in default endpoint.
  - **OpenRouter**: Full dynamic model discovery (`/v1/models`) and selection.
  - **OpenCode**: Custom base URL and model configuration.
- **Persistent Chat History & Multiple Threads (Room v3)**:
  - Automatically persists conversations in SQLite (`chat_threads` and `chat_messages` with cascade delete) using a hybrid streaming overlay so SSE token streaming never contends with SQLite writes.
  - Launches on a fresh New Chat with Conversation History 1 tap away via a Material 3 `ModalBottomSheet` on phones and a permanent left sidebar on expanded tablets (`>= 840dp`).
  - Supports searching threads by title or message content, Pin/Unpin, Rename, Delete with confirmation, **Share as Markdown** via Android's native share sheet, **Clear History** (unpinned-only or all) from AI Tutor Settings, deterministic 50-thread pruning for unpinned threads, and 20-message context windowing for long threads.
- **Contextual "Ask AI" from Snippets & Gists**:
  - 1-tap **Ask AI** entry points from Snippet Detail, Snippet Editor, and Gist Detail pre-attach code context with collapsible preview and quick actions (*Explain this code*, *Find bugs & edge cases*, *Optimize & refactor*, *Write unit tests*) into a new persisted chat thread.
- **Background AI Title & Tag Generation (`EnrichSnippetMetadataWorker`)**:
  - When saving a code block from AI Chat with the free **Cloudflare Workers AI** provider active and **Auto-title & tag saved snippets** enabled (ON by default), a `WorkManager` background job generates a concise descriptive title and topic tags and updates the Room snippet reactively.
  - Strictly skips non-Cloudflare / BYOK providers so users' paid API tokens are never spent on background metadata generation, and preserves manual renames made before the worker completes.

---

## 5. Styled Image Export (Carbon / Ray.so Style)
**Modules:** [`:core:export`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/core/export)

- **High-Resolution Card Rendering**:
  - Produces publication-quality code cards with macOS-style window controls (traffic light dots), language indicator, and subtle watermark.
- **6 Designer Gradients**:
  - *Midnight*, *Breeze*, *Sunset*, *Emerald*, *Obsidian*, and *Amethyst*.
- **Auto-Fit Natural Width**:
  - Uses Compose `TextMeasurer` to measure the longest code lines and dynamically scale card width, eliminating horizontal truncation on wide lines of code.
- **Decoupled Architecture**:
  - Horizontally scrollable preview viewport decoupled from the offscreen `GraphicsLayer` render capture for artifact-free image generation.
- **Zero-Permission Android Sharing**:
  - Renders bitmaps to app-internal `cacheDir/exports/` and shares using Android's secure `FileProvider`.

---

## 6. GitHub Gist Cloud Integration
**Modules:** [`:feature:gist`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/feature/gist), [`:core:network`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/core/network), [`:core:database`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/core/database), [`:core:datastore`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/core/datastore), [`:core:data`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/core/data)

- **Personal Access Token (PAT) Onboarding**:
  - Secure token authentication with validation against GitHub's `/user` endpoint, scopes guidance (`gist`), and instant user profile verification.
- **Offline-First Room Caching**:
  - SQLite Room schema migration v2 (`GistEntity`, `GistFileEntity`, `GistWithFiles`, `GistDao`) for fast offline access and pull-to-refresh synchronization.
- **Gist Browser & Search**:
  - Browse public and secret Gists with owner avatars, timestamps, file badges, and quick search.
- **Multi-File Code Viewer & Tabs**:
  - Scrollable secondary file tabs for viewing multi-file Gists with full syntax highlighting via `compose-highlight` respecting user appearance settings.
  - One-tap actions: Copy file content, Open in external browser, Import file to local snippet notebook, Edit in editor, and Delete Gist with confirmation dialog.
- **Full Multi-File Gist Editor**:
  - Create new Gists or edit existing ones with multi-file addition/deletion, public/secret visibility toggle, and live syntax highlighting via `CodeEditor` with dynamic file extension language detection.
- **Bidirectional 1-Tap Import & Export**:
  - Import any Gist file directly into your local snippet notebook.
  - Export any local snippet into a new GitHub Gist from `SnippetDetailUi` or `SnippetExportBottomSheet`.

---

## 7. System Ingestion & Android Intent Integration
**Modules:** [`:app`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/app), [`:core:model`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/core/model), [`:core:data`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/core/data)

- **Android System Share Target (`ACTION_SEND`, `text/plain`)**:
  - App declares an intent filter to receive shared text from any application (Chrome, Slack, Gmail, Notes).
  - Automatically captures code, extracts subjects, tags as `SnippetSource.SHARED`, and saves to recents while navigating directly to detail view.
- **File Manager Opening (`ACTION_VIEW`, `text/*`, `content://`, `file://`)**:
  - Opens local source code files from file managers.
  - Reads up to 512 KB with strict UTF-8 validation to protect against OOMs.
  - Infers programming language automatically from file extension (e.g. `.kt`, `.py`, `.rs`, `.go`, `.sql`, `.js`, etc.).

---

## 8. Showcase & Theme Gallery
**Modules:** [`:feature:showcase`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/feature/showcase), [`:core:highlight`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/core/highlight)

- **Theme Matrix**:
  - Live interactive rendering of the 8 bundled syntax themes:
    - *Tomorrow*, *Tomorrow Night*, *Dracula*, *GitHub Dark*, *GitHub Light*, *Atom One Dark*, *Atom One Light*, *Alucard Light*.
- **Language Matrix**:
  - Tests and validates syntax highlighting across 190+ languages.
- **Streaming Simulation Replay**:
  - Deterministic replay simulator that streams code blocks token-by-token with configurable playback speeds (Slow, Normal, Fast, Instant) without requiring network connectivity or API keys.
- **Library Public Composable API Recipes**:
  - Dedicated bottom sheet showcasing all 3 public composables from `dev.hossain:compose-highlight` (`SyntaxHighlightedCode`, `StreamingSyntaxHighlightedCode`, `SyntaxHighlightedTextEditor`) with live interactive previews, copyable recipes, parameter dictionaries, and official doc links.

---

## 9. Settings, Appearance & AI Configuration
**Modules:** [`:feature:settings`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/feature/settings), [`:core:datastore`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/core/datastore)

- **Appearance Settings (DataStore Preferences)**:
  - Theme mode: *System Default*, *Light*, *Dark*.
  - Font size slider (10sp to 24sp).
  - Monospace font family selection with dynamic resolution (`FontFamily.Monospace`, `SansSerif`, `Serif`, `Cursive`).
  - Toggle line numbers on/off.
  - Toggle code soft-wrap on/off.
  - Syntax themes selection for Light and Dark modes.
- **GitHub Account & Gist Integration**:
  - Real-time GitHub authentication tile displaying authenticated user avatar, username, and PAT status.
  - Direct entry point to manage Gists or configure/revoke Personal Access Tokens.
- **AI Coding Tutor (BYOK) Configuration**:
  - Dedicated `AiTutorSettingsScreen` with provider selection cards: Cloudflare Workers AI (Free), OpenRouter (Recommended BYOK), OpenCode, and Custom Endpoints.
  - Live model discovery (`/v1/models`), searchable model bottom sheet, SWE-Bench leaderboard recommendations, connectivity testing, **Auto-title & tag saved snippets** toggle (ON by default), and **Clear History** controls.
- **Code Execution & Upstream Attribution Settings**:
  - Dedicated `PlaygroundSettingsScreen` with master toggle for remote cloud code execution (disabled by default).
  - Upstream runner attribution cards detailing service maintainers, open source licenses, attribution notices, and direct links to official websites and source repositories.
- **Attribution & Licenses**:
  - Integrated open source license screen honoring Highlight.js BSD-3 and Apache 2.0 dependencies.

---

## 10. Multi-Language Code Execution Playground
**Modules:** [`:feature:snippet-detail`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/feature/snippet-detail), [`:feature:snippet-editor`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/feature/snippet-editor), [`:feature:settings`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/feature/settings), [`:core:network`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/core/network), [`:core:data`](file:///Users/hossain/dev/repos/android-apps/android-hi-light/core/data)

- **Remote Cloud Sandbox Execution**:
  - Run source code snippets directly from `SnippetDetailUi` and `SnippetEditorUi` in Kotlin, Rust, Go, Python, TypeScript, Java, and Swift.
  - Remote compilation executes in secure, isolated sandboxes via community compiler runners over HTTPS without requiring local compilers or build tools.
- **Terminal Output Bottom Sheet (`PlaygroundOutputBottomSheet`)**:
  - Publication-grade terminal output sheet presenting standard output (`stdout`), compiler errors and diagnostics (`stderr`), compiler release version, execution duration in milliseconds, and exit status code.
  - Edge caching indicator (`⚡ Cached`) surfaces cache hits when identical source code was recently evaluated.
- **Strict Privacy Gating & Friendly FTUE Disclaimer**:
  - Code execution is strictly opt-in and disabled by default.
  - Interactive "Good to know" first-time user experience disclaimer (`PlaygroundDisclaimerDialog`) transparently informs users that snippets are compiled in remote cloud sandboxes over HTTPS before enabling.
  - Run actions and icons are completely hidden from the detail view and editor when code execution is turned off in Settings.
  - Zero network calls are made to compiler backends when code execution is disabled.
- **Dynamic Compiler Runner Discovery (`/api/v1/attributions`)**:
  - Discovers new compiler runners and language aliases dynamically deployed on Edge Playground without requiring app updates.
  - Caches upstream attributions locally in DataStore preferences with bundled static offline fallbacks.
- **Upstream Community Runner Attributions**:
  - Dedicated attribution cards in `PlaygroundSettingsScreen` giving credit and transparency for upstream compiler runners:
    - **Kotlin**: JetBrains Kotlin Playground (`play.kotlinlang.org`, Apache-2.0).
    - **Rust**: Rust Playground (`play.rust-lang.org`, MIT / Apache-2.0).
    - **Go**: The Go Playground (`go.dev/play`, BSD-3-Clause).
    - **Python**: Compiler Explorer (`godbolt.org`, BSD-2-Clause).
    - **TypeScript**: TypeScript Playground (`typescriptlang.org/play`, Apache-2.0).
    - **Java & Swift**: Codapi (`codapi.org`, Apache-2.0).
  - External link actions ("Website" and "Source") allowing users to inspect the upstream maintainers and source code repositories.

---

## 11. Architecture & Reliability Safeguards

- **Strict 19-Module Decoupling**:
  - Features depend only on `:core:*`. Feature-to-feature dependencies are strictly forbidden and guarded by `./gradlew checkModuleBoundaries`.
  - Dedicated `:benchmark` module isolated via `com.android.test` to measure real-world performance without bloating release APKs.
  - Circuit `Screen` navigation keys isolated in `:core:screens`.
- **Metro Compile-Time DI**:
  - Fast, pure Kotlin FIR compiler plugin dependency injection without runtime reflection.
- **Baseline Profiles & Profile-Guided Optimization (`:benchmark`, `:app`)**:
  - Automatically captures critical user journeys (cold start, feed scrolling, tab navigation) into `baseline-prof.txt` with `androidx.benchmark` 1.5.0 and `androidx.profileinstaller`.
  - ART ahead-of-time (AOT) pre-compilation delivers **30-40% faster cold starts** and smooth 120Hz frame rates from the first user launch.
- **Ambient Appearance Propagation (`LocalAppearanceSettings`)**:
  - Root-level ambient fallback ensures every code block, editor, and streaming surface seamlessly reflects user preferences.
- **Resilient Degraded Mode (Decision D13)**:
  - Error-safe syntax engine: if the WebView or JavaScript parser throws or is unavailable, code cleanly falls back to styled monospace text with user feedback rather than crashing the UI.
- **Full Edge-to-Edge Support**:
  - Adaptive `NavigationSuiteScaffold` supporting phones, foldables, and tablets with IME inset handling.
