# Snippet - Agent Guidelines

Snippet is a personal code notebook for Android that showcases `dev.hossain:compose-highlight` and ships to Google Play.

For in-depth design guidelines and implementation plans:
- **Features Inventory:** See [`project-resources/docs/FEATURES.md`](project-resources/docs/FEATURES.md)
- **Design Guidelines:** See [`project-resources/docs/DESIGN_GUIDELINES.md`](project-resources/docs/DESIGN_GUIDELINES.md)
- **Implementation Plans:** See [`project-resources/docs/plans/README.md`](project-resources/docs/plans/README.md)
- **Design Spec:** See [`project-resources/docs/specs/2026-09-10-hilight-demo-app-design.md`](project-resources/docs/specs/2026-09-10-hilight-demo-app-design.md)

## Global Constraints

### Identity & Platform
- **Application ID:** `dev.hossain.codesnippet` (Google Play & device identity)
- **Namespace:** `dev.hossain.hilight` (Kotlin source packages)
- **Display Name:** `Snippet`
- **SDK Target:** `minSdk = 24`, `compileSdk = 37`, `targetSdk = 37`
- **Java / JVM:** 17
- **Permissions:** `INTERNET` only (export uses `cacheDir` + `FileProvider`)

### Architecture Rules
- **Multi-module Architecture (19 modules):**
  - Features (`:feature:*`) depend only on `:core:*`. Feature-to-feature dependencies are strictly forbidden and enforced by `./gradlew checkModuleBoundaries`.
  - All Circuit `Screen` keys live in `:core:screens` and nowhere else.
  - `:core:data` is the only module interacting with database, datastore, or network.
  - `:core:model` is pure JVM - no Android, no Compose, no Circuit.
  - `:core:highlight` is the ONLY module declaring a direct dependency on `dev.hossain:compose-highlight`. All other modules receive it transitively via `api()`.
- **Circuit UDF:** Presenters annotate with `@CircuitInject`, emit immutable `State` with `eventSink`. `Ui` composables are pure without repository access.
- **Metro DI:**
  - `@ContributesBinding` for interface implementations (implicit `@Inject`)
  - `@ContributesTo(AppScope::class)` with `@BindingContainer` in core modules for module-owned dependencies
  - Built-in Circuit codegen (`enableCircuitCodegen = true`) in Metro FIR compiler plugin; no KSP processors needed for DI or Circuit
  - Scopes: `AppScope`, `@ApplicationContext`, `@ActivityKey`, `@WorkerKey`
- **Error Handling:** No bare `.getOrNull()` on `HighlightEngine` `Result`. Every call site renders degraded mode or surfaces feedback.

### UI & Styling
- Follow Material 3 Expressive and [`project-resources/docs/DESIGN_GUIDELINES.md`](project-resources/docs/DESIGN_GUIDELINES.md) strictly.
- Never hardcode colors; always use `MaterialTheme.colorScheme.*`.
- Surface container tiers; `BorderStroke(1.dp, outlineVariant.copy(alpha = 0.35f))` instead of shadows.
- Ambient radial scrims on inner containers.
- Every new composable gets `@ThemePreviews`; full-screen composables get `@DevicePreviews`.

### Typography & Content Style
- **No Em-Dash:** Never use em-dash (`—`); always use regular dash (`-`) across all code, comments, documentation, release notes, commit messages, and UI strings.

### Development Workflow
- **Branching & Pull Requests:** Always prefer to create a new dedicated branch (e.g. `feature/<name>` or `fix/<name>`) for feature work or bug fixes, and submit a GitHub Pull Request (using `gh pr create`) instead of pushing directly to `main`.
- **Changelog Maintenance:** Always update [`CHANGELOG.md`](CHANGELOG.md) under the `[Unreleased]` section for user-facing features, bug fixes, or notable architectural updates, adhering to [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).
- **Before Committing / Creating PR:**
  ```bash
  ./gradlew formatKotlin
  ./gradlew lintKotlin
  ./gradlew checkModuleBoundaries
  ./gradlew testDebugUnitTest
  ./gradlew assembleDebug
  ```

