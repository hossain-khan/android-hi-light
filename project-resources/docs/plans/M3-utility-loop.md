# M3 · Utility loop

> **Phase 1** · Play track: **Internal testing** · Preconditions: **M0, M1, M2 merged**
> **Read first:** [`README.md`](README.md) global constraints · [`../DESIGN_GUIDELINES.md`](../DESIGN_GUIDELINES.md) ·
> [spec §4 Information architecture](../specs/2026-09-10-hilight-demo-app-design.md) · spec §7, §9

**Goal:** A shippable offline code notebook. Share code from any app, read it highlighted, save it, tag
it, search it, edit it, and control how it looks - with no AI surface and no network dependency.

**Exit criteria:** An APK on the Internal testing track that a non-developer can use for a real task.

---

## Why this ships before chat

Phase 1 is independently releasable, and a working offline notebook with no generative-AI surface is the
safest thing to put in front of a first Play review. It sidesteps the Spam and Minimum Functionality
question by being useful, and it defers the generative-AI reporting obligations, the privacy policy, and
the Data Safety declaration to M4 - where they belong, and where they aren't also the first submission.

## Checkpoint 3.2 is the milestone's real milestone

Share → view → save is the first moment HiLight does something for a person. Everything before it is
infrastructure and everything after it is refinement. If M3 has to be cut short, cut after 3.2.

---

## Scope

Four feature modules plus intent routing in `:app`.

### Checkpoint 3.1 - `:feature:snippet-list`

The home destination. One list, two sections: **Recents** (auto-captured, pruned to 50) and **Saved**
(curated).

- Circuit presenter over `SnippetRepository`, immutable state, `eventSink`. No repository access in the
  `Ui` composable.
- Search over FTS, with results scoped to the active section
- Language and tag filter chips (`LanguageChip`, `TagChipRow` from `:core:designsystem`)
- `ExpressiveEmptyState` on first launch, offering the three ways in: **paste**, **import URL**, **ask
  chat**. Import URL and chat do not exist yet (M5, M4) - those actions are visibly disabled with a
  short "coming soon" affordance rather than absent. A first-launch empty state that offers one option
  reads as a broken app; one that shows three with two pending reads as a young one.
- FAB → `SnippetEditorScreen()`
- Adaptive: single column compact, `GridCells.Adaptive(minSize = 320.dp)` at medium

### Checkpoint 3.2 - `:feature:snippet-detail` and intent routing

**`:feature:snippet-detail`:** `CodeBlock` from `:core:highlight`, copy, edit, delete, and the
Recents→Saved flip. Marks `lastViewedAt` on open. Language label and tag row in the header.

The **export** action is Phase 3 (M5). Omit the button entirely - do not ship a disabled export button
into a Play track.

**Intent routing in `:app`:**

- `ACTION_SEND` / `text/plain` - the share target. Register the intent filter, extract the payload,
  subject, and mime type as primitives, hand them to `:core:model`'s `IntentParser`, and route to a
  preview of the resulting `SnippetDraft`.
- `ACTION_VIEW` / `text/*` - open a code file from a file manager. Read via `ContentResolver`, enforce a
  size cap before buffering so a large file cannot OOM the app, and handle non-UTF-8 with a specific
  message.
- An incoming snippet is persisted as a Recent immediately, with the appropriate `SnippetSource`, so
  the app is never empty on second launch and nothing is lost if the user backs out.

Language is pre-selected via `:core:highlight`'s `LanguageDetector`, so the user usually never picks one.
Low confidence falls back to plain text with the picker surfaced rather than a confident wrong guess.

### Checkpoint 3.3 - `:feature:snippet-editor`

`CodeEditor` from `:core:highlight`, plus title, language picker (`LanguagePickerSheet` fed from
`LanguageCatalog`), and tag entry.

Handles three entry paths: new empty snippet from the FAB, editing an existing snippet by id, and
`SnippetEditorScreen(seedCode = ...)`. The seed path has no consumer until M4's chat "Save as snippet" -
build it anyway, because it is already in the `:core:screens` key from M0 and it costs nothing now.

Unsaved-changes handling on back is required. A code editor that silently discards work is worse than
no editor.

### Checkpoint 3.4 - `:feature:settings`

- Appearance: theme mode (`SYSTEM` / `LIGHT` / `DARK`), light and dark theme pickers over
  `HiLightThemeRegistry`, font size, monospace family, line numbers, soft wrap. Each writes through
  `SettingsRepository` and takes effect immediately via the root provider - no restart, no apply button.
- A live `CodeBlock` preview in the appearance section, so the user sees the effect of every control as
  they change it. This is the feature that turns the library's theming into something a user owns rather
  than something the app demonstrates.
- About: version, library credit with links to GitHub and Maven Central, licence attribution.
- **OSS licences screen.** Compose, Circuit, Metro, **Highlight.js (BSD-3)**, Retrofit, OkHttp, Room.
  The Highlight.js attribution is a licence obligation, not a courtesy.
- Privacy policy link may be present but is only *required* in M4, when data first leaves the device.

### Checkpoint 3.5 - Expanded-width layout and release

- `ListDetailPaneScaffold` at expanded width (≥ 840dp), navigation rail from the M0 navigation suite.
  Retrofitting a two-pane structure onto single-pane screens is expensive, so it happens now.
- **No shared element transitions.** Those are Phase 4 (M6). The `SnippetCardKey(id)` design is settled
  in the spec; implementing it is not this milestone.
