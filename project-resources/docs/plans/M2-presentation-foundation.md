# M2 · Presentation foundation

> **Phase 1** · Play track: none · Preconditions: **M0, M1 merged**
> **Read first:** [`README.md`](README.md) global constraints · [`../DESIGN_GUIDELINES.md`](../DESIGN_GUIDELINES.md) ·
> [spec §5 root-provider decision](../specs/2026-09-10-hilight-demo-app-design.md) · spec §8 Failure handling

**Goal:** Real syntax-highlighted code on screen, inside a real Material 3 Expressive theme, with a
degraded mode that keeps the app usable when the engine is unavailable - and screenshot tests that make
the design guidelines enforceable rather than aspirational.

**Exit criteria:** The walking skeleton's placeholders are replaced by a themed shell showing a
highlighted code sample. Disabling Android System WebView on the device leaves the app fully navigable
with plain monospace code and an inline notice. `verifyRoborazziDebug` passes.

---

## Why the Roborazzi harness is in this milestone and not later

Screenshot tests are the only mechanism that actually enforces the design guidelines - container tiers,
borders instead of shadows, empty states, light/dark across three window sizes. Every one of those is a
diffable image and none of them is a unit test. Harnesses added after the features exist never get
retrofitted to cover the features that came before, so it lands before the first feature.

## Why `:core:highlight` is the only module that sees the library

Robolectric has no WebView, so any composable calling `SyntaxHighlightedCode` directly renders colourless
under a screenshot test. Wrapping the library in HiLight's own `CodeBlock` gives one place to inject a
pre-built `AnnotatedString` for tests, one place to implement degraded mode, and one place to apply
appearance settings (D12). Three problems, one seam.

---

## Scope

### Checkpoint 2.1 - `:core:designsystem`

`hilight.android.library.compose`. No `compose-highlight` dependency.

- `HiLightTheme` - Material 3 Expressive colour schemes, light and dark, with a `dynamicColor: Boolean`
  parameter that previews set to `false`. Built on the template's `ui/theme/` as a starting point.
- `Type` - typography per the guidelines' typography scale.
- `AmbientScrim` - the radial gradient scrim modifier or composable. **Applied to a card's inner
  container, never the `Card` modifier**, because `Card` paints `containerColor` on its internal
  surface. 10-15% alpha at top-centre.
- `ExpressiveEmptyState` - source is given verbatim in the guidelines; use it.
- `SnippetCard` - `surfaceContainerLow`, `MaterialTheme.shapes.large`,
  `BorderStroke(1.dp, outlineVariant.copy(alpha = 0.35f))`, no elevation.
- `LanguageChip`, `TagChipRow` - `surfaceContainerHighest`, `shapes.small`.
- `LanguagePickerSheet` - a modal bottom sheet. It takes a language list as a parameter; it does not
  know where the list comes from (M3 supplies it from `:core:highlight`).
- `@ThemePreviews` and `@DevicePreviews` multipreview annotations. `@DevicePreviews` covers compact
  phone, unfolded foldable, and 10-inch tablet.

**Not here:** `JumpToBottomPill`. It exists only for chat's streaming auto-scroll and lands in M4 with
its consumer.

### Checkpoint 2.2 - `:core:highlight`

`hilight.android.library.compose`, plus the only `api("dev.hossain:compose-highlight:0.36.0")` in the
project.

**The theme registry HiLight has to build itself.** The spec claims the library exposes "a generated
theme registry" for resolving a persisted theme id. **It does not.** The real API is discrete factory
functions on `HighlightTheme`: `tomorrow()`, `tomorrowNight()`, `atomOneDark()`, `atomOneLight()`,
`githubLight()`, `githubDark()`, `draculaDark()`, `alucardLight()` (with `draculaLight()` and
`alucardDark()` as aliases), plus `fromAsset()` / `fromCss()` / `fromColorMap()` for custom themes.

So `:core:highlight` owns a `HiLightThemeRegistry`: a stable `String` id → factory map, with `displayName`
and an `isDark` flag for each, and a `resolve(id: String): HighlightTheme?` returning null for unknown
ids. Persisted ids must be HiLight's own stable strings - never `HighlightTheme.name`, and never an
enum ordinal or a list index, both of which break when the library adds a theme.

Unknown id → fall back to `tomorrow()` / `tomorrowNight()` **and reset the stored id**, so a stale
preference does not silently re-fail on every launch.

