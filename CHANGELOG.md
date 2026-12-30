# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [0.30.1] - 2026-12-29

### Changed
- **Compact Snippet Card Layout (`:core:designsystem`, `:feature:snippet-list`)**:
  - Moved the language indicator (color dot + uppercase label), source badge (`AI`), and `Recent` badge into the metadata line below the title so titles align on a crisp vertical axis and get full card width without premature truncation.
  - Increased the bookmark `IconButton` touch target from `28.dp` to `48.dp` to meet Material 3 accessibility guidelines.

## [0.30.0] - 2026-12-29

### Changed
- **Full-Screen AI Provider Configuration (`:core:screens`, `:feature:settings`)**:
  - Added dedicated `AiProviderConfigScreen` drill-down screen with provider-specific overview, API key / endpoint setup, model discovery, connection validation, and explicit **Use Provider** activation CTA.
  - Updated `AiTutorSettingsUi` provider cards to display status badges (`ACTIVE`, `READY`, `NEEDS SETUP`) and trailing chevrons instead of rendering configuration forms far below the fold.
  - Polished `ByokConfigCard` and `AiTutorSettingsUi` copy: removed duplicate `"OpenRouter API Key"` heading, added helper text explaining why **Discover Supported Models** requires an API key, replaced `"DataStore"` / `"SQLite"` jargon with plain local-storage wording, and tightened trailing clear/`Show` controls inside the API key field.
  - Stored AI provider API keys per provider (`CHAT_API_KEY_OPENROUTER`, `CHAT_API_KEY_OPENCODE`, `CHAT_API_KEY_CUSTOM`) in `SecureCredentialStore` with automatic migration from the legacy single `CHAT_API_KEY`, so each provider independently reports `READY` vs. `NEEDS SETUP`.

### Fixed
- **Showcase Layout Wrapping & Clipping (`:feature:showcase`)**:
  - Switched the Showcase section tabs from fixed `PrimaryTabRow` to `PrimaryScrollableTabRow` with single-line tab text (`maxLines = 1`, `softWrap = false`, `overflow = TextOverflow.Ellipsis`) so labels like **Languages** and **Streaming** no longer wrap mid-word on narrower screens or larger font scales.
  - Added `Modifier.weight(1f)` and single-line ellipsis on the `dev.hossain:compose-highlight` header text and `maxLines = 1` / `softWrap = false` on the version badge in `ShowcaseHeroCard` so the version pill is never crushed or clipped.
  - Replaced the horizontally scrolling feature badge `Row` in `ShowcaseHeroCard` with a `FlowRow` so badges wrap cleanly instead of clipping at the right edge.

## [0.29.0] - 2026-12-23

### Added
- **Export Line Range & Focus Highlighting (`:core:export`)**:
  - Added optional `lineRange` and `highlightedLines` support to `ExportConfig` and `ExportableSnippetCard`, passing `LineConfig` to `CodeBlock` and calculating natural export width from the cropped lines.
  - Added a **Focus Lines** chip in `SnippetExportBottomSheet` (shown for multi-line snippets) with Start/End line range inputs and Highlight lines expression parsing (e.g. `3, 5-7`).
- **Playground Compiler Error Line Highlighting**:
  - Added `PlaygroundDiagnosticParser` in `:core:model` to extract 1-indexed source line numbers from Kotlin, Java, Rust, Go, Python, TypeScript, and Swift compiler/runtime diagnostics.
  - Wired `LineConfig.highlighted(..., decoration = LineDecoration.Error)` into `SnippetDetailUi` so failing lines are highlighted directly in the snippet code block after a Playground compilation error.
  - Added `showcase_lines_dark` Roborazzi screenshot baseline for the **Lines** Showcase tab.
- **Lines & Diff Showcase Tab (`compose-highlight 0.42.0`)**:
  - Exposed `lineConfig: LineConfig` and `gutterContent: (@Composable (GutterLineInfo) -> Unit)?` on `CodeBlock` and `StreamingCodeBlock` in `:core:highlight`.
  - Added a **Lines** tab (`LineHighlightSection`) in Showcase demonstrating `lineRange` windowing (with interactive crop toggle), `startLine` offset with `LineDecoration.Added` / `LineDecoration.Removed`, custom `gutterContent` diff markers (`+`/`-`), and diagnostic markers (`Error` / `Warning`) with accessibility semantics.
  - Updated API Recipes sheet documentation for `lineConfig` and `gutterContent`.

### Changed
- **Updated Dependencies to Latest Stable Versions**:
  - Upgraded `composeHighlight` to `0.42.0`, `activityCompose` to `1.13.1`, `coreKtx` to `1.20.0`, `ksp` to `2.3.16`, `kotlinter` to `6.0.0` (ktlint `2.0.0`), `roborazzi` to `1.83.0`, and Gradle Wrapper to `9.9.4`.
  - Migrated `CodeBlock`, `StreamingCodeBlock`, and showcase API recipes from removed `showLineNumbers` / `CodeBlockStyle.lineNumberWidth` APIs to `CodeBlockStyle.lineNumbers: LineNumberStyle?`.

### Fixed
- **CI Lint Failure in `:core:data`**:
  - Suppressed `MissingPermission` lint on `checkSystemNetworkOnline()` in `PlaygroundRepositoryImpl` to align static analysis with the repository's `INTERNET`-only permission policy and existing `SecurityException` fail-open guard ([#183](https://github.com/hossain-khan/android-hi-light/pull/183)).

## [0.28.0] - 2026-12-16

