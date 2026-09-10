# M0 · Bootstrap

> **Phase 0** · Play track: none · Preconditions: none
> **Read first:** [`README.md`](README.md) global constraints ·
> [spec §5 Module architecture](../../specs/2026-09-10-hilight-demo-app-design.md)

**Goal:** A `hossain-khan/hilight` repo containing an empty-but-real HiLight app that builds, runs,
navigates four destinations, and is verified by CI on every push.

**Exit criteria:** A reviewer can clone the repo, run `./gradlew build`, install the debug APK, and tap
through Snippets / Chat / Showcase / Settings placeholders. No feature logic exists.

---

## Why this is one milestone

The template is **single-module**. It ships no `build-logic`, no `:core`/`:feature` split, and no
convention plugins. So M0 is not "clone a template" — it is "clone a template and then perform the
multi-module conversion the template doesn't do." Splitting that across milestones would leave the
repo in a state that neither builds nor demonstrates anything.

---

## Scope

### Checkpoint 0.1 — Repo from template

Create `hossain-khan/hilight` from the template, then run the customiser:

```bash
bash setup-project.sh dev.hossain.hilight HiLight
```

Do **not** pass `--remove-workmanager`. D4 keeps the full template stack and D14 leaves WorkManager
wired-but-unused; removing it now means re-adding it later for the first honest background job.

**Gotcha — the script mangles the app name.** `setup-project.sh` splits PascalCase for display
strings, so `HiLight` becomes `"Hi Light"` in `app/src/main/res/values/strings.xml` and in
`rootProject.name` in `settings.gradle.kts`. Both must be corrected to `HiLight` by hand after the
script runs. Verify with `grep -rn "Hi Light" .` returning nothing.

The script also renames `CircuitApp.kt` → `HiLightApp.kt` and rewrites `CircuitApp` → `HiLightApp`
across `.kt`, `.xml`, and `.kts` files. That is correct; leave it.

**Delete the template's example content:**

- `circuit/ExampleComposeEmailScreen.kt`, `circuit/ExampleInboxScreen.kt`,
  `circuit/ExampleEmailDetailsScreen.kt`
- `data/model/Email.kt`, `data/network/dto/*`, `data/network/EmailApiService.kt`,
  `data/repository/EmailRepository.kt`, `data/repository/EmailRepositoryImpl.kt`,
  `data/ExampleEmailValidator.kt`
- `work/SampleWorker.kt`
- `src/test/.../circuit/{InboxPresenterTest,DetailPresenterTest,FakeEmailRepository}.kt`,
  `ExampleUnitTest.kt`, `ExampleInstrumentedTest.kt`
- Unused drawables: `email_24dp.xml`, `send_24dp.xml`, `baseline_person_24.xml`

**Keep:** `di/*` in full (`AppGraph`, `CircuitProviders`, `ComposeAppComponentFactory`, `ActivityKey`,
`WorkerKey`, `AppWorkerFactory`, `ApplicationContext`, `DataStoreModule`), `data/AppVersionService.kt`
and `ExampleAppVersionService.kt` (rename to `HiLightVersionService`), `data/network/NetworkMonitor.kt`,
`data/network/NetworkingGraph.kt`, `data/preferences/UserPreferencesRepository.kt` (this is the pattern
`:core:datastore` will follow in M1), `circuit/overlay/AppInfoOverlay.kt`, `ui/theme/*`.

**Verify after deleting `SampleWorker`:** `AppWorkerFactory` uses a Metro multibinding over workers.
An empty multibinding set may fail to compile. If it does, keep a single no-op worker rather than
unpicking the WorkManager DI — record which you did in the milestone's closing note.

**Copy in the design and planning docs:**

- `STANDARD_DESIGN_GUIDELINES.md` → `docs/DESIGN_GUIDELINES.md`
- The spec → `docs/specs/2026-09-10-hilight-demo-app-design.md`
- This plan directory → `docs/plans/`

Rewrite `AGENTS.md` for HiLight: point it at `docs/DESIGN_GUIDELINES.md` and `docs/plans/README.md`,
and carry over the global constraints. Add `CLAUDE.md` as a symlink to `AGENTS.md` or a one-line
pointer. **No Slack `Co-Authored-By` trailer** in this project's commits.

### Checkpoint 0.2 — Version catalog

In `gradle/libs.versions.toml`:

