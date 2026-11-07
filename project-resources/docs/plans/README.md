# HiLight - Implementation Plan Index

> **For agentic workers:** Each milestone file is a scope contract, not a step-by-step task list.
> Before starting a milestone, write its detailed task breakdown (TDD steps with real code) using
> `superpowers:writing-plans` against the actual repo - the milestone file tells you *what* and
> *what not*, the just-in-time breakdown tells you *how*.

**Goal:** Ship HiLight, a personal code notebook for Android that showcases `dev.hossain:compose-highlight`,
to Google Play.

**Spec:** [`../specs/2026-09-10-hilight-demo-app-design.md`](../specs/2026-09-10-hilight-demo-app-design.md)
- the plan argues from the spec; read both.

**Target repo:** `hossain-khan/hilight` (does not exist yet; M0 creates it)

**Template:** [`hossain-khan/android-compose-app-template`](https://github.com/hossain-khan/android-compose-app-template)
- Circuit 0.38.0 + Metro 1.4.3, **single-module**, AGP 9.4.0, Kotlin 2.4.20

---

## Why milestones are coarse

Four milestones cover Phase 0 and Phase 1. Phases 2-4 are deliberately unplanned: they get their
milestone files after M3 lands, informed by the [Learned during implementation](#learned-during-implementation)
section below. Planning four phases ahead produces plans that are wrong by the time they are read.

Coarse does not mean vague. Each milestone file states its scope fence and which decisions the
implementer is authorised to make alone. Ambiguity is a defect; deferral is a design choice.

## Milestones

| ID | Phase | Play track | Scope | Status |
| --- | --- | --- | --- | --- |
| [M0](M0-bootstrap.md) | 0 | none | Repo, `build-logic`, 17-module graph, CI, walking skeleton, Play draft | Complete |
| [M1](M1-data-foundation.md) | 1 | none | `:core:model`, `:core:database`, `:core:datastore`, `:core:data` | Complete |
| [M2](M2-presentation-foundation.md) | 1 | none | `:core:designsystem`, `:core:highlight`, themed shell, Roborazzi harness | Complete |
| [M3](M3-utility-loop.md) | 1 | **Internal testing** | Snippet list / detail / editor / settings, intent routing | Complete |
| [M4](M4-showcase.md) | 4 (pulled forward) | **Internal testing** | Showcase gallery, theme switcher, language matrix, streaming replay | Complete |
| [M5](M5-chat-and-streaming.md) | 2 | Closed testing | Chat, streaming, Cloudflare API, BYOK (OpenRouter & OpenCode), markdown renderer | Complete |
| [M6](M6-github-gist-integration.md) | 3 | Open testing | GitHub Gist Integration (Retrofit, Room cache, PAT auth, multi-file viewer, CRUD, import/export) | Complete |

**Ordering is strictly sequential.** Each milestone's preconditions name the milestones that must be
merged first. Nothing in M0-M3 is parallelisable across milestones; work *within* a milestone is
parallelisable at the checkpoint boundaries listed in each file.

---

## Spec corrections

Reading the actual template and the library's real API turned up five places where the spec is wrong.
**The values below win; the spec will be amended.**

- **There is no theme registry in the library.** The spec says `:core:highlight` resolves a persisted
  theme id "via the library's generated theme registry." It does not exist. The real API is eight
  bundled themes as discrete factory functions - `HighlightTheme.tomorrow()`, `tomorrowNight()`,
  `atomOneDark()`, `atomOneLight()`, `githubLight()`, `githubDark()`, `draculaDark()`,
  `alucardLight()` - plus `fromAsset()` / `fromCss()` / `fromColorMap()`. No lookup by name or id.
  **HiLight builds its own `HiLightThemeRegistry`** in M2, and offers it upstream as a library gap
  (see [M2](M2-presentation-foundation.md#feedback-owed-to-compose-highlight)).
- **`targetSdk` is 37, not 36.** The template is on `compileSdk`/`targetSdk` 37. Target the newest; the
  library's own 36 is lag, not a constraint.
- **Phase 0 creates 17 modules, not 18.** A Macrobenchmark module needs a real app to measure and a
  `com.android.test` plugin, neither of which exists at bootstrap. `:benchmark` is created in M6
  (Phase 4), where baseline profiles already live.
- **`:core:model` grows across phases.** The spec lists `MessageSegment` and `parseSegments()` there,
  but those serve chat (Phase 2). M1 builds only what Phase 1 needs. YAGNI.
- **M0 owns `:core:screens`,** not M1. The walking skeleton needs navigation keys, so it is the one
  module that is not a stub after bootstrap.

`minSdk` also needed a call, and the spec's value stands: **minSdk 24**, overriding the template's 28. The
library requires 24 (`androidx.webkit`) and its `:sample` ships at 24, so it is proven. Raising a
minSdk later is trivial; lowering it is not.

---

## Global constraints

Every milestone's requirements implicitly include this section. Values are exact.

### Identity

- Application ID: `dev.hossain.hilight`
- Namespace root: `dev.hossain.hilight`
- Display name: `HiLight` (one word - see the M0 gotcha about `setup-project.sh`)
- Initial version: `versionCode = 1`, `versionName = "0.1.0"`

### Platform

- `minSdk = 24` · `compileSdk = 37` · `targetSdk = 37`
- Java/Kotlin JVM target 17
- Gradle 9.3.1+ (required by AGP 9.4.0)
- Permissions: **`INTERNET` only.** Export uses `cacheDir` + `FileProvider`; no storage permission.

### Library

- `dev.hossain:compose-highlight:0.36.0`
- Declared in **`:core:highlight` only**, exposed via `api()`. A `compose-highlight` import in any
  other module is a defect - that single seam is what makes version bumps a one-file change (D12).

### Build hygiene

- `allWarningsAsErrors = true` stays on. The template sets it deliberately: it is what catches Compose
  UI usage inside Circuit presenters.
- Format and lint before every commit: `./gradlew formatKotlin lintKotlin`
- Kover release rule `minBound(50)` stays. The template's exclusion block (Metro factories, Circuit
  codegen, `*ScreenKt*`, `@Composable`-annotated) moves into a convention plugin in M0 rather than
  being duplicated per module.

### Architecture

- Features depend only on `:core:*`. A feature-to-feature project dependency **fails the build** -
  enforced by a Gradle task in M0, not by documentation.
- All Circuit `Screen` keys live in `:core:screens` and nowhere else (D10).
- `:core:data` is the only module touching database, datastore, or network.
- `:core:model` depends on nothing - no Android, no Compose, no Circuit.
- Circuit shape: `@CircuitInject`-annotated presenter returning immutable state with an `eventSink`,
  plus a pure `Ui` composable that takes no repository.

### Code rules

- **No bare `.getOrNull()` on a `HighlightEngine` `Result`.** Every call site either renders the
  degraded fallback or surfaces something. Silent empty states are how this class of app rots.
- No API key, token, or secret in the APK (D6). The chat proxy base URL may live in
  `local.properties` → `buildConfigField`, following the template's `SERVICE_API_KEY` pattern; the
  credential itself never leaves the server.
- Every new composable gets `@ThemePreviews`; every full-screen composable also gets
  `@DevicePreviews`. Non-negotiable - see `DESIGN_GUIDELINES.md`.
- New modules use `src/main/kotlin/`, not the template's `src/main/java/`.

### Design

`STANDARD_DESIGN_GUIDELINES.md` is copied into the HiLight repo in M0 and is binding: surface
container tiers, `BorderStroke(1.dp, outlineVariant.copy(alpha = 0.35f))` instead of shadows, ambient
radial scrims on the *inner* container, wavy indicators for in-flight work and static for settled
metrics, expressive empty states everywhere a list can be empty.

---

## Module graph (19 modules)

```text
:app                       shell, root HighlightThemeProvider, Metro graph, intent routing
:feature:snippet-list      :feature:snippet-detail      :feature:snippet-editor
:feature:chat              :feature:showcase            :feature:settings        :feature:gist
:core:screens   :core:model      :core:data     :core:database   :core:datastore
:core:network   :core:highlight  :core:designsystem   :core:export   :core:testing
:benchmark                 Macrobenchmark & Baseline Profile generation
```

Modules outside a milestone's scope are created as empty compiling stubs in M0 and filled in by the
milestone that owns them. A stub is a `build.gradle.kts` plus an empty `src/main/kotlin/` package -
it must compile and must not be referenced by anything yet.

---

## Definition of done, globally

A milestone is not done until all of these pass from a clean checkout:

```bash
./gradlew clean build            # compiles, unit tests, lint, kover
./gradlew lintKotlin             # ktlint via kotlinter
./gradlew checkModuleBoundaries  # feature-to-feature dependency ban (added in M0)
```

Plus the milestone's own commands, listed in its file. "Tests pass" is not a done condition; the
literal command and its expected result are.

---

## Learned during implementation

Append findings here as milestones land. This is the input to planning M4-M6 - not a changelog, but
the things that would have changed the plan had we known them.

### M0 · Bootstrap
- **`minSdk = 24` was kept.** Requiring adaptive icon resources to be qualified in `mipmap-anydpi-v26/` (leaving legacy PNGs for API 24-25) and annotating `ComposeAppComponentFactory` with `@RequiresApi(Build.VERSION_CODES.P)`.
- **`checkModuleBoundaries` implementation:** Implemented as a root Gradle verification task inspecting all `:feature:*` subprojects' `configurations` for `ProjectDependency` targeting another `:feature:*` module, wired into subproject `check` tasks. Proven to fail on violations with an explicit remediation hint pointing to `:core:screens` and D10.
- **Worker multibinding:** Kept a lightweight `NoOpWorker` in `:app:work` satisfying Metro's assisted factory multibinding for `AppWorkerFactory` without scheduling unnecessary work.
- **AGP 9.4 & Kover:**
  - `com.android.build.api.dsl.CommonExtension` is non-generic in AGP 9.
  - `namespace` is required on all Android libraries; the `hilight.android.library` convention plugin automatically sets a default namespace derived from the project path if null.
  - Kover variant verification must be enclosed in `afterEvaluate` so that Android variants exist prior to Kover's variant rule registration.
- **Circuit 0.38.0 screen keys:** Because Circuit `Screen` extends `CircuitSaveable` rather than `android.os.Parcelable` directly, screen keys using `@Parcelize` must explicitly specify both: `data object MyScreen : Screen, Parcelable`.

### M1 · Data foundation
- **Room 2.7.0 required for KSP2:** Room 2.6.1 triggered `java.lang.IllegalStateException: unexpected jvm signature V` under KSP 2.3+ for `suspend` query methods returning `Unit`. Upgrading to Room 2.7.0 resolved this cleanly.
- **Recents pruning trigger:** Runs deterministically on `SnippetRepository.saveSnippet()` when `isSaved = false`, deleting the oldest unsaved entries past the 50-row limit via `pruneRecents(50)`.
- **FTS4 external content table:** Configured with `@Fts4(contentEntity = SnippetEntity::class)`. Room automatically registers SQLite triggers (`BEFORE_UPDATE`, `BEFORE_DELETE`, `AFTER_UPDATE`, `AFTER_INSERT`) ensuring zero manual index maintenance.
- **`IntentParser`:** Primitives-only signature (`action`, `mimeType`, `text`, `fileName`, `subject`) successfully extracted drafts without importing `android.content.Intent`, keeping `:core:model` strictly JVM.
- **Test fixtures in `:core:testing`:** Provides `FakeSnippetDao`, `FakeSettingsRepository`, and `sampleSnippets` (`sampleKotlinSnippet`, `samplePythonSnippet`, `sampleJavaScriptSnippet`, `sampleRustSnippet`) ready for M2 and M3 consumers.

### M2 · Presentation foundation
- **Robolectric DefaultSdkPicker with `compileSdk = 37`:** Robolectric 4.16.1 fails with `IllegalArgumentException: DefaultSdkPicker` when running against compileSdk 37 unless explicitly configured. Applied `@Config(sdk = [35], qualifiers = RobolectricDeviceQualifiers.Pixel7)` across all Robolectric test fixtures.
- **Roborazzi unit test manifest:** Android library modules running Compose tests under Robolectric must include `debugImplementation(libs.androidx.ui.test.manifest)` to supply `ComponentActivity`.
- **`WebViewStartUpConfig` constructor in `androidx.webkit:1.17.0`:** The builder constructor requires an `Executor` parameter (`WebViewStartUpConfig.Builder(executor).build()`).
- **Strict library isolation:** `compose-highlight` is strictly isolated to `:core:highlight` via `api(libs.compose.highlight)`. Zero leakage across `:app`, `:core:*`, or `:feature:*`.
- **Theme registry:** Built `HiLightThemeRegistry` supporting 8 stable theme IDs (`"tomorrow"`, `"tomorrow-night"`, `"atom-one-dark"`, `"atom-one-light"`, `"github-light"`, `"github-dark"`, `"dracula-dark"`, `"alucard-light"`), resolving to `Tomorrow` / `Tomorrow Night` fallbacks on unknown IDs and triggering persisted setting reset.
- **Language detection threshold:** Constant `CONFIDENCE_THRESHOLD = 0.50f` accurately discriminates unambiguous code samples while allowing degraded fallback to language picker on ambiguous or short text.
- **Degraded mode verification:** `CodeBlock` cleanly renders an inline dismissible warning banner and plain monospace code when WebView is unavailable or encounters parsing exceptions. Verified both through Roborazzi screenshot test (`code_block_degraded.png`) and on running Pixel AVD.

### M3 · Utility loop
- **Intent handling & stream reading cap:** Added a 1MB stream size cap (`MAX_FILE_BYTES = 1_048_576L`) in `IntentHandler` when reading `ACTION_VIEW` streams via `ContentResolver` to prevent memory exhaustion and handle non-UTF-8 files gracefully.
- **Computed `isDirty` in SnippetEditor:** Maintained `isDirty` as a computed state rather than an async mutable state to eliminate race conditions between initial seed code propagation and user typing.
- **Instant appearance reactivity:** Integrated `SettingsRepository` directly with `MainActivity` root `HiLightHighlightProvider` and Compose `HiLightTheme` - all theme mode changes (`SYSTEM`, `LIGHT`, `DARK`), palette selections, font sizing, line numbering, and soft wrap reflect instantly with zero restarts.
- **OSS licenses attribution:** Surfaced full legal attributions on a dedicated `OssLicensesScreen` with Highlight.js BSD-3 licence text and Apache 2.0 attributions for compose-highlight, Compose, Circuit, Metro, Retrofit, OkHttp, and Room.

### M4 · Showcase
- **Interactive theme & language matrix:** Allowed immediate live previews across all 8 bundled themes and over 190 Highlight.js supported languages without re-initializing the underlying WebView engine.
- **Streaming simulation replay:** Built dynamic replay controls with adjustable character streaming speeds to showcase real-time token highlighting deterministically without relying on active network connections.

### M5 · Chat, Streaming & Markdown
- **Resilient SSE chunk ingestion:** Accommodated diverse streaming formats across Cloudflare Workers AI (`response`), OpenRouter (`choices[0].delta.content`), and OpenAI-compatible gateways with graceful error handling for 429 rate limits.
- **BYOK dynamic model discovery:** Added live model fetching for OpenRouter (`/api/v1/models`) and OpenCode (`/v1/models`), allowing users to dynamically inspect and select available models for their accounts.
- **Zero-flicker streaming markdown integration:** Upgraded from plain regex chunk segmentation to `multiplatform-markdown-renderer` (`v0.45.0`) with `rememberMarkdownState(retainState = true)`. Intercepts `codeFence` AST nodes to handle in-flight unclosed fences seamlessly during live LLM token streaming.
- **Styled code export (`:core:export`):** Implemented high-resolution code card rendering with custom padding, theme selections, and secure sharing via Android's `FileProvider` without requesting external storage permissions.

---

## Feedback owed to `compose-highlight`

HiLight is the first serious multi-module external consumer of the library. Friction found here goes
back as issues on `hossain-khan/android-compose-highlight`. Already identified, before any code:

1. **Document long-lived root providers.** The KDoc recommends one `HighlightThemeProvider` per
   screen; an app-lifetime root provider is better for code-centric apps, with the ~1-2MB heap
   trade-off stated (D11).
2. **Three `remember*` hooks are unexercised by `:sample`** - `rememberHighlightedCode`,
   `rememberStreamingHighlightedCode`, `rememberSyntaxHighlightedEditorValue`. M2's `CodeBlock`
   wrapper will be the first real test of `rememberHighlightedCode`.
3. **Degraded-mode ergonomics.** If wrapping `Result` failures into a plain-text fallback proves
   repetitive in M2, that belongs in the library as an opt-in parameter.

## Product risk surfaced during planning

**O5 - overlap with CodeMateX.** The library's README states that `compose-highlight` is already used in
the Play-released [CodeMateX](https://play.google.com/store/apps/details?id=dev.hossain.codematex) app
(`dev.hossain.codematex`), in "the app's code block settings." That is the extent of what the README
says - what CodeMateX actually does was not investigated during planning.

Two things follow, and they pull in opposite directions:

- The spec's framing of HiLight as "the first serious external consumer of `compose-highlight`" needs
  qualifying. It is fair to call HiLight the first *multi-module* consumer and the first to exercise
  `rememberHighlightedCode`, but not the first consumer outright.
- **If CodeMateX includes an AI chat surface, M4 overlaps a shipped app from the same developer.** Play
  does not prohibit that, but it affects positioning, store listing copy, and whether chat is the right
  headline feature. Worth resolving before M4, not before M0.

## Open spec items

None of these blocks M0-M3.

- **O2** - does the proxy retain prompts? Decides the Data Safety declaration. Needed before M4.
- **O4** - chat history persistence in v1? Needed before M4.
- **O1** - proxy transport framing (SSE vs chunked NDJSON). Needed before M4.
- **O3** - Play listing assets (icon, feature graphic, screenshots). Needed before M3 ships to
  Internal testing; a placeholder icon is acceptable for the draft in M0.