- Fill the Play listing with real assets (**O3**), complete the content rating questionnaire, confirm
  the manifest declares `INTERNET` only, and upload to **Internal testing**.

---

## Scope fence

- **No chat, no streaming, no `StreamingCodeBlock`, no network calls.** `:feature:chat` and
  `:core:network` stay stubs.
- **No export-as-image.** `:core:export` stays a stub and no export button ships.
- **No URL import.** The empty state advertises it as pending; nothing implements it.
- No showcase content. `:feature:showcase` stays a stub and its navigation destination keeps a
  placeholder.
- No shared element transitions, no `:benchmark`, no baseline profile
- No privacy policy or Data Safety declaration - nothing leaves the device in M3
- No changes to `:core:model`, `:core:database`, `:core:datastore`, `:core:data`, or `:core:highlight`
  beyond additive, tested ones. A feature needing a core change is a signal that M1 or M2 missed
  something; say so rather than reaching across the seam.
- No feature-to-feature dependency. Chat→editor and list→detail navigation both go through
  `:core:screens` (D10), and `checkModuleBoundaries` will enforce it.

---

## Decisions the implementer makes alone

- Whether Recents and Saved are tabs, a segmented control, or two sections in one scroll
- The unsaved-changes affordance - dialog, snackbar with undo, or autosave draft
- Tag entry interaction (freeform chip input, autocomplete over existing tags, or both)
- Where the share-target preview lands: straight into detail, into the editor, or a dedicated preview
  screen. The spec says "share-target preview" without prescribing; pick the one with the fewest taps to
  a saved snippet.
- The `ACTION_VIEW` size cap value, provided it is a named constant
- Copy for the disabled "import URL" / "ask chat" empty-state actions
- Presenter state modelling - sealed states versus a single state with nullable fields

## Decisions that must come back

- **Anything that ships user-facing copy to Play.** Store listing text, screenshots, the app's short and
  full description.
- **Cutting a Phase 1 retention feature.** All four (saved library, export, recents, persisted
  appearance) are D3. Export is already M5; cutting any of the other three reverses a decision.
- **Adding a permission.** `INTERNET` only is a spec commitment and a Data Safety input.
- **Needing a schema change.** A new column means a Room migration; get it agreed before writing it.
- **Submitting to a public track.** Internal testing only in M3.

---

## Definition of done

```bash
./gradlew :feature:snippet-list:testDebugUnitTest
./gradlew :feature:snippet-detail:testDebugUnitTest
./gradlew :feature:snippet-editor:testDebugUnitTest
./gradlew :feature:settings:testDebugUnitTest
./gradlew verifyRoborazziDebug
./gradlew build lintKotlin checkModuleBoundaries
./gradlew :app:bundleRelease                 # signed AAB for the Internal testing upload
```

Manual, and the part that actually decides whether M3 is done:

1. **Share from a real app.** Open a code file on GitHub in Chrome, select code, Share → HiLight.
   Confirm it arrives highlighted with a sensible language guess, and that it is in Recents.
2. **Open a file.** `.kt`, `.py`, and an extensionless file from a file manager.
3. **The full loop.** Save it, tag it, find it by a word inside the code, edit it, reopen it, delete it.
4. **Appearance.** Change every appearance control and confirm the live preview and existing screens
   update immediately.
5. **Degraded mode still holds.** Repeat M2's WebView-disabled test with real features present. Every
   screen must remain usable.
6. **Expanded width.** On a tablet or unfolded foldable, confirm the two-pane layout and the navigation
   rail.
7. **Process death.** Enable "Don't keep activities", walk the whole app, confirm nothing crashes and
   no in-progress edit is silently lost.

## Test contract

**Presenters - unit, via Circuit `presenter.test {}` with Turbine and `:core:testing` fakes. No Compose
runtime.** For each feature: loading → content → empty; every `eventSink` event producing the expected
state or navigation; and the failure path.

Specifically required, because each is a bug that unit tests catch and manual testing misses:

- The save flip preserves the snippet id in the presenter's emitted state, not just in the DAO
- Search with no matches yields the empty-results state, distinct from the never-searched state
- The editor with `seedCode` starts dirty; the editor opened on an existing snippet starts clean
- Deleting the snippet currently shown in detail navigates back rather than rendering a stale snippet
- A low-confidence language detection surfaces the picker instead of committing a guess

**Screenshots.** One per screen state, in light and dark, at compact and expanded: list with content,
list empty, list with search results, list with no results, detail, editor empty, editor populated,
settings. `CodeBlock` uses M2's injected-`AnnotatedString` seam, since Robolectric has no WebView.

**Instrumented.** The share-target and `ACTION_VIEW` intent handling end to end - this is the only path
that crosses `ContentResolver` and the Android intent system, and a unit-tested `IntentParser` does not
prove the plumbing around it.

**Not in M3.** No Dejavu recomposition tests - M4, with chat, the surface that needs them. No
Macrobenchmark - M6.

---

## Closing note (fill in when done)

Record in [`README.md` → Learned during implementation](README.md#learned-during-implementation): where
the share-target preview landed and why, how unsaved changes are handled, the real-device language
detection hit rate on shared code (it decides how prominent the picker needs to be in M4), anything the
Play Console asked for that wasn't anticipated in spec §9, and what M4 should know about the chat →
`SnippetEditorScreen(seedCode = ...)` path now that the editor exists.

**Then plan M4.** With three milestones landed, write `M4-chat.md` - and resolve **O1**, **O2**, and
**O4** first, because all three change what M4 builds.