**The provider wrapper.** `HiLightHighlightProvider` wraps `HighlightThemeProvider`, whose real signature
is `(darkTheme: Boolean, lightHighlightTheme: HighlightTheme, darkHighlightTheme: HighlightTheme, content)`.
The wrapper takes `AppearanceSettings`, resolves both ids through the registry, and passes them down. It
mounts **once, at the app root** (D11) - one WebView for the app lifetime, so navigation never re-pays
the ~120-180ms cold start, and a theme change is a recomposition rather than a WebView rebuild.

**The wrappers features actually use:**

- `CodeBlock` - wraps `SyntaxHighlightedCode`. Applies appearance settings (font size, monospace family,
  line numbers, soft wrap) via `CodeBlockStyle`. Accepts an optional pre-built `AnnotatedString` override
  - this is the screenshot-test seam.
- `CodeEditor` - wraps `SyntaxHighlightedTextEditor` for M3's editor.
- `LanguageCatalog` - the library's supported-language list, exposed so M3's picker and M6's showcase
  don't each reach for it.
- `LanguageDetector` - wraps `highlightAuto` / `AutoHighlightResult`. Returns the detected language and
  its confidence; below a threshold the caller falls back to plain text with the picker surfaced. The
  threshold value is the implementer's call, but it must be a named constant with a comment, not a
  literal buried in a condition.

**Not here:** `StreamingCodeBlock`. It exists only for chat and lands in M4. Building the streaming
wrapper before its consumer means designing its API against imagination.

**Degraded mode (D13).** `:core:highlight` wraps every engine call and never lets a failure reach a
feature. One degraded presentation: **plain monospace text, correctly sized and wrapped, with a
dismissible inline notice** - "Syntax colors unavailable on this device." Code stays readable, copyable,
savable. Every feature keeps working. `CodeBlockStyle` already exposes `fallbackBackgroundColor` and
`fallbackTextColor`; use them rather than inventing a parallel styling path.

Handle by `HighlightException` subtype, per spec §8:

