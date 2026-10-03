# Repository Reviewer Guidelines - Snippet

Please enforce the following project-specific conventions and architecture constraints when reviewing pull requests:

## 1. Typography & Punctuation
- **No Em-Dash:** Never use the U+2014 em-dash character; always use a regular dash (`-`) across all code, comments, documentation, release notes, commit messages, and UI strings. Flag any em-dashes immediately.

## 2. Multi-Module Architecture Boundaries
- Features (`:feature:*`) may only depend on `:core:*` modules. Feature-to-feature dependencies are strictly forbidden.
- Screen keys: All Circuit `Screen` keys must live in `:core:screens` and nowhere else.
- Data access: `:core:data` is the only module permitted to interact with the database, datastore, or network.
- Domain models: `:core:model` is pure JVM - no Android, no Compose, no Circuit.
- Highlighting dependency: `:core:highlight` is the ONLY module declaring a direct dependency on `dev.hossain:compose-highlight`. All other modules receive it transitively via `api()`.

## 3. Platform, Namespace & Permissions
- **Permissions:** The app strictly requires `INTERNET` only. Code sharing and export must use `cacheDir` + `FileProvider`. Flag and reject any PR adding additional permissions to `AndroidManifest.xml` (e.g. storage permissions).
- **Namespace:** Kotlin source files must use the `dev.hossain.hilight.*` package namespace (`dev.hossain.codesnippet` is reserved for Application ID).
- **Target SDK / JVM:** Targets `minSdk = 24`, `compileSdk = 37`, `targetSdk = 37`, and Java/JVM 17.

## 4. Circuit UDF & Metro DI
- Presenters:
  - Must annotate with `@CircuitInject`.
  - Must emit an immutable `State` data class with an `eventSink: (UiEvent) -> Unit` property.
  - Presenters must not reference Compose UI nodes or View types.
- UI Composables:
  - Pure functions receiving only `State` and `Modifier`.
  - No direct repository, database, or network access inside UI composables.
- Dependency Injection:
  - Use Metro DI (`@ContributesBinding`, `@ContributesTo(AppScope::class)` with `@BindingContainer`).
  - Scopes: Standardize on `AppScope`, `@ApplicationContext`, `@ActivityKey`, `@WorkerKey`.
  - Built-in Circuit codegen (`enableCircuitCodegen = true`) in Metro FIR compiler plugin; no KSP processors needed for DI or Circuit.

## 5. Error Handling
- Never use bare `.getOrNull()` on `HighlightEngine` `Result`. Every call site must render degraded mode (plain text monospace fallback) or surface user feedback.

## 6. UI & Styling
- Follow Material 3 Expressive guidelines.
- Never hardcode color hexes or raw colors; always use `MaterialTheme.colorScheme.*`.
- Surface container tiers; use `BorderStroke(1.dp, outlineVariant.copy(alpha = 0.35f))` instead of drop shadows.
- Ambient radial scrims belong on **inner containers** (`Row`/`Column`), not outer `Card` modifiers.
- Use semantic `MaterialTheme.shapes.*` tokens for corner radii.
- Every new composable should have `@ThemePreviews`; full-screen composables get `@DevicePreviews`.

## 7. Changelog & PR Hygiene
- Verify that `CHANGELOG.md` is updated under the `[Unreleased]` section for user-facing features, bug fixes, or notable architectural updates, adhering to Keep a Changelog.