- `minSdk = "24"` (down from the template's 28), `compileSdk = "37"`, `targetSdk = "37"`
- Add `compose-highlight = { module = "dev.hossain:compose-highlight", version.ref = "composeHighlight" }`
  at `composeHighlight = "0.36.0"`
- Add Room (`room-runtime`, `room-ktx`, `room-compiler`, `room-testing`) — the `hilight.android.room`
  convention plugin in 0.3 needs it to exist
- Add test basics: `truth = "1.4.5"`, `turbine`, `androidx-test-runner`, `androidx-test-core`

Do **not** add Roborazzi, Robolectric, Dejavu, or Macrobenchmark here. They belong to the milestone
that first uses them (M2, M2, M4, M6 respectively). An unused catalog entry is a small thing; a
catalog full of them stops telling you what the project actually uses.

In `app/build.gradle.kts`: `versionCode = 1`, `versionName = "0.1.0"`.

### Checkpoint 0.3 — `build-logic` included build

New `build-logic/` directory with its own `settings.gradle.kts` and a `convention` subproject, wired
into the root `settings.gradle.kts` via `includeBuild("build-logic")`.

Six convention plugins:

- **`hilight.android.application`** → `:app`.
  AGP application plugin, SDK levels, signing config, JVM 17, warnings-as-errors, kotlinter, Kover.
- **`hilight.android.library`** → every Android `:core:*`.
  AGP library plugin, SDK levels, JVM 17, warnings-as-errors, kotlinter, Kover.
- **`hilight.android.library.compose`** → the Compose-bearing libraries.
  Compose BOM, compiler plugin, tooling and preview dependencies.
- **`hilight.android.feature`** → every `:feature:*`.
  Compose library, Circuit, Metro, and the four shared `:core` dependencies listed below.
- **`hilight.jvm.library`** → `:core:model`.
  Pure Kotlin JVM, no Android, JUnit + Truth.
- **`hilight.android.room`** → `:core:database`.
  Room + KSP, `exportSchema = true`, schema directory `$projectDir/schemas`.

**Move the Kover configuration out of `app/build.gradle.kts`** into the two Android convention plugins.
The template's exclusion block (Metro `*_Factory*`, Circuit codegen, `*ScreenKt*`, `*ContentKt*`,
`@Composable`-annotated, `*Activity*`, `*Application*`) is long and correct — duplicating it across 17
modules is exactly the problem convention plugins exist to solve. The `minBound(50)` release rule
stays.

The four shared `:core` dependencies `hilight.android.feature` applies are `:core:screens`,
`:core:designsystem`, `:core:model`, and `:core:testing`. Applying them in the convention plugin is what
makes a feature module's build file roughly six lines, which is the point.

### Checkpoint 0.4 — Module graph and the dependency ban

`settings.gradle.kts` includes the 17 modules from [`README.md`](README.md#module-graph-17-modules).
Every module gets a `build.gradle.kts` applying the right convention plugin and an empty
`src/main/kotlin/dev/hossain/hilight/<module>/` package. All 17 must compile.

`:core:screens` is the exception — it gets real content now, because the walking skeleton needs it:

```kotlin
@Parcelize data object SnippetListScreen : Screen
@Parcelize data class SnippetDetailScreen(val id: Long) : Screen
@Parcelize data class SnippetEditorScreen(val id: Long? = null, val seedCode: String? = null) : Screen
@Parcelize data object ChatScreen : Screen
@Parcelize data object ShowcaseScreen : Screen
@Parcelize data object SettingsScreen : Screen
```

**The dependency ban.** Add a `checkModuleBoundaries` task to the root build that fails if any project
whose path starts with `:feature:` has a project dependency on another project whose path starts with
`:feature:`. Wire it into `check` so `./gradlew build` enforces it. The failure message must name both
modules and point at D10 (`:core:screens` is the seam for cross-feature navigation) — a rule that
fails with a stack trace teaches nothing.

Write one test that proves the check actually fails: add a forbidden dependency, run the task, assert
non-zero exit, revert. A build check that has never failed is not known to work.

### Checkpoint 0.5 — Walking skeleton

`:app` gets the four top-level destinations from spec §4 as a `NavigationSuiteScaffold`
(`material3-adaptive-navigation-suite` is already a template dependency, so this is adaptive for free:
bottom bar on compact, rail on expanded). Each destination is a Circuit screen whose UI is a
placeholder `Text` naming it. `MainActivity` + `NavigableCircuitContent` come from the template
unchanged.

`HiLightApp` keeps the template's `ComposeAppComponentFactory` DI wiring.

No `HighlightThemeProvider` yet, no `compose-highlight` dependency, no real theme — M2 owns those. The
skeleton exists so that CI is proving something real from the first commit, and so M1's data work has
somewhere to land.

### Checkpoint 0.6 — CI and Play draft

Adapt the template's workflows (`android.yml`, `android-lint.yml`, `kover.yml`, `diffuse.yml`,
`android-release.yml`, `test-keystore-apk-signing.yml`). Delete `test-setup-script.yml` — it tests the
template's own customiser, which no longer applies.