| Failure | Response |
| --- | --- |
| `WebViewInitFailed` | App-wide degraded mode, logged once, not once per block |
| `Timeout` (the library's is 5s) | Usually an oversized paste - plain text plus a retry action |
| `JsExecutionFailed` / `HtmlParseFailed` | Per-block plain-text fallback; the rest of the screen is unaffected |
| `ThemeNotFound` | Registry fallback to Tomorrow and reset the stored id |

`WebViewCompat.startUpWebView()` goes in `HiLightApp.onCreate()` to pre-warm the renderer process.

**Two consequences of the root provider to document in KDoc, not discover twice:** the provider
short-circuits under `LocalInspectionMode`, providing themes but no engine, so **IDE previews of code
render as unhighlighted plain text - expected, not a bug**; and the engine holds ~1-2MB of heap while
the app is backgrounded, which is the correct trade for this app.

### Checkpoint 2.3 - Roborazzi harness

Add Roborazzi 1.73.0, Robolectric 4.16.1, and `roborazzi-compose` to the catalog - the versions this
library itself uses, so there is a working reference in the same author's codebase.

- Robolectric configured with `qualifiers` for the three window sizes matching `@DevicePreviews`
- Screenshot output under each module's `src/test/screenshots/`, committed
- `recordRoborazziDebug` / `verifyRoborazziDebug` wired, and `verify` running in CI
- A convention-plugin extension (or a shared test rule in `:core:testing`) so a module opts into
  screenshot testing without copy-pasting configuration

**Every `:core:designsystem` component gets a screenshot in light and dark.** `CodeBlock` gets screenshots
in three states - highlighted (via the injected `AnnotatedString` seam), degraded, and loading.

### Checkpoint 2.4 - Themed shell

Replace the M0 walking-skeleton placeholders:

- `HiLightTheme` and `HiLightHighlightProvider` wrap the content in `MainActivity`, both driven by a
  single collection of `SettingsRepository.settings` (spec §7)
- The Snippets destination shows a hardcoded highlighted sample so the whole stack is visibly working
  end to end
- The other three destinations keep placeholder content

This is the first point where the app looks like an app. It has no features.

---

## Scope fence

- **No feature modules.** `:feature:*` stay stubs. If you are writing a presenter, you are in M3.
- No `StreamingCodeBlock`, no chat UI, no `JumpToBottomPill` - M4
- No image export, no `rememberGraphicsLayer` - M5
- No `ListDetailPaneScaffold`, no shared element transitions - M3 and M6
- No showcase gallery, no theme browser, no language explorer UI - M6. `LanguageCatalog` exposes the
  data; nothing renders it yet.
- No Dejavu recomposition tests - M4, where the streaming surface that needs them lives
- No changes to `:core:model`, `:core:database`, `:core:datastore`, or `:core:data`. If M2 needs a data
  change, M1 was wrong - say so rather than patching sideways.
- No `compose-highlight` import outside `:core:highlight`, including in tests

---

## Decisions the implementer makes alone

- The stable id strings in `HiLightThemeRegistry` (e.g. `"tomorrow"`, `"atom-one-dark"`), provided they
  are stable and documented as persisted values
- The `LanguageDetector` confidence threshold, provided it is a named constant with a comment
- Whether `AmbientScrim` is a `Modifier` extension or a composable
- Robolectric qualifier strings and screenshot file naming
- Whether the degraded-mode notice is dismissed per-session or persisted
- How `CodeBlock` accepts the test `AnnotatedString` override - a nullable parameter, a
  `CompositionLocal`, or a separate internal composable

## Decisions that must come back

- **The root provider not working out.** If an app-lifetime `HighlightThemeProvider` causes leaks,
  ANRs, or WebView lifecycle problems, that reverses D11 and changes the spec.
- **Degraded mode needing a different presentation.** If plain monospace plus an inline notice proves
  insufficient - say the engine fails mid-session rather than at init - the UX is a product decision.
- **Roborazzi not viable.** If screenshot testing cannot be made to work under AGP 9.4, raise it. The
  fallback is Compose UI tests on-device, which is slower and weaker; do not silently drop coverage.
- **Needing to touch the library.** If a wrapper cannot be written without a library change, that is a
  `compose-highlight` issue, not a workaround. See below.

---

## Definition of done

```bash
./gradlew :core:designsystem:testDebugUnitTest       # includes verifyRoborazzi
./gradlew :core:highlight:testDebugUnitTest
./gradlew verifyRoborazziDebug
./gradlew build lintKotlin checkModuleBoundaries
grep -rln "dev.hossain.highlight" --include=*.kt core feature app | grep -v "^core/highlight/"
#   ^ must return nothing: the library is imported in :core:highlight only
```

Manual, and required - the automated tests cannot cover it:

1. Install the debug APK. The Snippets destination shows genuinely coloured code.
2. `adb shell pm disable-user com.google.android.webview` (or disable Android System WebView in
   Settings), relaunch, and confirm: the app opens, navigates, and shows plain monospace code with the
   inline notice. **Nothing crashes and nothing hangs.** Re-enable afterwards.
3. Change the theme in a debug affordance (a temporary one is fine) and confirm the change is immediate
   with no visible WebView rebuild.

## Test contract

**`:core:highlight` - unit.** The registry: every id resolves; an unknown id returns null; the light and
dark fallbacks are Tomorrow and Tomorrow Night; resolving an unknown id triggers a stored-id reset.
Failure mapping: each `HighlightException` subtype produces the documented response, asserted against a
fake engine that returns `Result.failure` - one test per subtype, so a future library change that adds a
subtype fails loudly rather than falling into a catch-all.

`LanguageDetector`: above-threshold confidence yields the language; below-threshold yields null so the
caller can surface the picker.

**Screenshots.** Every `:core:designsystem` component in light and dark. `CodeBlock` in highlighted,
degraded, and loading states. These are the design-guideline enforcement mechanism, so a component
without a screenshot is not done.

**No engine tests.** Do not test `HighlightEngine` itself - that is the library's job and it has its own
suite. Test HiLight's handling of what the engine returns.

---

## Feedback owed to `compose-highlight`

M2 is where the dogfooding pays out. File these as issues on
`hossain-khan/android-compose-highlight` **during** the milestone, not after:

1. **No theme registry.** Every app that lets a user pick and persist a theme has to hand-write an
   id → factory map over eight bundled themes. A `HighlightTheme.byId(String)` plus a list of bundled
   theme descriptors (id, display name, `isDark`) belongs in the library. HiLight's
   `HiLightThemeRegistry` is the prototype - offer it upstream.
2. **Document the long-lived root provider.** The KDoc recommends one provider per screen; record the
   app-lifetime pattern with its heap trade-off (D11).
3. **`rememberHighlightedCode` gets its first real consumer** here. `:sample` never exercises it.
   Report any friction.
4. **Degraded-mode ergonomics.** If wrapping every `Result` failure into a plain-text fallback is as
   repetitive as it looks, propose an opt-in library parameter.
5. Note whether any needed API is behind `@ExperimentalHighlightApi`, and what the opt-in cost was.

---

## Closing note (fill in when done)

Record in [`README.md` → Learned during implementation](README.md#learned-during-implementation): the
final theme id strings, the confidence threshold and how it was chosen, what the WebView-disabled test
actually looked like, whether Roborazzi worked under AGP 9.4 and at what configuration, the `CodeBlock`
API that M3 and M4 will consume, and every issue filed upstream.
