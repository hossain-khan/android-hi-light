# M1 · Data foundation

> **Phase 1** · Play track: none · Preconditions: **M0 merged**
> **Read first:** [`README.md`](README.md) global constraints ·
> [spec §6 Data model](../../specs/2026-09-10-hilight-demo-app-design.md) · spec §7 Data flows

**Goal:** Snippets and appearance settings can be created, stored, searched, promoted, and pruned —
with no UI anywhere.

**Exit criteria:** A test can save a snippet, find it by a word inside its code, flip it from Recents to
Saved, and observe that Recents never exceeds 50 rows. Appearance settings survive process death.

---

## Why this comes before any UI

`:core:model` is pure JVM with no Android dependency, so its tests run in milliseconds and its failures
are unambiguous. `:core:database` is where the two genuinely subtle pieces live — FTS4 index
maintenance and the Recents pruning query — and both are far cheaper to get right against a DAO test
than through a screen.

---

## Scope

Four modules: `:core:model`, `:core:database`, `:core:datastore`, `:core:data`.

### Checkpoint 1.1 — `:core:model`

Pure Kotlin JVM (`hilight.jvm.library`). No Android, no Compose, no Circuit, no Room annotations.

Types:

- `Snippet` — the domain model. Distinct from `SnippetEntity`; the entity is a `:core:database`
  implementation detail and must not leak past `:core:data`.
- `SnippetSource` — `SHARED`, `FILE`, `URL`, `CHAT`, `AUTHORED`
- `Tag`
- `SnippetDraft` — an unsaved snippet: code, optional title, optional language, source, optional
  source URL. What `IntentParser` produces and what the editor consumes.
- `AppearanceSettings` — theme mode (`SYSTEM` / `LIGHT` / `DARK`), light theme id, dark theme id, font
  size, monospace family, show line numbers, soft wrap. With a `Default` companion value.
- `IntentParser` — a pure function from the *already-extracted* pieces of an intent
  (action, mime type, text payload, optional file name, optional subject) to a `SnippetDraft`. It must
  not import `android.content.Intent`; `:app` does the extraction and hands over primitives. That is
  what keeps this module Android-free and this logic unit-testable.

**Deliberately not here yet:** `MessageSegment`, `parseSegments()`, and any URL rewriting. Those serve
chat (Phase 2) and URL import (Phase 3). The spec lists them under `:core:model` because that is where
they will live, not because they belong in M1. `:core:model` grows across phases.

**Language is not detected here.** Auto-detection uses the library's `highlightAuto`, which needs the
engine, so it lives in `:core:highlight` (M2) and is applied by the editor (M3). `IntentParser` may
*guess* from a file extension — a pure string operation — and leaves `language = null` otherwise.

### Checkpoint 1.2 — `:core:database`

`hilight.android.room`. Schema exactly as spec §6, at database `version = 1`, `exportSchema = true`,
schemas committed under `core/database/schemas/`.

Entities: `SnippetEntity`, `TagEntity`, `SnippetTagCrossRef`, and
`@Fts4(contentEntity = SnippetEntity::class) SnippetFts(title, code)`.

`SnippetDao` must provide:

- Observe Recents — `isSaved = false`, ordered by `lastViewedAt` descending
- Observe Saved — `isSaved = true`, ordered by `updatedAt` descending
- FTS search joined against the content table, scoped to Recents or Saved
- Filter by language, and by tag via `@Relation` across the cross-ref
- Upsert, delete, mark-viewed (`lastViewedAt`), and **flip `isSaved`**
- Prune Recents to the newest 50

**The two things to be careful about:**

`isSaved` is a flag, not two tables (D15). Promoting a recent to saved must preserve `id`, tags,
`createdAt`, and provenance — write a test that asserts the id is unchanged after the flip, because a
delete-and-reinsert implementation passes every other test.

Pruning must delete only unsaved rows. A prune that can evict a saved snippet is data loss, so test it
with a mixed table where saved rows are older than the prune horizon.

**Chat history is not in M1.** The `chat_messages` table is Phase 2 and gated on **O4**. Do not add it
speculatively — an unused table forces a migration to remove.

### Checkpoint 1.3 — `:core:datastore`

`AppearanceSettingsRepository` over `datastore-preferences`, following the template's existing
`data/preferences/UserPreferencesRepository.kt` pattern and reusing its `DataStoreModule`. Exposes
`Flow<AppearanceSettings>` that emits `AppearanceSettings.Default` when nothing is stored, plus a
setter per field.

`datastore-preferences` is untyped, so unknown or malformed stored values must fall back to the default
for that field rather than throwing. A stored theme id that no longer exists in the library is not this
module's problem — `:core:highlight` resolves theme ids and handles `ThemeNotFound` (M2).