### Added
- **Background AI Title & Tag Generation for Chat-Saved Snippets ([#173](https://github.com/hossain-khan/android-hi-light/issues/173))**:
  - Added `EnrichSnippetMetadataWorker` (`WorkManager` + Metro `@WorkerKey`) and `SnippetMetadataEnricher` to automatically generate a concise descriptive title and topic tags in the background when saving code blocks from AI Chat.
  - Strictly scoped to the included free Cloudflare Workers AI provider (`ChatProvider.CLOUDFLARE_DEMO`) so non-Cloudflare / BYOK API tokens are never spent on background metadata generation.
  - Added an **Auto-title & tag saved snippets** toggle (ON by default) in `AiTutorSettingsUi`, backed by `ChatSettings.autoTitleAndTagging` in DataStore, plus user-edit safety guards so manual renames are preserved.
- **Run in Playground & Open in Editor on AI Chat Code Blocks ([#167](https://github.com/hossain-khan/android-hi-light/issues/167))**:
  - Wired **Open in Editor** (`Icons.Default.Edit`) and **Run** (`play_arrow_24dp`) actions into `StreamingMarkdown` code blocks in AI Chat.
  - Gated the **Run** action strictly on `PlaygroundSettings.isEnabled`, supported Playground languages (`PlaygroundLanguage` / `PlaygroundAttributions`), and completed streaming.
  - Added `PlaygroundRunnabilityChecker` in `:core:model` to detect missing `main()` entry points in compiled languages (`Kotlin`, `Rust`, `Go`, `Java`) and present a helpful dialog with **Make runnable with AI**, **Open in Editor**, and **Run anyway** actions.
  - Extended `PlaygroundOutputBottomSheet` with **Fix with AI** and **Open in Editor** recovery actions on compilation errors.
- **Share AI Thread as Markdown & Clear Chat History ([#166](https://github.com/hossain-khan/android-hi-light/issues/166))**:
  - Added `formatThreadAsMarkdown(...)` in `:core:model` and a **Share as Markdown** action in the Chat Thread Options menu (`⋮`) to export conversations via Android's native share sheet.
  - Added `deleteUnpinnedThreads()` in `ChatDao` / `ChatRepository` and **Clear Chat History** controls (with **Clear Unpinned** vs. **Clear All** confirmation dialog) in `AiTutorSettingsUi`.
- **"Ask AI" Entry Point from Snippets & Gists ([#165](https://github.com/hossain-khan/android-hi-light/issues/165))**:
  - Added 1-tap **Ask AI** actions in Snippet Detail, Snippet Editor, and Gist Detail (active file tab) that launch AI Chat with the code, language, and title pre-attached.
  - Added `AttachedCodeContextCard` (with collapsible code preview and dismiss button) and 1-tap contextual quick actions (*Explain this code*, *Find bugs & edge cases*, *Optimize & refactor*, *Write unit tests*) that create persisted Room threads automatically.
- **Persistent AI Chat History & Multiple Threads ([#163](https://github.com/hossain-khan/android-hi-light/issues/163))**:
  - Upgraded `HiLightDatabase` to version 3 with `MIGRATION_2_3`, `chat_threads` and `chat_messages` tables (cascade delete), and `ChatDao`.
  - Added automatic persistence of AI conversations with hybrid in-memory streaming overlay (preserving partial output on stop/error), lazy thread creation, auto-derived thread titles, 20-message LLM context windowing, and deterministic 50-thread pruning for unpinned conversations.
  - Added adaptive Conversation History UI: Material 3 `ModalBottomSheet` on compact/medium screens and a permanent left sidebar on expanded tablets/foldables, with search, time-grouped sections (Pinned, Today, Previous 7 Days, Older), Pin/Unpin, Rename, Delete, and non-destructive back handling.

### Changed
- **Revamp Google Play Store Screenshots & Feature Graphics**:
  - Captured fresh `v0.27.0` screenshots on `Pixel_10_Pro_XL` and `Pixel_Tablet` in both Light Mode and Dark Mode (`project-resources/screenshots/`).
  - Added reproducible Play Store asset generator (`scripts/play-store/generate_listing_assets.py`) with `config.v0.27.0.json` and `config.v0.27.0-dark.json`.
  - Generated framed Phone (`1080x1920`), 10-inch Tablet (`1920x1200`), all 4 Feature Graphic (`1024x500`) variants, and GitHub README hero banners (`1800x600`).
  - Updated `project-resources/google-play/listing/store-listing.txt` target version to `0.27.0 (versionCode 33)`.
- **Prepare Repository for Open-Source Release ([#156](https://github.com/hossain-khan/android-hi-light/pull/156))**:
  - Added `CONTRIBUTING.md` and linked it from `README.md`.
  - Restricted `issue_comment` triggers in `.github/workflows/robin.yml` to repository maintainers and collaborators on pull requests.
  - Removed the unused `SERVICE_API_KEY` template `buildConfigField` from `app/build.gradle.kts` and updated developer documentation.
- **Updated Dependencies to Latest Stable Versions ([#155](https://github.com/hossain-khan/android-hi-light/pull/155))**:
  - Upgraded `agp` to `9.5.3`, `kotlin` to `2.5.0`, `ksp` to `2.3.15`, `composeBom` to `2026.12.00`, `ui-text-google-fonts` to `1.13.1`, `circuit` to `0.40.0`, `metro` to `1.6.1`, `roborazzi` to `1.81.0`, and `kotlinter` to `5.7.1`.
  - Resolved Kotlin 2.5.0 unused return value warnings in `PlaygroundOutputBottomSheet`, `GistRepositoryImpl`, and `PlaygroundSettingsUi`.

### Fixed
- **Consistent Run Icon Across Snippet Screens**:
  - Standardized the Run action icon across `SnippetEditorUi` and `SnippetDetailUi` to `play_arrow_24dp` (matching AI Chat code blocks) instead of `slideshow_24dp`.

## [0.27.0] - 2026-11-22

### Changed
- **Adopted Jetpack Compose 1.13.0 (`compose-bom:2026.11.01`) & `compileSdk 37.1` ([#152](https://github.com/hossain-khan/android-hi-light/pull/152))**:
  - Configured `compileSdk 37.1` in `build-logic` and `benchmark`, and upgraded `composeBom` and `ui-text-google-fonts` to `2026.11.01` / `1.13.0`.
  - Added adaptive `LazyLayoutCacheWindow` preloading (`HiLightComposeDefaults.DefaultListCacheWindow`) to `LazyColumn` and `LazyVerticalGrid` in AI Chat, Snippet List, Gist List, Language Picker, and AI Model Selection sheets.
  - Added hardware-accelerated background blur (`HiLightComposeDefaults.DefaultDialogProperties`, `blurBehindRadius = 12.dp`) to modal confirmation and disclaimer dialogs.
  - Migrated password and API key inputs in `GitHubAuthUi` and `ByokConfigCard` from deprecated `VisualTransformation` `OutlinedTextField`s to state-based `OutlinedSecureTextField`.
  - Replaced lightweight `derivedStateOf` threshold checks in `SnippetDetailUi` and `MainActivity` with `computedStateOf`.

## [0.26.3] - 2026-11-20

### Fixed
- **Increased Gradle Daemon Max Heap Size ([#146](https://github.com/hossain-khan/android-hi-light/pull/146))**:
  - Upgraded `-Xmx` in `gradle.properties` from `2048m` to `4096m` with G1 Garbage Collector enabled (`-XX:+UseG1GC`) to resolve `java.lang.OutOfMemoryError: Java heap space` during memory-intensive Gradle compilation and dex merging tasks.

### Changed
- **Updated Library Dependencies ([#149](https://github.com/hossain-khan/android-hi-light/pull/149))**:
  - Upgraded `material3` to `1.5.0`, `metro` to `1.6.0`, `ksp` to `2.3.14`, `kotlinx-serialization-json` to `1.13.0`, `lifecycle-runtime-ktx` to `2.11.1`, `roborazzi` to `1.79.0`, and `robolectric` to `4.18.1`.
- **Upgraded Metro Dependency Injection to 1.5.2 ([#145](https://github.com/hossain-khan/android-hi-light/pull/145))**:
  - Upgraded `dev.zacsweers.metro` from `1.4.5` to `1.5.2`.
  - Enabled compile-time hidden dependency checking (`metro.hiddenDependencies.checkOnCompile = true`) across application compilations.
  - Leveraged Metro 1.5.x optimizations including package-private JVM generated graph fields, direct static invocations for companion providers, and in-place multibinding construction.

### Refactored
- **Replaced Fully Qualified Class Names with Imports ([#148](https://github.com/hossain-khan/android-hi-light/pull/148))**:
  - Replaced inline fully qualified class names with explicit imports across 27 Kotlin files and formatted all Kotlin sources with Kotlinter.
- **Metro DI Best Practices and Graph Cleanup ([#144](https://github.com/hossain-khan/android-hi-light/pull/144))**:
  - Dropped redundant `@Inject` annotations on `@ContributesBinding` classes (`GistRepositoryImpl` and `PlaygroundRepositoryImpl`) adhering to Metro's implicit constructor injection convention.
  - Removed redundant `@SingleIn(AppScope::class)` on `AppGraph` as `@DependencyGraph(scope = ...)` acts as implicit `@SingleIn`.
  - Switched `AppGraph.workerFactory` accessor return type from concrete `AppWorkerFactory` to `WorkerFactory` interface, matching `@ContributesBinding` registration.
  - Removed unused legacy template file `NetworkMonitor.kt`, resulting in zero unreferenced bindings in the compiled Metro graph.

### Added
- **Plain Compose UI Interaction Tests ([#143](https://github.com/hossain-khan/android-hi-light/pull/143))**:
  - Added `SnippetListUiTest` verifying empty states, snippet selection, and create FAB callback dispatching.
  - Added `SnippetDetailUiTest` verifying edit FAB, run code action, notebook bookmark, and delete confirmation dialog flows.
  - Added `ShowcaseUiTest` verifying section tab transitions, API recipes bottom sheet trigger, and back navigation.
  - Added `GistListUiTest` verifying unauthenticated token setup prompts, authenticated gist selection, and create gist FAB interactions.

## [0.26.2] - 2026-11-08

### Changed
- **Playground UI Refinements and Settings Navigation Cards ([#141](https://github.com/hossain-khan/android-hi-light/pull/141))**:
  - Configured `PlaygroundOutputBottomSheet` with `rememberBottomSheetState(initialValue = SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded))` so code execution output bottom sheet opens directly to full height without pausing at half-expanded.
  - Simplified playground bottom sheet re-run action button label from "Re-run (Fresh)" to "Re-run".
  - Updated code playground run action icon from play arrow to slideshow icon in snippet detail header, snippet editor, and playground disclaimer dialog for visual consistency with other action icons.
  - Increased subtitle line limit to 2 lines (`maxLines = 2`) for AI Tutor, GitHub Gist, and Playground navigation cards in Settings to avoid text clipping.

### Fixed
- **Streaming Code Block Notice Dismissal Animation ([#134](https://github.com/hossain-khan/android-hi-light/pull/134))**:
  - Added vertical expand and shrink transitions (`expandVertically()` and `shrinkVertically()`) to the degraded syntax notice `AnimatedVisibility` in `StreamingCodeBlock`, aligning with `CodeBlock` and eliminating layout snapping upon dismissal.
- **AI Tutor Settings Provider Configuration Crossfade ([#135](https://github.com/hossain-khan/android-hi-light/pull/135))**:
  - Replaced un-animated branch swapping inside `animateContentSize` with `Crossfade` when toggling between AI provider configuration cards in `AiTutorSettingsUi`.
  - Rendered provider cards strictly from the content lambda target (`provider ->`).
  - Removed unused `AnimatedVisibility` import.
- **Snippet Editor Inline Tag Creator Animation ([#136](https://github.com/hossain-khan/android-hi-light/pull/136))**:
  - Animated inline tag input row appearance and dismissal in `SnippetEditorUi` with `AnimatedVisibility(enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically())`.
- **Showcase Ambient Radial Glow Color Transition ([#137](https://github.com/hossain-khan/android-hi-light/pull/137))**:
  - Smoothly animated ambient radial scrim background glow color using `animateColorAsState` in `ShowcaseContent` to transition seamlessly in sync with the 220ms directional section tab slide.
- **Playground Bottom Sheet Loading vs Output Crossfade ([#138](https://github.com/hossain-khan/android-hi-light/pull/138))**:
  - Replaced abrupt loading-to-results tree swapping with `Crossfade(targetState = isLoading)` in `PlaygroundOutputBottomSheet`.
- **GitHub Gist Search, List, and Detail Screen Motion ([#139](https://github.com/hossain-khan/android-hi-light/pull/139))**:
  - Added `AnimatedVisibility(enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically())` to search bar in `GistListUi`.
  - Added modern `Modifier.animateItem()` to gist list cards in `LazyColumn` for fluid reordering, insertion, and deletion animations.
  - Added `Crossfade(targetState = activeFile)` when toggling file tabs in multi-file gists in `GistDetailUi`.
- **Snippet Editor State and Draft Preservation ([#125](https://github.com/hossain-khan/android-hi-light/pull/125))**:
  - Saved snippet editor title, code, language, and tag drafts across device rotation and activity recreation using `rememberSaveable`.
  - Guarded initial snippet load in `SnippetEditorPresenter` to prevent database loads from overwriting active user drafts.
  - Preserved language picker sheet and discard confirmation dialog visibility across configuration changes using `rememberSaveable`.
- **Chat State and Prompt Input Preservation ([#126](https://github.com/hossain-khan/android-hi-light/pull/126))**:
  - Saved prompt input text and selected language across device rotation using `rememberSaveable` in `ChatPresenter`.
- **GitHub Gist State and Draft Preservation ([#128](https://github.com/hossain-khan/android-hi-light/pull/128))**:
  - Preserved multi-file gist editor drafts, description, and visibility flags across configuration changes with `rememberSaveable`, making `EditableGistFile` serializable.
  - Guarded remote gist re-fetching to prevent overwriting local user modifications on rotation.
  - Preserved GitHub Personal Access Token input and token visibility in `GitHubAuthPresenter`.
  - Preserved gist filter tabs, search queries, active search state, and detail file selection indices across configuration changes.
- **Code Block Exception Reset and State Keying ([#129](https://github.com/hossain-khan/android-hi-light/pull/129))**:
  - Keyed exception state, degraded notice dismissal, and retry count on `code` and `language` in `CodeBlock` so error states reset when content or language changes.
  - Keyed exception state and notice dismissal on `language` in `StreamingCodeBlock`.
- **Design System Scroll Extensions and Sheet Preservation ([#130](https://github.com/hossain-khan/android-hi-light/pull/130))**:
  - Keyed `produceState` to scroll state instances in `LazyGridState.isScrollingUp()`, `LazyListState.isScrollingUp()`, and `ScrollState.isScrollingUp()`.
  - Preserved search query text in `LanguagePickerSheet` across configuration changes using `rememberSaveable`.
- **Snippet Detail Dialog and Sheet Preservation ([#131](https://github.com/hossain-khan/android-hi-light/pull/131))**:
  - Preserved delete confirmation dialog and playground output sheet visibility in `SnippetDetailPresenter` across rotation with `rememberSaveable`.
  - Preserved export sheet and overflow menu state in `SnippetDetailUi` using `rememberSaveable`.
- **Snippet List Search and Filter Preservation ([#132](https://github.com/hossain-khan/android-hi-light/pull/132))**:
  - Preserved search query text, search bar active state, and filter selections (tab filter, language, tag) across device rotation using `rememberSaveable`.
- **Settings State and Lifecycle Preservation ([#124](https://github.com/hossain-khan/android-hi-light/pull/124))**:
  - Saved open-source license expansion state across lazy column item recycling and configuration changes using `rememberSaveable` in `OssLicensesUi`.
  - Saved playground disclaimer dialog visibility and AI model picker bottom sheet visibility across configuration changes using `rememberSaveable`.
  - Preserved model filter chips and search queries in `ModelSelectionBottomSheet` across process recreation using `rememberSaveable`.
  - Properly keyed theme resolution in `SettingsUi` with `remember(activeThemeId, isDark)` to react accurately to theme mode changes.
  - Keyed API key visibility and advanced options toggles in `ByokConfigCard` by provider name to reset properly when switching AI providers.

### Changed
- **Showcase Composable API Recipes Synchronization**:
  - Synchronized public composable recipes and parameter references in `:feature:showcase` (`ComposableApiRecipe`) with the latest `compose-highlight` library source.
  - Corrected `SyntaxHighlightedTextEditor` default debounce time from `500 ms` to `150 ms` (`SyntaxHighlightedTextEditorDefaults.DEBOUNCE_MS`).
  - Added missing key parameters to recipes: `escapeKeyClearsFocus`, `verticalScrollState`, and `contentPadding` for `SyntaxHighlightedTextEditor`; `style` and `placeholder` for `SyntaxHighlightedCode`; and `style` and `onCopyClick` for `StreamingSyntaxHighlightedCode`.
  - Updated Compose usage sample snippet for `SyntaxHighlightedTextEditor` with standard `contentPadding`.

### Documentation
- **Comprehensive Documentation Sync**:
  - Updated `README.md`, `project-resources/docs/FEATURES.md`, and Google Play listing documentation to catalog the Multi-Language Code Playground, execution bottom sheet, privacy onboarding, and upstream runner attributions.
  - Replaced remaining typographic en-dashes (`–`) with standard hyphens (`-`) across `README.md`, `RELEASE.md`, `DESIGN_GUIDELINES.md`, and `FEATURES.md`.
  - Updated `RELEASE.md` to document the dedicated release branch and PR workflow.
  - Updated Google Play Data Safety, Privacy Policy, and Screenshot Storyboard guides with opt-in cloud code execution details.
  - Fixed workflow links in `keystore/README.md`.

## [0.26.1] - 2026-11-07

### Fixed
- **Settings Code Playground Navigation Card Layout**:
  - Renamed settings navigation card title from "Code Execution (Playground)" to "Code Playground" under the "Code Execution" section header.
  - Constrained card title width with single-line truncation and prevented badge text from wrapping across lines (`DISABL`/`ED`), ensuring the status badge remains fully visible on all screen sizes and display scales.
- **Upstream Runner Attribution Card Maintainer Layout**:
  - Placed maintainer information on its own line and moved "Website" and "Source" action buttons to a dedicated bottom row aligned to the end, preventing maintainer text from being squeezed horizontally on narrow screens.

## [0.26.0] - 2026-11-07

### Added
- **Java and Swift Playground Execution & Static Fallback Attributions**:
  - Added built-in runner support and static bundled fallback attributions for Java and Swift powered by Codapi.
  - Updated Playground disclaimer and settings guidance to list Java and Swift among supported execution languages.
- **Dynamic Language Discovery & Privacy Caching ([#115](https://github.com/hossain-khan/android-hi-light/issues/115))**:
  - Automatically discover new language runners and aliases deployed on Edge Playground via `/api/v1/attributions` without requiring app updates.
  - Dynamically enable Run action and display upstream attributions for newly supported languages.
  - Enforced strict privacy gating: zero network requests are made when Code Execution is turned off in Settings.
  - Persisted discovered language runner metadata locally in DataStore preferences with bundled static offline fallbacks.
- **Opt-in Code Execution & FTUE Disclaimer ([#112](https://github.com/hossain-khan/android-hi-light/issues/112))**:
  - Added dedicated Code Execution preferences screen (`PlaygroundSettingsScreen`) with remote execution toggle, disabled by default.
  - Added First-Time User Experience (FTUE) disclaimer dialog (`PlaygroundDisclaimerDialog`) explaining that source code is sent over secure HTTPS to external community compiler runners and not executed locally.
  - Added Code Execution settings navigation entry card in the main settings screen with reactive status badge (`ENABLED` / `DISABLED`).
  - Added upstream service attribution cards for Kotlin, Rust, Go, Python, and TypeScript detailing upstream service names, maintainers, open-source licenses, attribution notices, and external links ("Website", "Source").
  - Added upstream runner attribution footer and website link to the code execution output bottom sheet (`PlaygroundOutputBottomSheet`).
  - Added dynamic upstream attributions API endpoint integration (`/api/v1/attributions`) with bundled static offline fallbacks.

### Changed
- **Friendly Code Execution Disclaimer & Onboarding**:
  - Replaced high-alert warning styling and lockdown messaging in `PlaygroundDisclaimerDialog` with a friendly "Good to know" informative callout, feature play icon, and concise "Enable" action.
  - Updated the Code Execution privacy card in Settings to use a clean cloud execution explanation with primary theme styling.
- **Hidden Code Execution Actions when Disabled ([#112](https://github.com/hossain-khan/android-hi-light/issues/112))**:
  - Completely hid the Run action from the snippet detail view and snippet editor top app bar when Code Execution is disabled in Settings.
  - Guarded code execution repository layer (`PlaygroundRepository.executeCode`) to prevent execution requests when opted out.

## [0.25.0] - 2026-11-06

### Added
- **Multi-Language Code Execution via Edge Code Playground ([#100](https://github.com/hossain-khan/android-hi-light/issues/100))**:
  - Integrated remote execution support for Kotlin, Go, Python, Rust, and TypeScript snippets backed by Edge Code Playground.
  - Added run action in snippet detail view and snippet editor top app bar when viewing or editing supported languages.
  - Added terminal-styled `PlaygroundOutputBottomSheet` displaying stdout, diagnostic/compilation errors, compiler version, execution duration, and edge cache hit indicator (`⚡ Cached`).
  - Added optional Bearer token authentication via `local.properties` (`PLAYGROUND_AUTH_TOKEN`) and secure hardware-encrypted keystore credential storage (`PLAYGROUND_TOKEN`).

### Fixed
- **Keyboard Arrow Navigation in Code Editor ([#102](https://github.com/hossain-khan/android-hi-light/issues/102))**:
  - Upgraded `dev.hossain:compose-highlight` to `0.41.1`, resolving keyboard-based vertical arrow navigation escaping the code editor into adjacent UI elements.
- **System Bar Icons Contrast on Theme Override ([#107](https://github.com/hossain-khan/android-hi-light/issues/107))**:
  - Dynamically updated edge-to-edge system bar styles when overriding theme mode between light and dark, keeping status bar icons (time, battery, wifi) and navigation bar handles visible against contrasting backgrounds.
- **Playground Output Sheet Copy Feedback and Test Coverage**:
  - Replaced bookmark icon on copy button with checkmark icon and auto-reset copied state when new execution completes.
  - Expanded unit test coverage in `PlaygroundRepositoryTest` for rate limiting, timeouts, unauthorized requests, network failures, HTTP errors, and coroutine cancellation.

### Changed
- **Dependencies Upgrade**:
  - Upgraded Android Gradle Plugin to `9.5.1`, Compose Material3 to `1.5.0-rc01`, KSP to `2.3.13`, and AndroidX UI Automator to `2.4.1`.
- **Generic Code Execution Status Messaging**:
  - Replaced infrastructure-specific loading text ("Running on Cloudflare Edge...") with generic status messaging ("Running code...") in `PlaygroundOutputBottomSheet`.
- **Offline Code Execution Feedback**:
  - Surfaced an immediate snackbar notification when tapping Run while offline, avoiding launching a bottom sheet for connectivity failures.

### Removed
- **Language Auto-Detection and Editor Suggestion Chip ([#103](https://github.com/hossain-khan/android-hi-light/issues/103))**:
  - Removed auto-detected language suggestion chip from snippet editor to eliminate false positives while writing or editing code.
  - Disabled automatic background language detection and database updates when opening snippets in detail view.

## [0.24.0] - 2026-11-01

### Added
- **Visual Syntax Theme Selector with Color Dots**:
  - Redesigned the syntax theme picker in Settings (`SettingsUi`) into custom horizontal theme cards featuring the theme's background color and an embedded `ThemePalettePreview` pill displaying 4 circular syntax highlight color indicators (default text, keyword, string, and comment colors).
  - Added reusable `ThemePalettePreview` and `ThemeColorDot` composables to `:core:highlight:ui` with full dark and light mode previews and unit tests.

### Fixed
- **App Startup ClassCastException in ComposeAppComponentFactory**:
  - Safely verified `Application` instance type using `if (app is HilightApp)` in `ComposeAppComponentFactory.instantiateApplicationCompat`, preventing `ClassCastException` when Android instantiates the default `android.app.Application` during restricted backup mode (full backup or restore).
  - Defaulted `activityProviders` to an empty map with warning logging when `HilightApp` is not instantiated, preventing uninitialized property access while leaving Activity dependency injection safely scoped to `HilightApp` processes.

## [0.23.2] - 2026-10-24

### Added
- **Snippet Editor Detected Language Suggestion**:
  - Added an interactive auto-detected language suggestion chip above the code editor (`Detected: <Language>`), giving users visual feedback and single-tap application of detected languages while typing or pasting code without silently overriding language choices. Features debounced background evaluation and responsive chip layout.

### Changed
- **Empty State FAB Clearance**:
  - Hid the redundant Extended FAB when the first-launch empty state is visible with no active filters, avoiding collision with the bottom quick action card ("Ask AI Assistant") and focusing on the primary action cards.
- **Snippet Detail Action Hierarchy**:
  - Removed duplicate Edit icon button from the code card utility header in snippet detail view, keeping the header focused on copy and share utilities while the bottom Extended FAB serves as the single primary edit action.
- **AI Chat Top App Bar Visual Separation**:
  - Added a subtle bottom divider (`HorizontalDivider`) and configured `scrolledContainerColor` on the pinned top app bar in AI Chat, creating clean visual separation when conversation messages scroll behind the bar.

## [0.23.1] - 2026-10-24

### Changed
- **Code Block Action Bar Standardization**:
  - Standardized action button dimensions (32.dp container, 20.dp icon) across Save, Share/Export, Edit, and Copy actions in both the snippet detail view (`SnippetDetailUi`) and AI chat streaming code blocks (`StreamingMarkdown`).
  - Replaced default copy button with consistent IconButton using vector asset `content_copy_24dp`.

## [0.23.0] - 2026-10-24

### Added
- **Saved and Recents Filter Chips**:
  - Added top-level filter chips (`All`, `Saved`, and `Recents`) to the snippet list filter bar alongside language and tag filters, allowing quick filtering to only permanent notebook snippets or transient recent items.
- **Tappable Recent Badge with Contextual Info**:
  - Made the "Recent" badge on snippet cards (`SnippetCard`, `SnippetCompactCard`) and snippet detail screen (`SnippetDetailUi`) interactive, displaying an informative snackbar explaining that recents auto-clear after 50 items and can be bookmarked to preserve permanently.

### Changed
- **Snippet Save & Bookmark UX**:
  - Replaced heart icons with bookmark icons across snippet cards (`SnippetCard`, `SnippetCompactCard`) and snippet detail screen (`SnippetDetailUi`) to clearly distinguish saving to the permanent notebook from "favoriting".
  - Updated accessible content descriptions to "Saved in notebook" and "Save to notebook (keep permanently)".
  - Added snackbar feedback with explanatory messaging ("Snippet saved to notebook" vs "Moved to Recents (auto-clears after 50 items)") and an "Undo" action when moving items to recents.

## [0.22.0] - 2026-10-24

### Added
- **Robin AI Code Review Workflow**:
  - Added `.github/workflows/robin.yml` integrating [Robin](https://github.com/antongulin/robin) code reviews for pull requests powered by OpenRouter and `deepseek/deepseek-v4.1-flash`.
  - Added `.github/code-reviewer.md` defining project-specific review instructions (architecture boundaries, security/permissions policy, package namespaces, Circuit UDF, Metro DI, error handling, UI styling, and no-em-dash typography policy).
- **Typography Rule in AGENTS.md**:
  - Added repository guideline strictly disallowing em-dash (`—`) in favor of regular dash (`-`) across all code, comments, documentation, release notes, commit messages, and UI strings.

### Changed
- **Dependency Updates**:
  - Upgraded `compose-highlight` to `0.40.0`, handling new `EngineDestroyed` and `RendererGone` exception types in `:core:highlight`.
  - Upgraded Material3 to `1.5.0-beta02`, opting into `ExperimentalLayoutApi` for IME insets in `MainActivity`.
  - Upgraded Kotlin to `2.4.21`, OkHttp to `5.5.1`, Kotlinx Serialization to `1.12.0`, Metro to `1.4.5`, DataStore to `1.3.0`, Kover to `0.9.11`, Roborazzi to `1.77.0`, AndroidX WebKit to `1.18.0`, and markdown-renderer to `0.46.0`.
- **Robin Agent Mode & Review Timeout Configuration**:
  - Enabled Agent Mode (`agent-mode: auto`) in `.github/workflows/robin.yml` allowing Robin to conduct multi-turn investigations with repository context (reading files, function callers, and definitions).
  - Explicitly configured `llm-timeout-ms: "600000"` (10 minutes) for LLM API calls.
- **Repository-Wide Em-Dash Cleanup**:
  - Replaced all existing em-dashes (`—` and `&mdash;`) with standard hyphens (`-`) across workflow configs, documentation, specifications, release notes, and UI strings.

### Security
- **Pinned Robin Workflow to Immutable Commit SHA**:
  - Pinned `antongulin/robin` reusable workflow in `.github/workflows/robin.yml` to immutable commit SHA `f97948f909c068017298de5e4b0b839ede5003dc` (`v2.9.0`) for supply-chain security.

## [0.21.1] - 2026-09-27

### Changed
- **Streamlined AI Chat Code Block Actions**:
  - Removed the inline Edit ("Open in Editor") action button from AI chat code blocks in `StreamingMarkdown` and `ChatMessageComponents`. Users can save code blocks directly to their notebook via `+` and modify them later in the editor, decluttering the code block header.
- **Removed Duplicate Share Action in Snippet Detail**:
  - Removed the duplicate Share icon from the `SnippetDetailUi` TopAppBar now that code export/sharing is directly accessible within the code block's contextual header action bar.
- **Updated Showcase API Recipe Snippets**:
  - Updated the `SyntaxHighlightedCode` sample snippet in `ComposableApiRecipe.kt` to demonstrate the new `actions = { onCopy -> SyntaxHighlightedCodeDefaults.CopyButton(onClick = onCopy) }` slot API from Compose Highlight 0.39.0.

## [0.21.0] - 2026-09-27

### Changed
- **Compose Highlight 0.39.0 Upgrade**:
  - Upgraded `dev.hossain:compose-highlight` dependency from `0.38.0` to `0.39.0`.
  - Migrated `SyntaxHighlightedCode` and `StreamingSyntaxHighlightedCode` integrations in `:core:highlight` (`CodeBlock`, `StreamingCodeBlock`) from the removed `copyButton` slot to the new `actions` slot (`RowScope.(onCopy: () -> Unit) -> Unit`).
  - Updated showcase API recipes and parameter dictionaries in `:feature:showcase` (`ComposableApiRecipe`) to document the new `actions` and `header` slots.
  - Refreshed Roborazzi screenshot baselines across `:feature:showcase` reflecting library version 0.39.0 and updated API parameters.
- **Code Block UX Enhancements via Compose Highlight 0.39.0 Slots**:
  - **`:core:highlight`**: Exposed `actions` and `header` slots on `CodeBlock` and `StreamingCodeBlock`, enabling fine-grained and coarse-grained header customization while maintaining standard degraded mode fallbacks.
  - **`:feature:snippet-detail`**: Added contextual action buttons (Share/Export image, Edit snippet, and Copy) directly to the code block's header bar in `SnippetDetailUi`.
  - **`:feature:gist`**: Replaced the separate file header row and duplicate language badges in `GistDetailUi` with a unified IDE-style file header inside `CodeBlock`, displaying the filename, language chip, and quick copy action.
  - **`:feature:chat`**: Embedded Save to Notebook, Edit, Export, and Copy actions directly into code block headers in `StreamingMarkdown`, eliminating disconnected footer rows in AI chat bubbles and enabling saving for prose-embedded code blocks.

## [0.20.0] - 2026-09-25

### Changed
- **Modularized Large UI Composables**:
  - Decomposed oversized monolithic UI files across feature modules into dedicated, single-responsibility components:
    - `:feature:snippet-list`: Extracted `HighlightPreviewStrip` and `FirstLaunchEmptyState` from `SnippetListUi.kt` (reduced from 959 to 643 lines).
    - `:feature:settings`: Extracted `ModelSelectionBottomSheet`, `ByokConfigCard`, `CustomEndpointConfigCard`, and `ProviderAccountBadge` from `AiTutorSettingsUi.kt` (reduced from 1,277 to 622 lines).
    - `:feature:showcase`: Extracted `ShowcaseHeroCard`, `StreamingReplaySection`, `ThemeGallerySection`, `LanguageMatrixSection`, and `SampleActionsBar` from `ShowcaseContent.kt` (reduced from 923 to 291 lines).
    - `:feature:chat`: Extracted `ChatInputBar`, `EmptyStateView`, `SuggestedQuestionCard`, `ErrorBanner`, `UserMessageBubble`, and `AssistantSegment` from `ChatContent.kt` (reduced from 935 to 573 lines).
### Added
- **Multi-Tag Splitting in Snippet Editor**:
  - Added support for entering multiple tags separated by commas or whitespace (e.g. `do, more, polish` or `do more polish`) in `SnippetEditorUi` and `SnippetEditorPresenter`.
  - Added concise single-line placeholder hint `"Tags (comma or space)"` in the inline tag input field.
  - Added auto-focus on the tag text field upon opening and keyboard `ImeAction.Done` submission support.
  - Automatically normalizes legacy comma-separated tags into distinct tags when opening existing snippets in the editor.

### Fixed
- **Snippet Card Tag & Timestamp Collision**:
  - Fixed an issue in `SnippetCard`'s expanded card view where overflowing tag chips overlapped with the last-updated timestamp (`updatedAtFormatted`).
  - Added `clipToBounds()` to `TagChipRow` so horizontally scrollable chips never bleed outside their allocated container.
  - Added guaranteed `12.dp` spacing between the tag row and timestamp, and ensured timestamps remain properly right-aligned even when no tags are present.
- **Swipe-to-Delete Background Bleed**:
  - Fixed an issue where the red `errorContainer` swipe background peeked out from behind snippet card edges and corners in settled state by conditionally rendering `backgroundContent` only when `dismissDirection != SwipeToDismissBoxValue.Settled` and matching corner radii (`shapes.medium` for compact, `shapes.large` for standard cards).


## [0.19.0] - 2026-09-25

### Added
- **Swipe to Delete with Undo**:
  - Implemented swipe-to-delete gesture (Gmail-style) across both Card and Compact snippet list view modes using `SwipeToDismissBox`.
  - Added Material 3 `errorContainer` swipe background with trash delete icon and "Delete" label.
  - Added `Modifier.animateItem()` to smoothly collapse neighboring snippet items upon deletion.
  - Added Material 3 Snackbar with "Undo" action upon deletion, allowing users to immediately restore the deleted snippet along with all its tags and metadata.
  - Added `restoreSnippet` support in `SnippetRepository`, `SnippetDao`, and their test doubles.
- **Dual View Modes (Compact List vs. Card Preview)**:
  - Added `SnippetListViewMode` (`CARDS`, `COMPACT`) to `:core:model` and persisted preference in `AppearanceSettingsRepository`.
  - Added `SnippetCompactCard` in `:core:designsystem` featuring high-density 60dp row layout (showing 8–10 snippets per screen) with language badge, bold title, relative timestamp, and tags.
  - Added view-mode toggle action in `SnippetList` TopAppBar allowing 1-tap switching between compact list view and card preview view.
  - Added Material vector drawables `view_list_24dp` and `view_agenda_24dp` in `:core:designsystem`.

### Changed
- **Snippet Card Density & Layout Polish**:
  - Re-architected `SnippetCard` to move the snippet title to its own dedicated row, preventing truncation when multiple badge chips ("Recent", source, language) are present.
  - Clamped card view code preview to a maximum of 4 lines and constrained container height, reducing card height by ~50% and doubling visible screen density.
  - Added subtle bottom vertical gradient fade overlay fading into `surfaceContainerLowest` on overflow code previews in card view for smooth visual termination.
- **Tag Sanitization**:
  - Sanitized tag input and rendering across `TagChip`, `SnippetCompactCard`, `SnippetListUi`, `SnippetEditorPresenter`, and `SnippetEditorUi` by stripping leading `#` symbols, guaranteeing clean `#tag` representation and eliminating duplicate `##tag` issues.

### Fixed
- **Tag Removal in Snippet Editor**:
  - Wired `SnippetEditorEvent.RemoveTag` to `InputChip.onClick` in `SnippetEditorUi`, fixing an issue where tapping a tag chip or its `✕` icon failed to delete the tag.
  - Enhanced `SnippetEditorPresenter` tag removal and loading logic to normalize tags and match case/hash-insensitively.

## [0.18.0] - 2026-09-25

### Changed
- **Compose Highlight 0.38.0 Upgrade**:
  - Upgraded `dev.hossain:compose-highlight` from `0.37.1` to `0.38.0`.
  - Propagated new library version automatically across the showcase demo, hero cards, and copyable API recipes via `ComposeHighlightInfo`.
  - Refreshed Roborazzi screenshot baselines in `:feature:showcase` reflecting library version 0.38.0.
- **Compose Highlight Library Version Automation**:
  - Injected `libs.versions.composeHighlight` into `:core:highlight` via Gradle `buildConfigField`.
  - Added `ComposeHighlightInfo` in `:core:highlight` exposing dynamic `VERSION` and `GRADLE_COORDINATE`.
  - Replaced hardcoded version strings and dependency coordinates in `:feature:showcase` (`ShowcaseContent` and `ComposableApiRecipe`) with `ComposeHighlightInfo`, ensuring library version updates in `libs.versions.toml` automatically propagate to all UI labels and copyable code snippets.
  - Added unit test suites verifying coordinate formatting and dynamic recipe synchronization.

## [0.17.0] - 2026-09-24

### Changed
- **Dependency Upgrades**:
  - Upgraded `dev.hossain:compose-highlight` from `0.37.0` to `0.37.1`.
  - Upgraded `com.slack.circuit` from `0.38.0` to `0.39.0`.
  - Upgraded `dev.zacsweers.metro` from `1.4.3` to `1.4.4`.
  - Upgraded `androidx.work:work-runtime-ktx` from `2.11.2` to `2.12.0`.
  - Upgraded `io.github.takahirom.roborazzi` from `1.74.0` to `1.75.0`.
  - Upgraded `androidx.core:core-ktx` from `1.19.0` to `1.19.1`.
  - Upgraded `androidx.webkit:webkit` from `1.17.0` to `1.17.1`.
  - Upgraded `androidx.compose.material3:material3` and `material3-adaptive-navigation-suite` from `1.5.0-alpha28` to `1.5.0-alpha29`.
  - Updated Compose highlight library version references and copyable recipe dependency coordinates in `:feature:showcase`.
  - Refreshed Roborazzi screenshot baselines in `:feature:showcase` reflecting library version 0.37.1.

## [0.16.0] - 2026-09-22

### Added
- **GitHub Gists List UI Enhancements**:
  - Added dynamic counts to filter segment chips (`All (N)`, `Public (N)`, `Secret (N)`) to clearly indicate gist distribution across categories.
  - Added code file name subtitle row with document icon and monospace font for gists that have custom description titles, including `+N more` counter for multi-file gists.
  - Displayed aggregated gist file size badge alongside file count (e.g., `2 files • 1.8 KB`, `1 file • 512 B`).
  - Added distinct language chips across all files in a gist instead of only showing the first file's language.
  - Symmetrical visibility badges: added `🌐 Public` badge for public gists alongside `🔒 Secret` badge for secret gists.
  - Added `totalSize`, `distinctLanguages`, and `hasCustomDescription` helper extensions to domain `Gist` model with unit tests.

### Changed
- **Showcase Hero Card Action Button**:
  - Compacted the recipes action button label to "Recipes" for improved layout on narrow displays.

### Fixed
- **GitHub Integration Secret Gists Count**:
  - Fixed field serialization in `GitHubUserDto` to map GitHub REST API's `private_gists` JSON property (with backward-compatible `total_private_gists` fallback), resolving an issue where secret gists count defaulted to 0.
  - Derived secret and public gist statistics from locally synced and cached gists in `GitHubAuthPresenter` and `GistRepositoryImpl`, ensuring users whose Personal Access Tokens only contain the `gist` scope still see accurate secret and public gist counts on the GitHub Integration screen.
  - Updated GitHub PAT generation link to pre-select `scopes=gist,read:user` and updated token guidance in `GitHubAuthUi`.
- **Snippet & Gist Screens Landscape Edge-to-Edge Scrim Bleed**:
  - Decoupled `innerPadding` vertical and horizontal insets in `SnippetListUi`, `SnippetDetailUi`, `SnippetEditorUi`, `GistListUi`, and `GistDetailUi`.
  - Allowed `ambientRadialScrim` background containers to bleed edge-to-edge horizontally behind display cutouts in landscape orientation, avoiding unrendered black borders while preserving proper content safe insets for cards, grids, editors, and empty states.
- **Chat Screen Landscape Edge-to-Edge & Cutout Insets (Issue #51)**:
  - Applied `Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))` to the content container in `ChatInputBar` within `:feature:chat`, preventing the input text field and action buttons from clipping into display cutouts or system bars in landscape.
  - Decoupled horizontal and vertical insets on `ChatContent`'s body container so the ambient radial scrim background bleeds full-width behind display cutouts while keeping message and empty state content safely inset.
- **Tag and Language Chip Vertical Alignment (Issue #52)**:
  - Fixed visual misalignment where non-interactive tags (`TagChip`) and language chips (`LanguageChip`) were pushed down below adjacent metadata elements due to `Surface(onClick = ...)` unconditionally applying `Modifier.minimumInteractiveComponentSize()` (48.dp minimum touch target).
  - Updated `TagChip` and `LanguageChip` in `:core:designsystem` to use non-interactive `Surface` when `onClick` is null.
  - Added `itemVerticalAlignment = Alignment.CenterVertically` to `FlowRow` in `SnippetDetailScreen` ensuring badges and user tags align symmetrically along their center axis.

## [0.15.0] - 2026-09-20

### Added
- **Showcase Top App Bar Branding**:
  - Added `slideshow_24dp` vector icon in front of the "Showcase" title in `ShowcaseContent`'s top app bar, accented with the primary theme color.
- **Library Public Composable API Recipes (Issue #46)**:
  - Added dedicated **API Recipes** bottom sheet (`ShowcaseApiRecipesSheet`) in `:feature:showcase` accessible from the top app bar `code_24dp` action icon and hero card action button.
  - Showcases all 3 public composables provided by `dev.hossain:compose-highlight` with live interactive demos and copyable recipes:
    - `SyntaxHighlightedCode`: Static code block with line numbering, theme palettes, and copy action.
    - `StreamingSyntaxHighlightedCode`: Progressive token streaming with debounced background parsing.
    - `SyntaxHighlightedTextEditor`: Live editable input field with real-time syntax coloring and keyboard IME consideration.
  - Embedded one-tap copyable Gradle dependency coordinate (`dev.hossain:compose-highlight:0.37.0`) and ready-to-use Compose integration snippets.
  - Built-in parameter dictionary explaining key arguments (`code`, `language`, `theme`, `debounceMs`, `minThrottleMs`, `triggerOnNewline`, `keyboardOptions`, `tabKeyInterceptionEnabled`, `horizontalScrollState`).
  - Cross-referenced and aligned code snippets, parameter dictionaries, and official documentation deep links with the official `android-compose-highlight` reference documentation.
  - Robust soft keyboard and IME inset handling (`Modifier.imePadding()`, height constraints, and focus/keyboard clearing on tab changes and dismissal).

### Documentation
- **Store Listing Accuracy Update**:
  - Updated `store-listing.txt` to align with v0.14.0 features and capabilities.
  - Replaced references to unbundled themes (Monokai, Nord, Solarized, Material Ocean) with the 8 actual bundled themes (Tomorrow, GitHub, Atom One, Dracula).
  - Clarified AI coding assistant capabilities, distinguishing between the zero-configuration Cloudflare Workers AI demo and BYOK OpenRouter support.
  - Corrected Gist features to reflect on-demand browsing, creation, editing, and snippet importing/exporting without claiming background sync or revision history.
  - Added highlights for real-time language auto-detection and the interactive token streaming simulator.

## [0.14.0] - 2026-09-20

### Added
- **Showcase Screen Modernization & Polish (Issue #39)**:
  - **Pinned Navigation Tabs**: Pinned `PrimaryTabRow` inside the top bar surface below `TopAppBar`, keeping section navigation tabs accessible at all times without scrolling back to the top of long code samples or theme palettes.
  - **Fluid Section Transitions**: Added directional `AnimatedContent` slide and fade transitions (`slideInHorizontally` + `fadeIn` / `slideOutHorizontally` + `fadeOut`) based on tab order when switching between *Themes*, *Languages*, and *Streaming*.
  - **Expressive Hero Card**: Upgraded `ShowcaseHeroCard` with Material 3 Expressive metadata badges (*Highlight.js Core*, *190+ Languages*, *8 Bundled Themes*, *100% Offline*) and added vector icons (`ic_github_gist_24dp`, `info_24dp`) to GitHub and documentation action buttons.
  - **Streaming Simulator Polish**: Enhanced `StreamingReplaySection` with real-time character throughput readouts (`${streamed} / ${total} chars`), responsive state labels, and increased `LinearWavyProgressIndicator` track height (6.dp).
  - **Tablet & Wide Screen Optimization**: Centered and constrained content width to `widthIn(max = 840.dp)` with atmospheric radial lighting for foldables, tablets, and landscape orientations.
  - **Python Showcase Snippet**: Adopted a comprehensive Python 3.12+ user analytics pipeline (`dataclass`, `match/case`, `async def`, comprehensions, and type annotations) as the primary showcase snippet for theme palette exploration and token streaming simulation.
- **AI Chat Disclaimer Notice (Issue #37)**:
  - Added an animated AI verification notice (*"AI can make mistakes. Verify responses."*) with a `chat_info_24dp` icon to `ChatInputBar` in `ChatContent`. The notice is prominently displayed on the landing view, smoothly collapses and hides away via `AnimatedVisibility` with `shrinkVertically() + fadeOut()` as soon as the user starts chatting to maximize screen space for code and messages, and smoothly re-expands if the conversation is cleared.
  - Refined `EmptyStateView`'s hero card description to encourage reviewing and verifying AI-generated code before running.

### Fixed
- **Hide Navigation Bar on Secondary and Detail Screens (Issue #42)**:
  - Enforced Material 3 navigation best practices by hiding the bottom navigation bar and navigation suite (`layoutType = NavigationSuiteType.None`) when navigating into secondary, detail, editor, showcase, or settings screens.
  - Preserved the navigation suite exclusively for root top-level destinations (`SnippetListScreen`, `ChatScreen`, `GistListScreen`) at stack depth 1, reclaiming 80–104 dp of vertical screen space on content-heavy screens.
  - Added unit test suite `NavigationSuiteHelperTest` covering top-level destinations, deep-linked screens, stack depths, and IME visibility.
- **Language Picker Sheet Keyboard Occlusion (Issue #30)**:
  - Applied `Modifier.imePadding()` to `ModalBottomSheet` and `weight(1f, fill = false)` to the language `LazyColumn` in `LanguagePickerSheet` so the bottom sheet and filtered search results adaptively position and scroll above the software keyboard.
  - Added keyboard dismissal and focus clearing in `SnippetEditorUi` upon opening the language picker to prevent background editor inputs from keeping the keyboard active over the modal sheet.
  - Applied `Modifier.imePadding()` and adaptive list weighting to the model picker bottom sheet in `AiTutorSettingsUi`.
- **Code Editor IME Inset Handling & Cursor Occlusion (Issue #31)**:
  - Added `.consumeWindowInsets(paddingValues).imePadding()` to `SnippetEditorUi` and `GistEditorUi` content containers so that when the software keyboard opens, the editor surface resizes to the visible viewport above the keyboard, keeping typing cursors and bottom lines visible and interactive.
- **Proper Save Action Icon (Issue #32)**:
  - Replaced ambiguous checkmark icon (`Icons.Default.Check`) on the editor top app bar in `SnippetEditorUi` and `GistEditorUi` with the standard Material 3 save vector drawable (`save_24dp`).
  - Unified image export dialog in `SnippetExportBottomSheet` to use `save_24dp`.
- **Chat Back Navigation UX (Issue #33)**:
  - Added predictive `BackHandler` to `ChatContent` that intercepts system back presses when an active chat conversation or AI token streaming is in progress, cancelling active generation and returning the user to the chat landing page with curated language suggestions.
  - Added root-level `BackHandler` in `MainActivity` when on non-primary top-level tabs (`ChatScreen`, `GistListScreen`) to smoothly navigate back to `SnippetListScreen` via `SaveAndRestore` instead of exiting the app.


## [0.13.0] - 2026-09-20

### Added
- **Automatic Language Detection & Selection**:
  - Implemented real-time language auto-detection in `SnippetDetailScreen` and `SnippetEditorScreen` powered by `compose-highlight`'s `HighlightEngine.highlightAuto` and `LanguageDetector`. When viewing unassigned or shared code, the engine detects the language, immediately applies syntax highlighting, persists `detectedLanguage` to the database, and displays an "Auto-detected" badge.
  - Added markdown code fence parsing and fast content-based language guessing in `IntentParser` and `IntentHandler` for shared code (`ACTION_SEND`).
  - Replaced bare `.getOrNull()` on `HighlightEngine` auto-highlight result with safe `.fold(...)` in `LanguageDetector`.

### Changed
- **Snippet Detail Metadata & Auto-Detection Layout**:
  - Separated squished single-row header in `SnippetDetailScreen` into a clean two-tier visual hierarchy: a muted timeline & size subtitle (`Sep 20, 2026 • 407 lines`) and a responsive `FlowRow` for categorical badges (`TopicEmblem`, source pill, and user tags).
  - Relocated the `[Auto-detected]` pill badge directly into the `CodeBlock` top bar next to the language chip (`JAVASCRIPT`), preventing text wrapping and horizontal squishing on compact mobile displays.

### Removed
- Removed `DefaultCodeLanguageDetector` and `CodeLanguageDetector` interface in `:feature:snippet-editor`, delegating all language auto-detection directly to upstream `dev.hossain:compose-highlight`.

### Fixed
- **Snippet List Card Preview & Badge UX**:
  - Resolved effective language fallback (`snippet.language ?: snippet.detectedLanguage`) so cards and code previews display the correct syntax language and ambient color glow instead of an empty string.
  - Added blank string guard in `LanguageChip` to prevent rendering phantom blank pills when language is unspecified.
  - Suppressed redundant top toolbar (`showLanguage = false, showCopyButton = false`) on embedded `CodeBlock` previews inside `SnippetCard`, presenting clean code content without duplicate chips or copy icons.
  - Added optional `sourceLabel` support to `SnippetCard` to display origin badges (e.g. `[Shared]`, `[Imported]`, `[AI]`, `[Web]`) alongside status badges.

## [0.12.0] - 2026-09-19

### Changed
- Made the chat title bar header and provider subtitle tappable, navigating directly to the AI Coding Tutor settings screen (`AiTutorSettingsScreen`).
- Consolidated light and dark syntax highlight theme selectors in Settings into paired Theme Sets (Tomorrow, GitHub, Atom One, Dracula), saving vertical screen space and synchronizing palettes across light and dark modes.
- Elevated the Live Code Preview to the top of the Appearance settings section with an expressive hero badge, providing real-time visual feedback as users adjust theme mode, syntax palettes, font size, and line numbers without scrolling.
- Replaced unicode emoji indicators (🌙/☀️) in showcase syntax theme filter chips with vector icons (`dark_mode_24dp` and `light_mode_24dp`) from `:core:designsystem`.
- **Upstream compose-highlight 0.37.0 Integration (Issues #21, #22)**:
  - Upgraded `dev.hossain:compose-highlight` from `0.36.0` to `0.37.0`.
  - Replaced custom theme registry in `HiLightThemeRegistry` with upstream first-party `HighlightTheme.bundled`, `bundledLight`, `bundledDark`, and `HighlightThemeDescriptor`, maintaining backward compatibility for legacy persisted IDs (`github-light`, `dracula-dark`, `alucard-light`).
  - Replaced custom language catalogs and manual alias maps in `LanguageCatalog` with upstream `HighlightLanguage.all`, `HighlightLanguage.primary`, `HighlightLanguage.isSupported()`, and `HighlightLanguage.canonicalName()`.

### Fixed
- Replaced internal codename "HiLight" with public application name "Snippet" across user-visible UI (`AppInfoOverlay`), cached image export filenames (`SnippetImageExporter`), AI network headers (`ChatStreamingClientImpl`), showcase sample catalog (`ShowcaseSamples`), and release documentation (`RELEASE.md`, `DEV-GUIDE.md`).

## [0.11.0] - 2026-09-18

### Security
- **Hardware-Backed Credential Storage (Issue #11)**:
  - Migrated GitHub Personal Access Tokens and BYOK AI API keys out of plaintext DataStore Preferences into Android Keystore-backed AES-256-GCM encrypted private storage via `SecureCredentialStore` and `AndroidKeyStoreCipher`.
  - Implemented automatic, idempotent one-time migration from legacy plaintext DataStore keys, deleting the old plaintext values only after successful encrypted writes.
  - Ensured credentials are never written to ordinary DataStore preferences on login, update, or clear-auth.
  - Added unit test suites in `:core:datastore` covering `EncryptedSecureCredentialStoreTest`, `GitHubAuthRepositoryTest`, and `ChatSettingsRepositoryTest`.
- **Hardened Backup & Data Extraction Policy (Issue #12)**:
  - Configured `backup_rules.xml` (Android < 12) and `data_extraction_rules.xml` (Android 12+) to unconditionally exclude Keystore-encrypted credentials (`files/credentials/`) from cloud backup and device-to-device transfers, preventing key decryption failures on new devices and avoiding token exposure.
  - Explicitly included user SQLite snippet database (`databases/`) and appearance/theme preferences (`files/datastore/`) so personal notes and settings persist across backups.
  - Added `BackupRulesTest` in `:app` unit tests to enforce backup rule integrity.
- **Removed Sensitive Production Network Logging (Issue #13)**:
  - Removed `BODY`-level `HttpLoggingInterceptor` from release builds in `NetworkBindings.kt` so no HTTP logging occurs in production, preventing authorization tokens, source code, and prompts from leaking to Logcat.
  - Configured debug builds to use scoped `BASIC` logging with strict redaction for sensitive headers (`Authorization`, `X-Api-Key`, `api-key`, `Cookie`, `Set-Cookie`).
  - Added unit test coverage in `NetworkLoggingTest` verifying that release clients contain no logging interceptors and debug logging redacts credentials and suppresses body contents.
- **Hardened Release Signing & Shrinking (Issue #14)**:
  - Made release signing fail closed: removed fallback to `debug.keystore` and default debug passwords (`android`, `androiddebugkey`).
  - Enabled R8 full minification (`isMinifyEnabled = true`) and resource shrinking (`isShrinkResources = true`) for production release builds, reducing release APK size to 3.2MB.
  - Added `:app:checkReleaseConfiguration` Gradle task and wired to `:app:check` and `validateSigningRelease` to reject unsafe configurations (debug keystores, default debug passwords, or disabled minification/shrinking).
  - Preserved stack trace symbols (`-keepattributes SourceFile,LineNumberTable`, `-renamesourcefileattribute SourceFile`) and documented framework ProGuard rules in `app/proguard-rules.pro`.
  - Added `ReleaseConfigurationTest` in `:app` unit tests to enforce release signing and shrinking invariants.
  - Updated CI release workflow (`android-release.yml`), `RELEASE.md`, `keystore/RELEASE-SETUP.md`, and `keystore/README.md`.

### Changed
- Updated application launcher icons with new adaptive icon assets, including foreground, background, monochrome themed icon support for Android 13+, legacy round launcher icons, and 512x512 Google Play Store graphic.

## [0.10.0] - 2026-09-18

### Changed
- Activated automated GitHub Actions release build workflow (`.github/workflows/android-release.yml`), configured to run strictly on GitHub release tag publication and manual `workflow_dispatch` (not on branch pushes or pull requests), automatically building, cryptographically verifying, and attaching production-signed APK and AAB assets to the release without manual uploads.
- Streamlined the release process documentation in `RELEASE.md` to leverage automated CI builds and asset publishing.
- Disabled soft line wrapping in the code editor (`:core:highlight`, `:feature:snippet-editor`), enabling horizontal panning across long code lines by connecting a hoisted `ScrollState` to `SyntaxHighlightedTextEditor`.

## [0.9.0] - 2026-09-18

### Changed
- Maximized vertical screen space on the snippet home screen (`:feature:snippet-list`, `:core:designsystem`) by combining the language and tag filter chips inside the collapsible search container directly below the search input field:
  - Replaced the top app bar search icon with `search_filter_24dp` from `:core:designsystem` to clearly signal unified search and filtering.
  - Kept the search and filter bar collapsed by default, reclaiming ~56dp of vertical height for snippet cards and code previews.
  - Closing search now smoothly resets both the search query and any active language/tag filters.
  - Added Roborazzi screenshot test coverage for the expanded search & filter state and re-recorded baselines.
- Hidden the search action button and search input field on the home screen (`:feature:snippet-list`) when no snippets are saved in the notebook, streamlining the first-time user onboarding experience, added unit test coverage in `SnippetListPresenterTest`, and re-recorded Roborazzi screenshot baselines.
- Disabled line numbers in the home screen `HighlightPreviewStrip` (`:feature:snippet-list`) preview tiles to keep code previews clean regardless of user appearance settings, and re-recorded Roborazzi screenshot baselines.
- Modernized the Theme Mode selector on the Settings screen (`:feature:settings`, `:core:designsystem`):
  - Moved theme vector drawables (`light_mode_auto_24dp`, `light_mode_24dp`, `dark_mode_24dp`) to `:core:designsystem` for shared accessibility across modules.
  - Replaced the `FilterChip` group with Material 3 Expressive `SingleChoiceSegmentedButtonRow` featuring dedicated icons and labels for **System**, **Light**, and **Dark** options.
  - Re-recorded Roborazzi screenshot baselines in `:feature:settings`.
- Redesigned and polished the snippet image export sheet and cards (`:core:export`, `:core:highlight`, `:core:designsystem`):
  - Fixed the off-center title bar bug in `ExportableSnippetCard`, centering the window title with a balanced full-width layout.
  - Removed the horizontal dividing line under the title bar and seamlessly matched the rounded corner shapes of the code block (`16.dp`) and container background (`24.dp`), eliminating double borders and inner seams.
  - Added floating drop shadows (`16.dp` elevation) to exported snippet cards for Ray.so / Carbon-style depth.
  - Added visual gradient swatches on background selection filter chips and introduced a `Transparent` background export option.
  - Removed the watermark / branding option entirely from image exports and export options.
  - Disabled the copy button on exported cards and removed it from display element options.
  - Modernized Card Padding controls with Material 3 Expressive `SingleChoiceSegmentedButtonRow` (Compact, Standard, Spacious).
  - Docked the bottom action bar with a new "Save Image" option directly saving to device gallery (`Pictures/Snippet`) alongside "Share".
  - Updated and re-recorded Roborazzi screenshot baselines in `:core:export`.
- Polished the snippet detail / preview screen (`:feature:snippet-detail`):
  - Cleaned up the crowded top app bar by moving secondary and destructive actions (`Export to GitHub Gist` and `Delete snippet`) into an overflow dropdown menu, leaving prominent `Share (image)` and `Favorite` actions with plenty of room to avoid title truncation.
  - Eliminated visual redundancy by collapsing the top app bar title when the page's headline title is visible at the top of scroll, smoothly fading in the top bar title only when scrolled past the header.
  - Upgraded the metadata row with an expressive `TopicEmblem` language badge, formatted date, line count, and source pill badge, while filtering out duplicate language tags from the tag row.
  - Improved thumb ergonomics by introducing an `ExtendedFloatingActionButton` for the primary "Edit snippet" action at the bottom right.
  - Applied Material 3 Expressive styling with an atmospheric ambient radial scrim at the top canvas.
  - Re-recorded Roborazzi screenshot baselines.
- Upgraded the floating action button on the Snippets list screen (`:feature:snippet-list`) from an icon-only `FloatingActionButton` (`+`) to a text-based `ExtendedFloatingActionButton` ("New snippet"), matching the ergonomic design of the detail screen.
  - Added `isScrollingUp()` extension functions in `:core:designsystem` for `LazyGridState`, `LazyListState`, and `ScrollState` to smoothly collapse text labels into compact circular FABs on scroll-down and expand on scroll-up across both snippet list and detail screens.
- Hidden the search action icon and search input field on the GitHub Gists list screen (`:feature:gist`) when the user is not authenticated, keeping the unauthenticated view clean and focused. Re-recorded Roborazzi screenshot baseline.
- Expanded atmospheric ambient radial lighting across all major screens with lively, theme-adaptive color variations (`:core:designsystem`, `:feature:snippet-list`, `:feature:snippet-detail`, `:feature:chat`, `:feature:gist`, `:feature:showcase`, `:feature:settings`, `:feature:snippet-editor`):
  - Updated `Modifier.ambientRadialScrim` to automatically calibrate opacity based on token luminance (radiant ~12% alpha for pastel dark mode tokens, soft ~8% watercolor wash for saturated light mode tokens).
  - Added `languageThemeColor(language, colorScheme)` mapping programming languages to semantic theme roles (Primary for Kotlin/Python, Secondary for TypeScript/Swift/JSON, Tertiary for Go/SQL/HTML/CSS, and Error for Rust).
  - Applied contextual ambient lighting: Snippet List dynamically tints with active language filters (defaulting to Primary), Snippet Detail and Editor glow according to snippet language, AI Chat radiates with warm conversational Tertiary, GitHub Gists glows with oceanic Secondary, and Showcase shifts between Primary/Secondary/Tertiary across its tabs.
  - Re-recorded Roborazzi screenshot baselines across all modules.

### Fixed
- Fixed unresponsive **Save / Edit / Export** buttons under code blocks in long AI chat responses (`:feature:chat`). An entire assistant response was rendered as a single `LazyColumn` item; when a response was taller than the viewport, Compose stopped delivering touch events to the code-block action buttons buried deep inside that over-tall item (they appeared normal and were reported clickable by accessibility, but taps never reached them - verified by the absence of any press ripple). `ChatContent` now renders each message **per segment** (prose vs. code) as its own list item, so every code block - with its action row - lives in a small, fully tappable item regardless of the overall response length or scroll position. As a side effect, assistant responses now render as inline prose with each code block in its own card (rather than one enclosing bubble); the user-message bubble is unchanged.

## [0.8.0] - 2026-09-16

### Added
- Added `HighlightPreviewStrip` to the first-launch empty state (`:feature:snippet-list`): a horizontally-scrollable row of live `CodeBlock` previews across four theme pairs and languages - Kotlin (Tomorrow / Tomorrow Night), Python (GitHub Light / GitHub Dark), TypeScript (Atom One Light / Atom One Dark), and Rust (Alucard Light / Dracula). Each tile automatically follows the system light/dark theme. Card width adapts to screen size via `BoxWithConstraints` (72% on phones, 45% on small tablets, 30% on large tablets). Tapping any tile opens the full library Showcase.
- Added direct in-app links for Website, Privacy Policy, and Terms of Service in the Settings `AboutSection` (`:feature:settings`).

### Changed
- Replaced the generic ℹ️ icon on the first-launch empty state with a ✏️ edit icon to better reflect the notebook metaphor (`:feature:snippet-list`).
- Removed the redundant "Explore Library Showcase" action card from the first-launch empty state - the live `HighlightPreviewStrip` replaces its purpose.
- Updated Google Play store listing, privacy policy document, and project documentation to link to the official hosted URLs on `liquidlabs.ca`; removed inaccurate open-source claims and private repo links.
- Normalized markdown heading sizes (`h1` through `h6`) in AI chat responses (`:core:highlight`) to use balanced typography scales (`titleLarge` down to bold `bodySmall`), preventing oversized display headings from overwhelming phone screens.
- Removed redundant "Copy" text button below code blocks in AI chat markdown responses (`:core:highlight`), keeping the existing top-right copy icon on `StreamingCodeBlock`.
- Fixed edge padding in the AI chat empty state view (`:feature:chat`) by moving padding inside the scrollable container so content scrolls edge-to-edge under the top app bar and bottom input bar without clipping or dead space.
- Toned down AI Tutor settings screen copy (`:feature:settings`): replaced salesy `HeroIntroCard` headline and body, removed speculative future model names from provider subtitles and quick-pick lists, removed `"ACTIVE READY"` / `"DEV OPTIMIZED"` marketing badges, and removed `"(Recommended BYOK)"` suffix from the OpenRouter card title.

## [0.7.0] - 2026-09-14

### Added
- Explicitly surfaced `compose-highlight` library demo identity in FTUX and Settings (`:feature:snippet-list`, `:feature:settings`):
  - Added a dedicated "Explore Library Showcase" card with a `DEMO` badge in `FirstLaunchEmptyState` on the Snippets screen, enabling developers installing from Google Play's *Libraries & Demo* category to immediately launch the interactive library showcase.
  - Enhanced `AboutSection` in Settings to explicitly state that Snippet is the official showcase application for `dev.hossain:compose-highlight` on Android, with direct links to the GitHub repository and Maven Central artifact.
  - Added `SnippetListEvent.OpenShowcaseClicked` with test coverage in `SnippetListPresenterTest`.

### Fixed
- Fixed navigation state retention and tab desynchronization on device rotation and configuration changes (`:app`):
  - Removed `CircuitSaver.NoOp` fallback from [`CircuitProviders.kt`](app/src/main/java/dev/hossain/hilight/di/CircuitProviders.kt), allowing Circuit to use its registry-backed default saver so all `@Parcelize` `Screen` keys are preserved across Activity recreation.
  - Derived `currentDestination` directly from `navStack.rootRecord?.screen` via `derivedStateOf` in [`MainActivity.kt`](app/src/main/java/dev/hossain/hilight/MainActivity.kt) and used `Navigator.StateOptions.SaveAndRestore` when switching tabs, keeping tab selection and screen content 100% in sync per Circuit's official tab navigation pattern.
- Fixed keyboard/IME inset layout glitch on the Chat screen (`:app`, `:feature:chat`):
  - Added `android:windowSoftInputMode="adjustResize"` to [`MainActivity`](app/src/main/AndroidManifest.xml) so Android's WindowManager does not pan/shift the window upwards when focusing the chat input field.
  - Dynamically set `NavigationSuiteScaffold(layoutType = NavigationSuiteType.None)` when `WindowInsets.isImeVisible` is true in [`MainActivity.kt`](app/src/main/java/dev/hossain/hilight/MainActivity.kt), eliminating the bottom navigation bar height reservation (~80dp) while typing and allowing the chat input bar to sit perfectly flush against the keyboard.

## [0.6.0] - 2026-09-13

### Changed
- Rebranded application display name from **HiLight** to **Snippet**, establishing an authentic, focused identity as a dedicated personal code notebook and developer companion for Android. Updated app launcher name, top app bar titles, image export watermarks, Settings about metadata, and documentation.
- Configured Google Play application ID to **`dev.hossain.codesnippet`** in `:app` (`app/build.gradle.kts`) and `:benchmark` targets, while preserving Kotlin package `namespace = "dev.hossain.hilight"` to avoid invasive refactoring across the 19-module architecture. Fully documented the architectural decoupling of `applicationId` vs `namespace` in `project-resources/docs/APP-NAME-IDEAS.md`.

### Removed
- Removed unsupported **Soft Wrap** preference toggle from Settings screen since `compose-highlight` standardizes on horizontal scrolling without soft-wrapping.

## [0.5.0] - 2026-09-13

### Added
- **Topic Emblems & Professional Suggested Questions for AI Code Assistant (`:feature:chat`, `:core:designsystem`)**:
  - Added `TopicEmblem` in `:core:designsystem` featuring language monogram badges (e.g., `Kt`, `TS`, `Go`, `Py`, `Rs`, `Sw`, `SQL`) with theme-adaptive tinting and borders.
  - Redesigned chat empty state with full, professional domain questions dynamically adapting to the user's selected language or showing a curated multi-language showcase.
  - Upgraded suggested questions from raw keyword chips to rich, interactive cards with topic emblems, question titles, and directional cues.
  - Added Roborazzi golden screenshot tests for both Light and Dark empty chat states.
- **Unified Snippet Feed & Recent Badges (`:feature:snippet-list`, `:core:designsystem`, `:core:database`, `:core:data`)**:
  - Replaced separate Recents and Saved tabs with a single, unified chronological stream showing all snippets.
  - Added a distinct "Recent" badge on snippet cards for unsaved items to intuitively distinguish them from saved items alongside filled/outlined favorite heart states.
  - Redesigned the empty state into a welcoming "Your Code Notebook is Empty" starter view with direct actions to create snippets, paste code, or ask AI.
  - Updated DAO, repository, fake implementations, presenter unit tests, and Roborazzi golden screenshots.
- **Baseline Profiles & Macrobenchmark (`:benchmark`, `:app`)**:
  - Integrated `androidx.benchmark` 1.5.0 with full Android Gradle Plugin (AGP) 9 support.
  - Added dedicated `:benchmark` module using `com.android.test` to measure startup latency, frame metrics, and scroll jank.
  - Implemented `BaselineProfileGenerator` simulating cold start, feed scrolling, and multi-tab navigation to generate ahead-of-time (AOT) compilation rules.
  - Implemented `StartupBenchmark` and `ScrollBenchmark` to evaluate startup times (`StartupTimingMetric`) and frame drops (`FrameTimingMetric`).
  - Packaged `baseline-prof.txt`, `startup-prof.txt`, and `androidx.profileinstaller` in `:app` for 30–40% faster cold starts on install.
- **Developer Documentation & Release Guide**:
  - Extracted comprehensive 19-module architecture, Circuit UDF, Metro DI, isolated highlighting seam, and build setup into [`project-resources/docs/DEV-GUIDE.md`](project-resources/docs/DEV-GUIDE.md).
  - Streamlined root [`README.md`](README.md) to be clean, user-focused, and accessible for general users.
  - Added [`RELEASE.md`](RELEASE.md) with step-by-step checklist for release builds, GitHub releases, asset packaging, and baseline profiles.

### Changed
- Restructured primary navigation by moving Settings to the Snippet notebook TopAppBar and promoting GitHub Gists to the primary bottom navigation suite alongside Snippets and Chat, dedicating the persistent bottom bar to core code destinations (My Snippets | AI Chat | GitHub Gists). Added back navigation to Settings, removed redundant back button from the root Gist screen, and updated baseline profile generator and Roborazzi screenshot goldens.
- Streamlined Settings "About" section by removing redundant external link buttons (GitHub, Maven Central, HiLight Repo) in favor of the dedicated Showcase screen.
- Connected Settings "About Application" section to dynamically display the runtime application version name and build type (`Version <versionName> (<buildType>)`, e.g. `Version 0.4.0 (debug)`) by elevating `AppVersionService` to `:core:data` and injecting via Metro DI into `SettingsPresenter`.
- Refactored Chat copy from "AI Coding Tutor" / "Code with AI" to "AI Code Assistant", repositioning the chat experience as an interactive programming assistant for asking questions, exploring code examples, and saving generated snippets to the notebook.
- Updated empty state header to "Ask Any Programming Question" with actionable description and input prompt placeholder "Ask any programming question...".
- Defaulted AI Code Assistant selected language filter to "Auto / Any" (`null`) to display a diverse multi-domain mix of suggested questions on first launch while preserving dynamic language filtering when a topic is selected.
- Replaced emoji indicator in "Suggested Questions" header with vector drawable `lightbulb_24dp.xml` in `:core:designsystem`.
- Cleaned up unused legacy vector drawables and template colors in `:app`.
- Moved `font_certs.xml` from obsolete `values-v23/` into `values/` and added lint suppressions for certificate hash typos, private resources, and unused resources.
- Optimized Compose state allocations in `CodeBlock` and `GistDetailPresenter` to `mutableIntStateOf(0)`.
- Reordered composable parameters in `ChatMessageItem` to adhere to Compose `ModifierParameter` guidelines.

## [0.4.0] - 2026-09-12

### Added
- **Universal User Appearance Settings Propagation for Syntax Highlighting (`:core:highlight`, `:core:designsystem`, `:core:export`, `:feature:snippet-list`, `:feature:snippet-editor`, `:feature:chat`, `:feature:gist`)**:
  - Added `LocalAppearanceSettings` composition local in `HiLightHighlightProvider` providing an ambient fallback for all `dev.hossain:compose-highlight` components across the entire Compose hierarchy.
  - Added `resolveMonospaceFontFamily` in `:core:designsystem` mapping user-selected font families (`"default"`, `"monospace"`, `"sans-serif"`, `"serif"`, `"cursive"`) to Compose `FontFamily` instances.
  - Updated `CodeBlock`, `CodeEditor`, `StreamingCodeBlock`, and `StreamingMarkdown` in `:core:highlight` to default to `LocalAppearanceSettings.current` and honor font size, line height, font family, line numbering, soft wrap, and syntax themes everywhere they are used.
  - Updated `ExportableSnippetCard` and `SnippetExportBottomSheet` in `:core:export` to accept and forward `AppearanceSettings` while adhering to card-specific export overrides.
  - Connected `SettingsRepository.settings` flow into Circuit presenters across all feature modules (`SnippetListPresenter`, `SnippetEditorPresenter`, `ChatPresenter`, `GistDetailPresenter`, `GistEditorPresenter`), exposing `appearanceSettings` in their states and passing down to UI components.
  - Updated presenter unit tests with fake settings repositories and verified screenshot fidelity with Roborazzi.
- **GitHub Gist Feature Module & Circuit Navigation (`:feature:gist`, `:core:screens`, `:feature:snippet-list`, `:feature:settings`)**:
  - Created dedicated `:feature:gist` module adhering strictly to decoupled multi-module boundaries.
  - Added Circuit screen destinations in `:core:screens`: `GitHubAuthScreen`, `GistListScreen`, `GistDetailScreen`, and `GistEditorScreen`.
  - Implemented Circuit UDF presenters, states, and Material 3 Expressive pure UIs:
    - `GitHubAuthPresenter` & `GitHubAuthUi`: Personal Access Token onboarding, token input validation, scopes guidance, and instant profile verification.
    - `GistListPresenter` & `GistListUi`: Cached Gist browsing, pull-to-refresh synchronization, empty/auth state prompts, search filter, and quick create FAB.
    - `GistDetailPresenter` & `GistDetailUi`: Multi-file viewing with secondary scrollable tabs, syntax highlighting with `dev.hossain:compose-highlight` respecting user appearance settings (font size, font family, line numbering, soft wrap, and syntax theme), copy file content, 1-tap import to local snippet notebook, edit in editor, external browser link, and delete confirmations.
    - `GistEditorPresenter` & `GistEditorUi`: Create and edit Gists with multi-file addition/deletion, public/secret visibility toggle, remote GitHub sync, and live syntax highlighting via `dev.hossain:compose-highlight` `CodeEditor` respecting user appearance settings with dynamic file extension language detection.
  - Connected navigation entry points:
    - Added GitHub Gist action icon to `SnippetListUi` top bar.
    - Added GitHub Gists navigation tile with real-time auth status chip to `SettingsUi`.
    - Added 1-tap "Export to GitHub Gist" action in `SnippetDetailUi` top app bar and `SnippetExportBottomSheet`, launching `GistEditorScreen` prefilled with the snippet title and source code.
  - Added full test coverage for `:feature:gist` and export flows:
    - 26 presenter unit tests verifying auth flow, token validation, list filtering, detail tabs/actions, and multi-file editing in `GitHubAuthPresenterTest`, `GistListPresenterTest`, `GistDetailPresenterTest`, and `GistEditorPresenterTest`.
    - Presenter test for Gist export navigation in `SnippetDetailPresenterTest`.
    - Roborazzi screenshot test suite capturing Light and Dark theme golden states across all Gist and updated snippet screens.
  - Added `FakeGistRepository` in `:core:testing` and updated presenter unit test suites.
- **GitHub Gist Foundation & Data Architecture (`:core:model`, `:core:network`, `:core:datastore`, `:core:database`, `:core:data`)**:
  - Added pure JVM domain models for GitHub Gists: `Gist`, `GistFile`, `GistOwner`, `GitHubUser`, `GitHubAuthState`, `CreateGistRequest`, `UpdateGistRequest`, and `GistFileUpdate` in `:core:model`.
  - Added Retrofit `GitHubGistApi` interface and DTOs in `:core:network` supporting `GET /user`, `GET /gists`, `GET /gists/{gist_id}`, `POST /gists`, `PATCH /gists/{gist_id}`, and `DELETE /gists/{gist_id}` with GitHub REST headers.
  - Implemented `GitHubAuthRepository` and `GitHubAuthRepositoryImpl` in `:core:datastore` for persisting GitHub PAT tokens and account profiles.
  - Added Room schema version 2 migration (`HiLightDatabase.MIGRATION_1_2`) in `:core:database` with `GistEntity`, `GistFileEntity`, `GistWithFiles`, and `GistDao`.
  - Implemented `GistRepository` and `GistRepositoryImpl` in `:core:data` with token validation, cache synchronization, full CRUD operations, and 1-tap bidirectional import/export between local snippets and GitHub Gists.
  - Added unit test suites in `GitHubGistDtoTest`, `GitHubAuthRepositoryTest`, and `GistRepositoryTest`.

## [0.3.0] - 2026-09-11

### Added
- **Dedicated AI Coding Tutor (BYOK) Screen (`:core:screens`, `:feature:settings`)**:
  - Added `AiTutorSettingsScreen` in `:core:screens` navigation registry.
  - Created dedicated Circuit presenter (`AiTutorSettingsPresenter`), state (`AiTutorSettingsState`), and pure UI (`AiTutorSettingsUi`) under `dev.hossain.hilight.feature.settings.aitutor`.
  - Modernized BYOK setup experience with expressive provider selection cards for Cloudflare Workers AI (Free), OpenRouter (Recommended BYOK), OpenCode, and Custom OpenAI Endpoints (Ollama/LM Studio).
  - Designed contextual provider configuration panels with inline API key visibility toggles, direct links to developer key consoles, popular model quick-select chips, dynamic model catalog discovery, searchable model selection bottom sheet, and endpoint connectivity testing.
  - Added unit test suite in `AiTutorSettingsPresenterTest` and Roborazzi golden screenshot tests (`ai_tutor_settings_cloudflare_light`, `ai_tutor_settings_byok_openrouter_dark`).
- **Snippet Image Export Customization & Frameless Containerless Mode (`:core:export`, `:core:highlight`)**:
  - Added toggles for Title Bar (`showTitleBar`), Branding / Footer (`showWatermark`), Language Chip (`showLanguage`), Copy Button (`showCopyButton`), and Line Numbers (`showLineNumbers`) in `ExportConfig` and `SnippetExportBottomSheet`.
  - Configured clean defaults: Title Bar, Branding/Footer, and Copy Button are off by default, and Breeze gradient is the first item and selected by default.
  - Implemented containerless export: when both Title Bar and Branding/Footer are disabled, the outer window `Card` container is automatically eliminated, rendering a clean, minimal code block directly on the gradient background canvas.
  - Added `showLanguage` and `showCopyButton` support to `CodeBlock` to allow suppressing top bar elements on static snippet exports.
  - Added Roborazzi screenshot tests for containerless exports (`exportCard_containerless_minimal`, `exportCard_containerless_emerald_python`).
- **Centralized Circuit Screens Documentation & Architecture Rationale (`:core:screens`)**:
  - Added architectural rationale header in `Screens.kt` documenting why all Circuit `Screen` keys reside in `:core:screens` (strict feature decoupling, prevention of feature-to-feature dependencies, and compile-time type-safe cross-feature navigation).
  - Added comprehensive KDoc for each screen destination (`SnippetListScreen`, `SnippetDetailScreen`, `SnippetEditorScreen`, `ChatScreen`, `ShowcaseScreen`, `SettingsScreen`, `OssLicensesScreen`) detailing ownership, parameters, and navigation flows.
- **Architectural Decisions & Invariants Documentation (`:app`, `:core:data`, `:core:network`, `:core:highlight`, `:core:export`, `:build-logic`)**:
  - Documented `MainActivity` navigation root resetting, intent routing lifecycle, and adaptive scaffold architecture.
  - Documented `IntentHandler` zero-permission policy, 512 KB memory limit against OOM, and UTF-8 sanitization.
  - Documented `SnippetRepositoryImpl` deterministic 50-item recents pruning rule, thread confinement, and content-addressable matching.
  - Documented `ChatStreamingClientImpl` zero-dependency OkHttp Server-Sent Events (SSE) streaming engine, 90-second timeouts, and resilient wire format error decoding.
  - Documented `ChatRepositoryImpl` dynamic provider dispatching and incremental token accumulation flow.
  - Documented `WebViewPrewarmer` Decision D11 background WebView pre-warming to eliminate cold-start latency.
  - Documented `SnippetImageExporter` zero-storage-permission cache directory and `FileProvider` sharing architecture.
  - Documented `AndroidFeatureConventionPlugin` feature isolation boundaries, automatic core wiring, and KSP-free Metro Circuit codegen.
### Changed
- **SWE-Bench Verified Coding Leaderboard Models (`:core:model`, `:feature:settings`)**:
  - Updated AI model references, hero card copy, provider subtitles, quick-select chips, and default fallbacks to top coding models from the SWE-Bench Verified Leaderboard: Claude Fable 5 (#1), Claude Sonnet 5, DeepSeek V4 Pro, Gemini 3.1 Pro, GPT-5.2, Qwen 3.7 Max, Kimi K2.6, and Inkling-Small (Free).
  - Updated `DEFAULT_OPENROUTER_MODEL` to `thinkingmachines/inkling-small:free` (0.802 SWE-Bench score, free tier on OpenRouter) and `DEFAULT_OPENCODE_MODEL` to `moonshotai/kimi-k2.6`.
  - Updated Roborazzi screenshot goldens to match the latest leaderboard chip configuration.
- **Re-imagined Settings AI Coding Tutor Section (`:feature:settings`)**:
  - Replaced the inline 1,000+ line BYOK section in `SettingsUi` with a clean, expressive `AiTutorNavigationCard` displaying active provider, model name, and BYOK badge, navigating to `AiTutorSettingsScreen`.
  - Streamlined `SettingsPresenter` and `SettingsState` by delegating AI provider management and model discovery to the dedicated presenter.
- **Top-Level Navigation Simplification (`:app`)**:
  - Removed the top-level Showcase tab from `NavigationSuiteScaffold`, streamlining navigation to 3 core tabs: Snippets, Chat, and Settings.
  - Reselecting an active tab now pops backstack to root screen when navigated into child screens.
- **Library Showcase CTA in Settings About Section (`:feature:settings`, `:feature:showcase`)**:
  - Replaced the Open Source Licenses card in Settings About section with a dedicated "Showcase this library" CTA card linking to `ShowcaseScreen`.
  - Added back navigation button (`NavigateUp`) to `ShowcaseContent`'s top app bar to return to Settings.
  - Updated Settings and Showcase unit tests and Roborazzi golden screenshots.
- **Dynamic Light/Dark Mode Splash Screen (`:app`)**:
  - Configured `android:windowSplashScreenIconBackgroundColor` to `@color/black` in `values-v31/themes.xml` for Light Mode, rendering a circular black badge behind the glowing neon prism icon.
  - Added `values-night/themes.xml` and `values-night-v31/themes.xml` with `android:windowSplashScreenBackground` and `android:windowBackground` set to `@color/black` for Dark Mode, ensuring seamless dark cold starts without white screen flashes.
- **Home Empty State Quick Action Cards (`:feature:snippet-list`)**:
  - Removed the placeholder "Import from URL" card, keeping the empty state streamlined and fully actionable with "Paste from clipboard" and "Ask AI Assistant".
  - Wired "Ask AI Assistant" card with active styling and direct navigation to `ChatScreen`.
  - Updated empty state Roborazzi golden screenshots.
- **Bottom Navigation Icons (`:app`)**:
  - Replaced temporary placeholder icons across all 4 navigation tabs in `MainActivity` with dedicated Material Symbol vector drawables:
    - **Snippets**: Updated to `code_24dp` (`</>`).
    - **Chat**: Updated to `chat_24dp` (chat bubble).
    - **Showcase**: Updated to `palette_24dp` (palette).
    - **Settings**: Updated to `settings_24dp` (gear).

### Fixed
- **Cloudflare AI Chat Tutor Request Format (`:core:network`, `:core:data`)**:
  - Fixed HTTP 400 error (`{"error":"Invalid conversationHistory format"}`) on the Cloudflare AI coding tutor API by passing `conversationHistory` as an empty list `[]` instead of converting empty history to `null`.
  - Updated `CloudflareChatRequest.conversationHistory` type to non-null with `emptyList()` default to ensure valid JSON array serialization.
  - Added unit test in `ChatRepositoryTest`.

## [0.2.0] - 2026-09-11

### Added
- **Interactive Save/Unsave Toggle & Content Fingerprinting (`:core:model`, `:core:data`, `:core:highlight`, `:feature:chat`)**:
  - Added `snippetFingerprint(code: String)` in `:core:model` for normalized, content-addressable snippet identification across chat and notebook.
  - Implemented `SnippetDao.getSavedSnippetByCode` and `SnippetRepository.findSavedSnippetByCode` for content-based snippet lookups.
  - Updated `StreamingMarkdown` code block action bar to dynamically render a checkmark icon (`Icons.Default.Check`) and "Saved" label in primary theme color when a snippet is already in the notebook.
  - Tapping "Saved" toggles the snippet status, removing it from the notebook and returning the action bar button to "Save" with confirmation snackbars.
- **Full 190+ Language Support in Snippet Editor (`:core:highlight`, `:feature:snippet-editor`)**:
  - Expanded `LanguageCatalog` to cover all 190+ languages bundled with `compose-highlight` and Highlight.js.
  - Added `LanguageCatalog.supportedLanguages(engine: HighlightEngine)` leveraging `compose-highlight`'s official `engine.supportedLanguages()` API.
  - Connected `SnippetEditorUi` to query `supportedLanguages` from the shared `HighlightEngine` and display the full 190+ language list in `LanguagePickerSheet`.
- **Database & Domain Model KDoc Documentation (`:core:database`, `:core:model`)**:
  - Comprehensive documentation added across all entities, DAOs, converters, and cross-references (`SnippetEntity`, `SnippetFts`, `TagEntity`, `SnippetTagCrossRef`, `SnippetWithTags`, `SnippetDao`, `Converters`, `DatabaseBindings`, `Snippet`, `Tag`, `SnippetSource`).
  - Documented Room schema designs, FTS4 search indexing, 50-row deterministic recents pruning vs saved notebook snippets, and cascading delete relationships.

### Fixed
- **Snippet Editor Cursor Position Jump (`:feature:snippet-editor`)**:
  - Fixed an issue where typing a single character into the code editor caused the cursor to snap to the end of the text.
  - Replaced the destructive `remember(state.code)` key with `rememberSaveable(state.id, stateSaver = TextFieldValue.Saver)` and non-destructive external synchronization via `LaunchedEffect`.
- **AI Chat Streaming Auto-Scroll (`:feature:chat`)**:
  - Fixed scroll position snapping to the middle/top of messages during active AI token streaming.
  - Implemented true bottom viewport edge detection so tall messages do not prematurely claim to be at the bottom.
  - Anchored incoming tokens to the bottom edge using zero-overhead instant scroll during streaming.
  - Instant user takeover: manual dragging immediately pauses auto-scrolling to allow uninterrupted reading of earlier text.
  - Enhanced "Jump to bottom" / "New messages below" floating action button to smoothly re-engage follow mode.

### Changed
- **Metro DI Architecture Alignment**:
  - Moved dependency bindings from `:app` shell into their respective owning modules (`:core:database`, `:core:datastore`, and `:core:network`) using `@ContributesTo(AppScope::class)` and `@BindingContainer`.
  - Removed unused KSP compiler plugins from `:feature:*`, `:app`, `:core:data`, `:core:datastore`, and `:core:network`, leveraging Metro's native FIR compiler plugin and built-in Circuit codegen.
  - Cleaned up `@ContributesBinding` across repositories by dropping redundant `@Inject` annotations.
  - Removed legacy `@JvmSuppressWildcards` on Circuit factory multibindings in `CircuitProviders`.
  - Removed unused template remnants from initial bootstrap.

## [0.1.0] - 2026-09-10

### Changed
- Relicensed project under the MIT License and added root [`LICENSE`](LICENSE) file.
- Updated [`README.md`](README.md) badges to reflect Kotlin 2.4 and MIT license.

### Added
- **Code Notebook & Library (`:feature:snippet-list`, `:core:data`, `:core:database`)**:
  - Offline-first code snippet management with Room database and SQLite FTS4 full-text search.
  - Automatic recents capture with 50-row deterministic pruning and curated saved snippets.
  - Tag filtering, search bar, and expressive empty states with entry points.
- **Syntax Highlighting Engine (`:core:highlight`)**:
  - Wrapper around `dev.hossain:compose-highlight` as the single library dependency seam.
  - `HiLightThemeRegistry` supporting 8 bundled themes (Tomorrow, Tomorrow Night, Dracula, GitHub Dark/Light, Atom One Dark/Light, Alucard Light).
  - Resilient Degraded Mode (Decision D13) falling back to plain monospace text with user feedback if the WebView engine encounters exceptions.
  - Language detection heuristics with confidence thresholds.
- **AI Coding Assistant & Streaming Chat (`:feature:chat`, `:core:network`)**:
  - Interactive coding tutor supporting Cloudflare AI tutor endpoint and Server-Sent Events (SSE) streaming.
  - Bring Your Own Key (BYOK) support for OpenRouter and OpenCode with dynamic live model discovery and selection.
  - Zero-flicker streaming markdown integration using `multiplatform-markdown-renderer` (`v0.45.0`) with `rememberMarkdownState(retainState = true)`.
  - Defensive AST interception for `codeFence` handling in-flight unclosed code blocks during token streaming.
  - Code block action bar for Copy, Save to Notebook, Open in Editor, and Export Image.
- **Code Snippet Editor & Detail (`:feature:snippet-editor`, `:feature:snippet-detail`)**:
  - Real-time syntax-highlighted code editor with line numbers, font sizing, and language picker.
  - System intent routing for `ACTION_SEND` (text sharing) and `ACTION_VIEW` (opening code files up to 1MB).
- **Styled Image Export (`:core:export`)**:
  - Carbon/Ray.so-style high-resolution code card export with macOS window controls, watermark, and gradient backgrounds (Midnight, Breeze, Sunset, Emerald, Obsidian, Amethyst).
  - Auto-fit natural width calculation (`rememberExportCardWidth`) measuring text with `TextMeasurer` to eliminate horizontal text truncation on long code lines.
  - Decoupled preview viewport (`Modifier.horizontalScroll`) and capture layer (`GraphicsLayer`) for full-fidelity offscreen bitmap rendering.
  - Permissionless sharing via internal `cacheDir/exports/` and Android `FileProvider`.
- **Showcase Gallery (`:feature:showcase`)**:
  - Interactive gallery demonstrating `compose-highlight` themes, language matrices (190+ languages), and deterministic streaming simulation replay with speed controls.
- **Settings & Appearance (`:feature:settings`, `:core:datastore`)**:
  - Theme mode (System, Light, Dark), font size, monospace font family, line numbering, and soft wrap toggles.
  - Open source licenses attribution screen honoring Highlight.js BSD-3 and Apache 2.0 libraries.
- **Architecture & Build Infrastructure**:
  - Strictly enforced 17-module architecture prohibiting feature-to-feature dependencies via `./gradlew checkModuleBoundaries`.
  - Circuit UDF (Unidirectional Data Flow) architecture with Metro compile-time dependency injection.
  - Material 3 Expressive design system with surface container tiers, ambient radial scrims, and wavy progress indicators.
  - Roborazzi screenshot test harness and pure JVM unit test suites across all modules.

### Fixed
- Fixed horizontal clipping in exported code snippet images by calculating natural card width from longest code lines.
- Fixed non-scrollable empty states in snippet list on compact or landscape viewports.
- Fixed UI styling compliance across components to align with Material 3 Expressive guidelines.
- Suppressed `UnsafeOptInUsageError` on WebView startup pre-warming.
- Fixed Circuit composition scope and saver fallback crash during process restoration.
