# M4 — Showcase

**Goal:** Implement the `:feature:showcase` module as an interactive demonstration gallery for `dev.hossain:compose-highlight`.
**Parent:** [`README.md`](README.md) · **Spec:** [`../../specs/2026-09-10-hilight-demo-app-design.md`](../../specs/2026-09-10-hilight-demo-app-design.md) §4, §7
**Status:** Complete
**Preconditions:** M3 merged. (Chat is deferred per user request while backend URL is being prepared).

---

## 1. Scope Fence

### In scope
- **Module:** `:feature:showcase` (replacing placeholder in `:app`).
- **Showcase Header:**
  - Openly credits `dev.hossain:compose-highlight` with version badge (`v0.36.0`).
  - Outbound link buttons for GitHub (`https://github.com/hossain-khan/android-compose-highlight`) and Maven Central (`https://central.sonatype.com/artifact/dev.hossain/compose-highlight`).
- **Showcase Sections (Interactive Explorer):**
  1. **Theme Gallery:**
     - Interactive switcher for all 8 bundled themes (`Tomorrow`, `Tomorrow Night`, `Atom One Dark`, `Atom One Light`, `GitHub Light`, `GitHub Dark`, `Dracula`, `Alucard`).
     - Demonstrates syntax highlighting contrast across light and dark palettes.
  2. **Language Matrix & Explorer:**
     - Curated rich code samples across popular languages: Kotlin, Python, Rust, Swift, Go, TypeScript/JavaScript, JSON, SQL, HTML, C++, Markdown.
     - Instant filter chips / selector.
     - Live highlighted code view.
  3. **Streaming Replay Demo:**
     - Interactive token-by-token code streaming simulation using `StreamingSyntaxHighlightedCode`.
     - Controls: Play / Pause, Restart, and Speed multiplier (1x, 2x, 5x).
     - Live visualization of progressive highlighting.
  4. **Performance & Engine Metrics:**
     - Real-time parse duration (`HighlightResult.timings` or measured duration), token / line count, engine ready state.
     - Safe error handling / degraded mode demo.
- **Notebook Bridge:**
  - "Copy Code" action with snackbar confirmation.
  - "Open in Editor" navigation to `SnippetEditorScreen(seedCode = ...)`.
- **Testing:**
  - `ShowcasePresenterTest` unit tests using Circuit test helpers.
  - Roborazzi screenshot tests covering themes and states.

### Out of scope
- Chat & streaming message history (deferred to subsequent milestone when streaming backend endpoint is ready).
- Image export (Phase 3).
- Macrobenchmark & baseline profiles (Phase 4 final release polish).

---

## 2. Checkpoints

### Checkpoint 4.1: Curated Samples & Feature Dependencies
- Add dependencies to `feature/showcase/build.gradle.kts` (`:core:screens`, `:core:designsystem`, `:core:highlight`, `:core:model`, `:core:data`, test libraries).
- Create `ShowcaseSample` catalog in `:feature:showcase` with rich, idiomatic code samples across major languages (Kotlin, Python, Rust, Swift, Go, TypeScript, JSON, SQL, HTML, Markdown).

### Checkpoint 4.2: Presenter & Circuit UDF
- Create `ShowcaseState` and `ShowcaseEvent` (theme selection, language selection, streaming playback controls, copy, open in editor).
- Implement `ShowcasePresenter` with `@CircuitInject(ShowcaseScreen::class, AppScope::class)`.
- Write unit tests in `ShowcasePresenterTest`.

### Checkpoint 4.3: Showcase UI & Material 3 Expressive Design
- Build `ShowcaseScreen` UI:
  - Header with attribution cards, version chip, and external links.
  - Expressive section tabs: Overview & Themes, Language Matrix, Streaming Replay.
  - Theme switcher bar with instant syntax color update.
  - Language filter row with instant sample update.
  - Streaming player card with progressive rendering and play/pause/speed controls.
  - Engine metrics summary badge (parse duration ms, line count, theme name).
  - Bottom action bar: "Open in Editor", "Copy Code".
- Add `@ThemePreviews` and `@DevicePreviews`.

### Checkpoint 4.4: App Integration & Wiring
- Add `implementation(project(":feature:showcase"))` to `app/build.gradle.kts`.
- Remove placeholder `app/src/main/java/dev/hossain/hilight/circuit/ShowcaseScreen.kt`.
- Run `./gradlew checkModuleBoundaries` to verify feature isolation.

### Checkpoint 4.5: Roborazzi Screenshot Tests & Emulator Verification
- Add Roborazzi screenshot test for `ShowcaseScreen`.
- Run Roborazzi record/verify, format, lint, and assembleDebug.
- Deploy to Pixel emulator and verify live functionality.