### Checkpoint 1.4 — `:core:data`

The only module wiring database and datastore together, and the only one features may talk to.

- `SnippetRepository` — interface plus `@ContributesBinding(AppScope::class)` implementation. Maps
  entities to `Snippet`, owns the prune policy, exposes Recents / Saved / search / filter as flows, and
  the save flip, delete, upsert, and mark-viewed operations.
- `SettingsRepository` — thin pass-through to `:core:datastore`, present so features never depend on
  the datastore module directly.

Where the prune runs is the implementer's call (see below), but it must be *somewhere* deterministic
and tested — not a side effect of whichever query happens to run first.

---

## Scope fence

- **No Compose, no Circuit, no presenters, no UI.** Not one composable in this milestone.
- No `compose-highlight` dependency in any of these four modules — ever. It belongs to
  `:core:highlight` alone.
- No `chat_messages` table, no `MessageSegment`, no `parseSegments`, no URL rewriting
- No language auto-detection (needs the engine — M2)
- No image export logic — M5
- No network, no Retrofit interfaces — `:core:network` stays a stub
- No changes to `:app` beyond adding the module dependencies needed to compile
- No database version 2, and no migrations. Version 1 with `exportSchema = true` is the whole story.

---

## Decisions the implementer makes alone

- Where the Recents prune is triggered — on insert, on app start, or on observation — provided it is
  deterministic and directly tested.
- Whether tag filtering uses `@Relation` or an explicit JOIN, provided tags are read as a list on the
  domain `Snippet`.
- Entity-to-domain mapping style (extension functions, a mapper class, whatever reads well).
- Coroutine dispatcher injection strategy, provided repository tests do not depend on `Dispatchers.IO`.
- Whether `AppearanceSettings` field setters are individual functions or one update lambda.

## Decisions that must come back

- **Recents cap ≠ 50, or time-based instead of count-based.** The spec says newest 50; changing the
  retention model is a product decision.
- **FTS4 not doing the job.** If FTS4 with `contentEntity` proves unworkable on `minSdk 24` and the fix
  is FTS5 or manual index maintenance, raise it — it changes the schema and the spec.
- **Needing a proto DataStore.** The template ships `datastore-preferences`; switching to typed proto
  DataStore is a dependency change against D4.
- **Any entity field not in spec §6.** Adding a column now means a migration later; get it agreed.

---

## Definition of done

```bash
./gradlew :core:model:test                                # pure JVM, sub-second
./gradlew :core:data:testDebugUnitTest
./gradlew :core:database:connectedDebugAndroidTest         # requires a device/emulator
./gradlew build lintKotlin checkModuleBoundaries
git status --short core/database/schemas                   # schema JSON committed, not ignored
```

## Test contract

**`:core:model` — unit, exhaustive.** `IntentParser` gets a case per ingestion path: `ACTION_SEND`
`text/plain` with and without a subject, `ACTION_VIEW` with a recognised extension, with an unknown
extension, with no extension, empty payload, and whitespace-only payload. Assert the resulting
`source`, `title`, and `language` for each. `AppearanceSettings.Default` gets a test pinning its values,
because it is the fallback every other layer relies on.

**`:core:database` — instrumented, in-memory Room, on a real device or emulator.** Robolectric's SQLite
differs from Android's enough to give false confidence on FTS, so these do not run under Robolectric.
Required cases:

- FTS finds a snippet by a word appearing only in `code`, and by one appearing only in `title`
- FTS reflects an update to `code` without any manual index maintenance (this is what
  `contentEntity` buys, and the test is what proves it)
- The save flip preserves `id`, tags, and `createdAt`
- Prune keeps exactly 50 unsaved rows and deletes the oldest by `lastViewedAt`
- Prune never deletes a saved row, including when saved rows are the oldest in the table
- Tag cross-ref round-trips: a snippet with two tags reads back with both
- Deleting a snippet removes its cross-ref rows

**`:core:data` — unit, with fakes.** Repository behaviour over a fake DAO and a fake settings source,
both living in `:core:testing`. Cover the prune trigger, entity-to-domain mapping, and that a malformed
stored appearance value yields the default rather than an exception.

**`:core:testing` starts here.** It gets `FakeSnippetDao`, `FakeSettingsRepository`, and a
`sampleSnippets` fixture set. M2 and M3 depend on these existing, so build them properly now rather
than inline in test files.

---

## Closing note (fill in when done)

Record in [`README.md` → Learned during implementation](README.md#learned-during-implementation):
where the prune ended up running and why, any FTS4 surprises on API 24, the actual fixture names in
`:core:testing` that M2/M3 will consume, and whether `IntentParser`'s primitives-only signature held up
or needed widening.