CI must run, on every push and PR: `./gradlew build`, `./gradlew lintKotlin`,
`./gradlew checkModuleBoundaries`, `./gradlew koverXmlReportDebug`. Release signing continues to read
`KEYSTORE_FILE` / `KEYSTORE_PASSWORD` / `KEY_ALIAS` from secrets, per the template's `RELEASE.md`.

Play Console: create the app, reserve `dev.hossain.hilight`, fill the store listing draft. A
placeholder icon is fine — real assets are **O3** and are needed before M3 ships, not now. Do not
submit anything for review.

---

## Scope fence

Explicitly **not** in M0. Adding any of these makes the PR unreviewable:

- Any feature logic, repository, entity, DAO, or DataStore key
- Any `compose-highlight` dependency or import, including in `:core:highlight`
- The real `HiLightTheme`, ambient scrims, or any design-system component
- `:benchmark`, Macrobenchmark, or baseline profiles — M6
- Roborazzi, Robolectric, or any screenshot test — M2
- Room schemas or migrations — M1
- Network calls, Retrofit interfaces, or the chat proxy — M4
- `ListDetailPaneScaffold` or shared element transitions — M3 and M6
- Submitting anything to a Play review track

---

## Decisions the implementer makes alone

- Internal structure and naming inside `build-logic/convention` (source sets, whether plugins share a
  common `configureAndroid` extension function, etc.)
- How `checkModuleBoundaries` is implemented — a custom task, a `Project.afterEvaluate` assertion, or
  a settings-plugin check. Only the behaviour and the error message are specified.
- Package layout inside each stub module
- Whether `CLAUDE.md` is a symlink or a pointer file
- Whether to keep a no-op worker to satisfy `AppWorkerFactory`'s multibinding

## Decisions that must come back

- **`minSdk = 24` proving expensive.** If it forces desugaring work or a compat branch of any
  substance, stop and raise it — 28 is a defensible fallback and the spec's 24 is not load-bearing.
- **Store listing copy.** Any user-facing description text.
- **Dropping a template capability.** If Retrofit, WorkManager, or Kover turns out to actively obstruct
  the multi-module conversion, that reverses D4 and is not the implementer's call.

---

## Definition of done

```bash
./gradlew clean build                      # all 17 modules compile; lint and kover pass
./gradlew lintKotlin                       # no ktlint violations
./gradlew checkModuleBoundaries            # passes, and is proven to fail when violated
./gradlew :app:installDebug                # installs on a device/emulator
grep -rn "Hi Light" .                      # returns nothing
grep -rn "compose\.example" .              # returns nothing (template package fully renamed)
grep -rln "compose-highlight" --include=*.kts .   # returns nothing (M0 adds no dependency)
```

Manual: launch the app, tap through all four destinations, rotate, and confirm the navigation
presentation changes between a phone and an unfolded/tablet window.

CI: green on the first PR, with all four gradle invocations visible in the run log.

## Test contract

M0 has almost no logic to test, and inventing tests for stubs is noise. Exactly two tests are required:

1. **`checkModuleBoundaries` fails on a violation.** Described in 0.4. This is the one piece of real
   logic M0 introduces.
2. **The app launches.** One instrumented smoke test asserting `MainActivity` reaches a resumed state
   and the first destination's placeholder text is displayed.

Delete the template's `ExampleUnitTest` and `ExampleInstrumentedTest` rather than adapting them.

---

## Closing note (fill in when done)

Record in [`README.md` → Learned during implementation](README.md#learned-during-implementation):
whether `minSdk = 24` was kept, how `checkModuleBoundaries` was implemented, whether the
`AppWorkerFactory` multibinding needed a no-op worker, and anything about AGP 9.4 multi-module
behaviour that M1–M3 should know.
