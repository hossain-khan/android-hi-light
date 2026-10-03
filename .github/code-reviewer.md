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

## 3. Circuit UDF & Metro DI
- Presenters:
  - Must annotate with `@CircuitInject`.
  - Must emit an immutable `State` data class with an `eventSink: (UiEvent) -> Unit` property.
  - Presenters must not reference Compose UI nodes or View types.
- UI Composables:
  - Pure functions receiving only `State` and `Modifier`.
  - No direct repository, database, or network access inside UI composables.
- Dependency Injection:
  - Use Metro DI (`@ContributesBinding`, `@ContributesTo(AppScope::class)` with `@BindingContainer`).
  - No KSP processors needed; Metro FIR compiler plugin generates Circuit and DI code.

## 4. Error Handling
- Never use bare `.getOrNull()` on `HighlightEngine` `Result`. Every call site must render degraded mode (plain text monospace fallback) or surface user feedback.

## 5. UI & Styling
- Follow Material 3 Expressive guidelines.
- Never hardcode color hexes or raw colors; always use `MaterialTheme.colorScheme.*`.
- Surface container tiers; use `BorderStroke(1.dp, outlineVariant.copy(alpha = 0.35f))` instead of drop shadows.
- Every new composable should have `@ThemePreviews`; full-screen composables get `@DevicePreviews`.
