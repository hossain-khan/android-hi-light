# HiLight - Design Spec

> **Status:** Approved design, pending implementation plan
> **Date:** 2026-09-10
> **Scope:** A new standalone Android app (`hossain-khan/hilight`) that consumes the published
> `dev.hossain:compose-highlight` artifact and ships to Google Play.

---

## 1. Overview

**HiLight** is a personal code notebook for Android. It ingests code from anywhere on the device - a share
sheet, a text file, a URL, or an AI chat answer - renders it with real syntax highlighting, and lets the user
keep, search, and share it.

It is also, openly, the flagship showcase for the
[`compose-highlight`](https://github.com/hossain-khan/android-compose-highlight) library. Both goals are served
by the same app rather than traded against each other: the library's three composables each own a real screen
where they do real work, and a clearly-labeled Showcase section credits the library and demonstrates its
breadth.

### Goals

1. **Ship to Google Play** as a polished, retained, best-in-class Android app.
2. **Showcase all three library composables** in genuine use, not demo slots.
3. **Follow modern Android practice** end to end - multi-module, Circuit UDF, Material 3 Expressive, adaptive
   layouts, baseline profiles, meaningful test coverage.
4. **Dogfood the library** as a real external consumer, feeding friction back as issues.

### Non-goals

- Replacing the existing `:sample` app in the library repo. `:sample` remains the exhaustive API kitchen sink
  for developers; HiLight is a product for users.
- A code editor / IDE. HiLight authors and reads snippets; it does not compile, run, or lint them.
- Multi-device sync, accounts, or cloud storage. All user data is local.
- Multiplatform. Android only.

---

## 2. Product positioning

### Why not a pure showcase app

Google Play's Spam and Minimum Functionality policy rejects apps that provide little to no functionality or
exist mainly as a demo or marketing vehicle. A gallery of library demos is squarely in that category. The
`:sample` app is the right home for that content, distributed as a GitHub APK.

HiLight instead leads with standalone utility and treats the showcase as a credited, honest section of a real
app. The app is fully useful with the network disabled, which is both good UX and the strongest possible
Minimum Functionality argument.

### Why users keep it

A code *viewer* is transient - share, read, close, forget. Four features convert it into something reopened:

| Feature | Retention role |
| --- | --- |
| Saved snippet library (search, tags) | The core reason to return; makes the app a personal notebook |
| Export as styled image | A reason to return, and every shared image advertises the library's theming |
| Automatic recents | The app is never empty on second launch |
| Persisted appearance settings | Personal investment; makes the theme system a user feature, not a demo |

---

## 3. Decision log

Decisions made during design, with the reasoning that produced them.

- **D1 · Separate repo** - `hossain-khan/hilight`, consuming the published Maven artifact.
  Independent versioning and Play cadence; dogfoods the library exactly as a third party does.
- **D2 · Utility-first app with an honest showcase section.**
  Avoids Minimum Functionality rejection, and retention requires real value.
- **D3 · All four retention features in v1.**
  They share one persistence layer, so marginal cost is low and they reinforce each other.
- **D4 · Keep the full app-template stack** - Circuit, Metro, Retrofit/OkHttp, serialization, WorkManager.
  Proven and owned by the author; networking earns its place via URL import and chat.
- **D5 · Live AI chat is a headline feature**, backed by an existing streaming proxy.
  Truest demonstration of `StreamingSyntaxHighlightedCode`, and real user value.
- **D6 · Backend proxy for LLM auth.**
  Any key embedded in an APK is extractable; a proxy keeps the secret server-side and allows rate limiting
  and revocation.
- **D7 · Notebook-first IA** - every input path lands in the snippet library.
  Gives every feature a shared destination, so nothing is an orphaned demo.
- **D8 · Multi-module architecture** (18 modules).
  Industry-standard separation, pure-JVM fast tests, clean base for feature extension.
- **D9 · `:feature:snippet-list` / `-detail` / `-editor` split into three modules.**
  Requested; forced the `:core:screens` seam, which turned out load-bearing (see D10).
- **D10 · `:core:screens` holds all Circuit `Screen` keys.**
  Lets any feature navigate to any other without a feature-to-feature dependency.
- **D11 · `HighlightThemeProvider` at the app root**, not per screen.
  One WebView for the app lifetime; navigation never re-pays cold start; theme swaps don't rebuild the engine.
- **D12 · Features use HiLight's own `CodeBlock` wrappers**, never the library composables directly.
  Single home for degraded mode, appearance settings, and the screenshot-test seam.
- **D13 · Degraded mode over error screens** when highlighting is unavailable.
  A WebView hiccup must not be fatal to an app that is still useful.
- **D14 · WorkManager left unwired.**
  No honest background job exists; inventing one would be worse than leaving it dormant.
- **D15 · Recents and Saved share one table**, split by `isSaved`.
  "Save" becomes a flag flip that preserves id, tags, and provenance instead of duplicating a row.
- **D16 · Chat repository emits accumulated text**, not deltas.
  Keeps segment parsing a pure idempotent function of one string; the presenter holds no concatenation state.
- **D17 · Spec lives in `resources/specs/`, not `docs/`.**
  `docs/` is the published Zensical site source with no exclude config, so internal specs would become
  public pages.

### Deferred / open

- **O1** - Proxy transport specifics (SSE framing vs chunked NDJSON, error envelope, rate-limit headers).
  Abstracted behind `ChatApi` so the concrete shape is an implementation detail.
- **O2** - Whether the proxy retains prompts. Materially affects the Data Safety declaration; **not retaining
  is strongly preferred** because "transient processing, not linked to identity" is both honest and far simpler
  paperwork.
- **O3** - Play listing assets: icon, feature graphic, screenshots, short/full description. The library repo's
  `resources/logo/` and `resources/icon/` are a starting point but HiLight needs its own identity.
- **O4** - Whether chat history persistence ships in v1. Currently in scope; flagged as the most cuttable item.

---

## 4. Information architecture

**App ID:** `dev.hossain.hilight` · **minSdk:** 24 · **targetSdk:** 36

### Top-level destinations

**① Snippets** (home) - one list with two sections, `Recents` (auto-captured, pruned) and `Saved` (curated).
Search plus language and tag filter chips. FAB → new snippet. Expressive empty state on first launch offering
the three ways in: paste, import URL, or ask chat.

**② Chat** - message list using the asymmetric bubble shapes from the design guidelines. Assistant answers
interleave prose and fenced code; code renders through the streaming composable as tokens arrive. Each
completed code block offers **Save as snippet**, **Copy**, and **Report**. Auto-scroll follows the stream and
freezes the instant the user drags up, with a "Jump to bottom ↓" pill.

**③ Showcase** - openly labeled. Header credits the library with links to GitHub and Maven Central. Contains
the theme gallery, language explorer (190+ languages), a streaming replay demo with speed control, and the
performance comparison.

**④ Settings** - appearance (theme mode, light/dark theme pair, font size, monospace family, line numbers,
soft wrap), about, privacy policy, OSS licenses.

### Pushed screens

- **`SnippetDetail`** - static highlighted block, copy, export image, edit, delete.
- **`SnippetEditor`** - `SyntaxHighlightedTextEditor`, language picker, title, tags.

### Ingestion paths

All land in the snippet library:

- `ACTION_SEND` `text/plain` - share target from any app
- `ACTION_VIEW` `text/*` - open a code file from a file manager
- URL import - GitHub / gist / raw URLs
- Chat "Save as snippet"
- Hand-authored via the editor

### Composable mapping

| Library composable | Where it lives |
| --- | --- |
| `SyntaxHighlightedCode` | Snippet detail, share-target preview, chat's settled blocks, showcase |
| `StreamingSyntaxHighlightedCode` | Chat (live), URL import (progressive), showcase replay |
| `SyntaxHighlightedTextEditor` | Snippet editor |

### Adaptive behaviour

| Breakpoint | Layout |
| --- | --- |
| Compact (< 600dp) | Bottom navigation, single scrolling column |
| Medium (600–839dp) | `GridCells.Adaptive(minSize = 320.dp)` snippet grid |
| Expanded (≥ 840dp) | Navigation rail + `ListDetailPaneScaffold` two-pane; wider chat reading column |

Snippet card → detail uses `Modifier.sharedBounds` keyed `SnippetCardKey(id)`, with a defensive check that a
shared transition scope is active so deep links and previews fall back cleanly.

---

## 5. Module architecture

### Build logic

An included `build-logic` build supplies convention plugins so that a feature module's build file is roughly
six lines: `hilight.android.application`, `hilight.android.library`, `hilight.android.library.compose`,
`hilight.android.feature`, `hilight.jvm.library`, `hilight.android.room`.

### Module graph - 18 modules

`build-logic` is an included build, not counted as a module.

```text
:app
  Application (WebView pre-warm) · MainActivity · root HighlightThemeProvider
  NavigableCircuitContent · Metro graph aggregation · intent routing
  The only module that sees all features.

:feature:snippet-list      list, search, filter chips, empty state
:feature:snippet-detail    static block, copy, export, delete
:feature:snippet-editor    editor, language picker, tags
:feature:chat              streaming answers, report action
:feature:showcase          theme gallery, language explorer, replay, perf
:feature:settings          appearance, about, licenses

:core:screens        all Circuit Screen keys (@Parcelize), and nothing else
:core:model          pure JVM - Snippet, ChatMessage, MessageSegment, parseSegments(), IntentParser
:core:data           repositories over database + datastore + network
:core:database       Room - SnippetDao, entities, FTS4 search table
:core:datastore      AppearanceSettings persistence
:core:network        Retrofit/OkHttp - ChatApi (streaming), SnippetFetchApi
:core:highlight      the ONLY module depending on compose-highlight, re-exported via api().
                     Owns CodeBlock/StreamingCodeBlock wrappers, degraded mode,
                     appearance→HighlightTheme mapping, and the provider wrapper.
:core:designsystem   HiLightTheme, Type, AmbientScrim, ExpressiveEmptyState, JumpToBottomPill,
                     SnippetCard, LanguageChip, TagChipRow, LanguagePickerSheet,
                     @ThemePreviews / @DevicePreviews
:core:export         SnippetImageExporter (shared by detail and chat)
:core:testing        fakes, fixtures, sample snippets, Circuit presenter test helpers

:benchmark           Macrobenchmark - startup tracking and Baseline Profile generation
```

### Dependency rules

- Features depend only on `:core:*`. **A feature-to-feature dependency fails the build** - enforced by a
  Gradle check, not documentation.
- `:core:data` is the only module touching database, network, or datastore.
- `:core:model` depends on nothing, so its tests run in milliseconds with no Android runtime.
- Every module except `:core:highlight` receives the library transitively via `api(libs.compose.highlight)`,
  making version bumps and breaking-change reactions a one-file change.

### Circuit shape per feature

Each feature contributes a `Presenter` producing an immutable `State` with an `eventSink`, and a `Ui`
composable that is pure - no repository access. Metro contributes the factories. Screen keys live in
`:core:screens`:

```kotlin
@Parcelize data object SnippetListScreen : Screen
@Parcelize data class SnippetDetailScreen(val id: Long) : Screen
@Parcelize data class SnippetEditorScreen(val id: Long? = null, val seedCode: String? = null) : Screen
@Parcelize data object ChatScreen : Screen
```

This is what makes chat's "Save as snippet" possible - it navigates with
`SnippetEditorScreen(seedCode = block.code)` without knowing the editor module exists.

### The root-provider decision (D11) in detail

The library's KDoc recommends one `HighlightThemeProvider` per screen. HiLight deliberately deviates: nearly
every destination renders code, and the provider creates its engine with an unkeyed
`remember { HighlightEngine(...) }`. Root placement therefore means:

- **One WebView for the app lifetime.** Navigation never re-pays the ~120–180ms cold start. The library
  measures ~224ms vs ~866ms for 17 blocks with versus without a provider.
- **Theme switching is instant.** Because the engine is not keyed on theme, changing the stored theme id is a
  recomposition, not a WebView rebuild.
- **Cost:** ~1–2MB heap held while backgrounded. Correct for this app; wrong for an app with one incidental
  code screen.

Two consequences:

1. The provider short-circuits under `LocalInspectionMode`, providing themes but no engine. **IDE previews of
   code screens render unhighlighted plain text** - expected, not a bug. Preview fixtures should supply a
   pre-built `AnnotatedString` where visual fidelity matters.
2. `WebViewCompat.startUpWebView()` is called in `Application.onCreate()` to pre-warm the renderer process.

---

## 6. Data model

### Room schema (`:core:database`)

```kotlin
@Entity("snippets")
data class SnippetEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val title: String,
  val code: String,
  val language: String?,         // null → auto-detected
  val detectedLanguage: String?, // what the engine guessed
  val source: SnippetSource,     // SHARED, FILE, URL, CHAT, AUTHORED
  val sourceUrl: String?,
  val isSaved: Boolean,          // false = Recents, true = Saved
  val createdAt: Long,
  val updatedAt: Long,
  val lastViewedAt: Long,
)

@Entity("tags")           TagEntity(id, name)
@Entity("snippet_tags")   SnippetTagCrossRef(snippetId, tagId)   // normalized, read via @Relation
@Fts4(contentEntity = SnippetEntity::class)  SnippetFts(title, code)
```

**Recents and Saved are one table split by `isSaved`.** The Recents query orders by `lastViewedAt` and prunes
to the newest 50; Saved never prunes and orders by `updatedAt`. Saving is a flag flip, so a promoted recent
keeps its id, tags, and provenance. FTS4 with `contentEntity` lets Room maintain the index via triggers, so
search is a single JOIN with no manual sync.

Chat history persists to a `chat_messages` table (see **O4**).

### DataStore (`:core:datastore`)

`AppearanceSettings` - theme mode (`SYSTEM` / `LIGHT` / `DARK`), light theme id, dark theme id, font size,
monospace family, show line numbers, soft wrap.

---

## 7. Data flows

### Appearance → root provider

`SettingsRepository.settings: Flow<AppearanceSettings>` is collected once in `MainActivity` and drives both
`HiLightTheme` and the root `HighlightThemeProvider`. `:core:highlight` maps a persisted theme id to a
`HighlightTheme` via the library's generated theme registry, falling back to the bundled Tomorrow pair and
resetting the stored id if resolution fails.

### Chat: stream → segments → UI

```text
ChatApi (streaming)  →  ChatRepository.send(prompt): Flow<String>   // ACCUMULATED text
                     →  Presenter: parseSegments(accumulated) → List<MessageSegment>
                     →  Ui: Prose → Text  ·  Code → CodeBlock / StreamingCodeBlock
```

`MessageSegment` is `Prose(text)` or `Code(text, language, isComplete)`. `parseSegments(partial: String)` is a
pure function that must handle an **unterminated fence** - that is the still-streaming block.

**Known risk.** The natural design renders `isComplete = false` through the streaming composable and
`isComplete = true` through the static one, but swapping composables mid-message risks a visible re-highlight
flash because the static composable starts its own async highlight. **Mitigation:** keep the streaming
composable mounted for the whole message and swap only after the message is finalized and persisted, verified
against Dejavu recomposition tests. If a flash remains, do not swap at all - the streaming composable handles
settled input correctly.

The accumulated text is persisted on each emission, so process death mid-stream leaves a partial-but-labeled
message rather than a hole.

### Ingestion and auto-detection

`ACTION_SEND` / `ACTION_VIEW` → a pure `IntentParser` in `:core:model` → `SnippetDraft`. Language is
pre-selected using the library's own `highlightAuto` / `AutoHighlightResult`, so the user usually never picks a
language. Low-confidence detection falls back to plain text with the picker surfaced.

URL import rewrites GitHub `blob` URLs to `raw` and streams the body progressively through the streaming
composable.

### Export as image

An **Export preview bottom sheet**, not a silent capture. The user sees the exact card and can switch theme and
padding before sharing. Implementation: `rememberGraphicsLayer()` + `Modifier.drawWithContent { record(...) }`
→ `toImageBitmap()` → PNG in `cacheDir` → `FileProvider` URI → `ACTION_SEND`. The sheet also solves the
awkward part of offscreen capture - content must be composed and measured to render - by making the thing on
screen be the thing captured.

---

## 8. Failure handling

### Degraded mode (D13)

HiLight's entire value routes through a WebView-backed engine, and `HighlightException.WebViewInitFailed` is
real on devices where Android System WebView is disabled, mid-update, or absent. `:core:highlight` wraps every
call and defines one degraded mode: **plain monospace text, correctly sized and wrapped, with a dismissible
inline notice** - "Syntax colors unavailable on this device." Code remains readable, copyable, savable, and
exportable. Every feature keeps working.

Every engine call returns `Result<T>` with a sealed `HighlightException`, handled by subtype:

| Failure | Response |
| --- | --- |
| `WebViewInitFailed` | App-wide degraded mode, logged once |
| `Timeout` (>5s) | Almost always an oversized paste - plain text with a "Highlight this anyway" retry |
| `JsExecutionFailed` / `HtmlParseFailed` | Per-block fallback to plain text; rest of the screen unaffected |
| `ThemeNotFound` | Fall back to the bundled Tomorrow pair and reset the stored theme id |

**Codebase rule: no bare `.getOrNull()` on an engine `Result`.** Every call site either renders the fallback or
surfaces something. Silent empty states are how this class of app rots.

### Chat failures

A stream dying **mid-answer** is the important case. Partial content is never discarded - it stays rendered,
marked incomplete, with **Retry** and **Copy** available. Distinct, honest messages for offline, `429`
(rate-limited, with a retry hint), `5xx`, and timeout. A generic "Something went wrong" is explicitly rejected.
The stream is scoped to survive brief backgrounding.

### URL import failures

- Size cap (~1MB) checked before buffering, so a large file cannot OOM the app.
- Content-type check with a specific message when a URL returns an HTML page instead of source - the common
  mistake, and "this looks like a web page, not a code file" beats a parse error.
- 404, redirect loops, and non-UTF-8 handled distinctly.

### Offline posture

Snippets, editor, detail, export, showcase, and settings are **fully offline** - the engine is local and themes
are bundled assets. Only chat and URL import need network; those surfaces show a disabled state with the reason
inline, never a crash and never a hanging spinner.

---

## 9. Google Play requirements

Not incidental work - this is what "release to Play" actually costs.

- **Privacy policy** - hosted URL required in App content. Must disclose that chat prompts leave the device and
  reach an LLM provider via the proxy.
- **Data Safety form** - declare user-generated content (prompt text) collected and transmitted, and whether
  the proxy retains it. See **O2**.
- **Generative AI requirements** - Play requires apps with user-facing generative AI to give users a way to
  report or flag offensive AI output. Chat messages therefore need a **Report** action wired to something real,
  and the proxy should apply server-side moderation. Cheap now, expensive to retrofit under a rejection.
- **Permissions: `INTERNET` only.** Export uses `cacheDir` + `FileProvider`, so no storage permission.
- **Content rating** questionnaire; target SDK current (36); minSdk 24 matching the library.
- **OSS licenses screen** - Compose, Circuit, Metro, Highlight.js (BSD-3), Retrofit, OkHttp, Room. Highlight.js
  attribution is both a license obligation and good manners.

---

## 10. Testing strategy

### Pure JVM (`:core:model`)

Fast, and where the real bugs are. `parseSegments` gets exhaustive cases: fence with and without a language,
unterminated fence, backticks inside code, inline code, CRLF. Plus a **property test over every prefix** of a
complete answer - no prefix may crash, and already-settled segments must never change as more text arrives.
That single property covers the whole class of streaming-parse bugs. `IntentParser` and URL rewriting likewise.

### Presenters

Circuit `presenter.test {}` with Turbine and fakes from `:core:testing`; no Compose runtime. Cover
loading → content → empty, save flip preserving id, streaming accumulation, mid-stream failure retaining
partial text, and retry.

### DAO

Instrumented with an in-memory Room database. FTS4 search and the Recents pruning query must run on real
SQLite; Robolectric's differs enough to give false confidence.

### Screenshot (Roborazzi)

This is what actually enforces the design guidelines - container tiers, borders instead of shadows, empty
states, and light/dark across compact/medium/expanded become diffable rather than aspirational. Design-system
components plus one screenshot per screen state. Requires the `CodeBlock` test seam (D12) to inject
pre-highlighted `AnnotatedString` fixtures, since no WebView runs under Robolectric.

### Instrumented recomposition (Dejavu)

The library already uses Dejavu. Chat is HiLight's highest-risk surface for runaway recomposition during
streaming and gets the same treatment.

### Macrobenchmark (`:benchmark`)

Startup tracking plus **Baseline Profile generation**. For a WebView-cold-start app this is a measurable win,
not box-ticking.

---

## 11. Release phasing

Adaptive layouts and shared elements sit early on purpose - retrofitting a two-pane structure onto single-pane
screens is expensive, so the shells are built right the first time.

**Phase 0 · Bootstrap** - *no Play track.*
Repo from the app template, `build-logic` convention plugins, 18-module skeleton, CI + Kover + signing,
Play listing draft.

**Phase 1 · Utility loop** - *Internal testing.*
Share target → detail → save. List with Recents/Saved, search, and filters. Editor. Appearance settings.
Degraded mode. Adaptive shells.

**Phase 2 · Chat** - *Closed testing.*
Streaming answers, segment rendering, report action, privacy policy, Data Safety form.

**Phase 3 · Sharing** - *Open testing.*
Export-as-image sheet, URL import.

**Phase 4 · Polish** - *Production.*
Showcase area, shared element transitions, baseline profile, full screenshot suite.

Phase 1 is independently releasable: a working offline code notebook with no AI surface, which is the safest
thing to put in front of Play review first. Chat arrives once there is already a real app around it.

---

## 12. Dogfooding feedback loop

HiLight is the first serious external consumer of `compose-highlight`, so friction found here goes back as
issues on the library repo. Already identified during design:

1. **Document long-lived root providers.** The current KDoc recommends one provider per screen; an app-lifetime
   root provider is a legitimate and better pattern for code-centric apps, with the heap trade-off stated.
2. **Three `remember*` hooks are unexercised by `:sample`** - `rememberHighlightedCode`,
   `rememberStreamingHighlightedCode`, and `rememberSyntaxHighlightedEditorValue`. HiLight's `CodeBlock`
   wrapper is likely to want `rememberHighlightedCode` directly, making it the first real test of that API.
3. **Degraded-mode ergonomics.** If wrapping `Result` failures into a plain-text fallback proves repetitive,
   that may belong in the library as an opt-in parameter.
