# HiLight Rebranding Research & Name Decision

> **Status:** Decided  
> **Target New Name:** `Snippet`  
> **Play Store Title:** `Snippet - Code Notebook & AI`  
> **Tagline:** *A personal code notebook for Android.*  
> **Document Date:** September 2026  

---

## 📑 Table of Contents

1. [Executive Summary](#1-executive-summary)
2. [Why Reconsider `HiLight`?](#2-why-reconsider-hilight)
3. [Explored Naming Candidates & Research Findings](#3-explored-naming-candidates--research-findings)
4. [Candidate Comparison Matrix](#4-candidate-comparison-matrix)
5. [Why `Snippet` Won](#5-why-snippet-won)
6. [Store Listing & ASO Strategy](#6-store-listing--aso-strategy)
7. [App Icon & Visual Identity Ideas](#7-app-icon--visual-identity-ideas)
8. [Migration & Rollout Checklist](#8-migration--rollout-checklist)

---

## 1. Executive Summary

The application began as **HiLight**, a personal code notebook and demonstration showcase for the underlying [`dev.hossain:compose-highlight`](https://github.com/hossain-khan/android-compose-highlight) Compose syntax highlighting library.

Over successive milestones (culminating in version `0.5.0`), the application outgrew its initial role as a library showcase and matured into a complete, standalone mobile developer companion:
- **Local Code Notebook:** SQLite (Room + FTS4 search), chronological stream, tagging, and recent clip pruning.
- **AI Code Assistant:** Interactive multi-turn streaming LLM assistant (OpenRouter BYOK) with domain-specific suggested questions.
- **GitHub Gists Cloud Hub:** Full two-way synchronization, multi-file gist viewing, editing, and snippet export.
- **Code Card Generation:** Carbon / Ray.so-style high-resolution styled image generation.
- **Syntax Editor & Ingestion:** Live syntax highlighting and system sharing intent capture.

Following research into competitive landscape, Google Play availability, and developer cognitive resonance, **`Snippet`** was chosen as the new primary name for the application.

---

## 2. Why Reconsider `HiLight`?

While `HiLight` was a clever pun on syntax highlighting and `compose-highlight`, it introduces several significant product and marketing friction points:

### The Limitations of `HiLight`
1. **Category Ambiguity:**
   - To general users and developers searching Google Play, "HiLight" sounds like an e-book / PDF text markup highlighter (e.g., Kindle, Readwise), a photo filter, or a sports video game clipping app ("Game Highlights").
2. **Zero ASO (App Store Optimization) for Developers:**
   - Developers searching for a mobile code notebook, snippet repository, Gist manager, or programming assistant never search the keyword "hilight".
3. **Existing Market & Brand Collisions:**
   - **Google Play:** Existing listings include *HiLight AI* (sports video editing / game analysis) and *Hilight for Schools*.
   - **Platform Hardware:** Google's Pixel hardware features have introduced "HiLight" branding.
4. **App Outgrew the Name:**
   - Highlighting is a rendering detail - the foundational purpose of the app is **capturing, organizing, searching, generating, and keeping code**.

---

## 3. Explored Naming Candidates & Research Findings

During the naming review, several naming directions and metaphors were investigated:

### 1. `CodePocket` (Runner-up)
- **Concept:** *Code you carry with you; keep your code close.*
- **Pros:** Excellent mobile-first metaphor; clean Google Play search availability; friendly and accessible.
- **Cons:** More of an abstract consumer brand metaphor than an immediate description of the developer artifact.

### 2. `DevPad`
- **Concept:** *A digital scratchpad for developers.*
- **Pros:** Resonant "scratchpad" metaphor that accommodates writing, querying AI, and saving quick notes.
- **Cons:** Severe conflict in developer tooling ecosystem:
  - *devPad* macOS developer toolkit (competing feature set with AI chat, editor, snippets, and SQLite browser).
  - *DevPad* VS Code extension for capturing notes and code snippets with tags and search.

### 3. `CodeKeep`
- **Concept:** *Save and keep your snippets.*
- **Pros:** Strong functional meaning; concise.
- **Cons:** Direct collisions with existing mobile apps (CodeKeep offline barcode/lock toolkit on Android/iOS) and inevitable confusion with Google Keep.

### 4. `CodeShelf`
- **Concept:** *Your personal library of code.*
- **Pros:** Great physical metaphor for curated code, tags, and languages.
- **Cons:** `codeshelf.app` already operates in the developer code-snippet space.

### 5. `CodeNest` / `CodeVault`
- **Concept:** *A home/secure repository for code.*
- **Cons:** `CodeNest` sounds like an enterprise web repository or team wiki; `CodeVault` carries strong password manager / encryption security baggage.

---

## 4. Candidate Comparison Matrix

| Candidate | Developer Clarity | Product Fit | Brandability | Google Play / Tooling Collision |
| :--- | :---: | :---: | :---: | :--- |
| **Snippet** | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐ | 🟢 Low threat (Generic terms on Play are small non-code utilities) |
| **CodePocket** | ⭐⭐⭐⭐ | ⭐⭐⭐⭐½ | ⭐⭐⭐⭐⭐ | 🟢 Very clean |
| **DevPad** | ⭐⭐⭐⭐ | ⭐⭐⭐⭐½ | ⭐⭐⭐⭐ | 🔴 Heavy (macOS app, VS Code extension, web tools) |
| **CodeShelf** | ⭐⭐⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐⭐⭐ | 🟡 Existing `codeshelf.app` snippet product |
| **CodeKeep** | ⭐⭐⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐⭐ | 🔴 Conflict with barcode app + Google Keep resemblance |
| **HiLight** | ⭐⭐ | ⭐⭐⭐ | ⭐⭐⭐ | 🔴 Conflicts with sports video app, school app, Pixel feature |

---

## 5. Why `Snippet` Won

### 1. The Fundamental Atomic Artifact
The user journey of the app follows a clear loop:
$$\text{Capture} \longrightarrow \text{Understand / AI} \longrightarrow \text{Edit} \longrightarrow \text{Save} \longrightarrow \text{Organize} \longrightarrow \text{Search} \longrightarrow \text{Export}$$

Across every one of these steps, the core entity being handled is a **code snippet**. The name `Snippet` describes the exact object developers care about.

### 2. The Minimalist "Single-Word Noun" Aesthetic
Top-tier, design-first developer and productivity tools embrace confident, single dictionary nouns:
- *Notes, Drafts, Files, Things, Bear, Linear, Raycast, Figma*
- Single-noun naming feels authoritative, built-in, uncluttered, and native.

### 3. Ergonomics on the Android Launcher
- **Length:** Exactly 7 characters.
- Fits cleanly on a single line under the app launcher icon on any screen density without truncation (`Snippet` vs. `CodePocket...` or `CodeJournal...`).

### 4. Search Reality on Google Play
While "snippet" is a broad dictionary word, existing apps on Google Play using the name are small, abandoned, or non-developer utilities (e.g., student campus boards, audio recorders, simple text expanders). There is no dominant, modern code notebook on Google Play owning the name **Snippet**.

---

## 6. Store Listing & ASO Strategy

To balance single-word launcher elegance with Google Play search discoverability:

### Formats
- **Launcher Display Name (Device UI):** `Snippet`
- **Google Play Store Title:** `Snippet - Code Notebook & AI`
- **Alternative Play Titles:**
  - `Snippet: Personal Code Notebook`
  - `Snippet - Code Journal & Gists`
- **Short Description (80 characters):**
  > *Your personal code notebook. Organize snippets, chat with AI, and sync Gists.*

---

## 7. App Icon & Visual Identity Ideas

With `Snippet`, the visual branding moves away from neon text-highlighter pens toward sharp, elegant developer motifs:

1. **The Modern Scissors / Cut Motif:** Stylized geometric scissors cutting along a clean code line.
2. **Code Brackets & Card (`{ ; }`):** A folded code document card with syntax-tinted curly braces or indent guides.
3. **Monogram `S`:** A continuous gradient ribbon or syntax-colored path forming a bold `S`.
4. **The Prism Splice:** A code tag or card illuminated by prism colors, paying homage to `compose-highlight`.

---

## 8. Migration & Rollout Checklist

When ready to execute the transition:

- [x] **Application Identity:**
  - Update `app_name` in [`app/src/main/res/values/strings.xml`](../../app/src/main/res/values/strings.xml) to `Snippet`.
  - Set Android `applicationId = "dev.hossain.codesnippet"` for Google Play while keeping Kotlin package `namespace = "dev.hossain.hilight"`.
- [ ] **UI Headers & Copy:**
  - Verify top app bar titles and empty states in [`SnippetListUi.kt`](../../feature/snippet-list/src/main/kotlin/dev/hossain/hilight/feature/snippetlist/SnippetListUi.kt).
  - Update Settings "About Application" description to reference *Snippet*.
- [ ] **Documentation:**
  - Update root [`README.md`](../../README.md), [`FEATURES.md`](FEATURES.md), [`DEV-GUIDE.md`](DEV-GUIDE.md), and [`AGENTS.md`](../../AGENTS.md).
- [ ] **Assets & Branding:**
  - Generate new launcher icon set (`ic_launcher`, adaptive icon vector) under the *Snippet* visual theme.
- [ ] **Play Store Listing:**
  - Update screenshots, promo banner, title (`Snippet - Code Notebook & AI`), and descriptions.

---

## 9. Technical Architecture: `applicationId` vs `namespace`

In modern Android development (AGP 7.0+), Android Gradle Plugin strictly decouples the Kotlin/Java package structure from the public application identifier.

### Official Android Developer Documentation
- [Set the Application ID (developer.android.com)](https://developer.android.com/build/configure-app-module#set-application-id)
- [Set the Namespace (developer.android.com)](https://developer.android.com/build/configure-app-module#set-namespace)
- [App Manifest Overview & Package Attribute](https://developer.android.com/guide/topics/manifest/manifest-intro#package-name)

### Key Architectural Concepts

| Concept | Property in `build.gradle.kts` | Role & Scope | Value in Snippet |
| :--- | :--- | :--- | :--- |
| **Namespace** | `android.namespace` | Governs the Kotlin/Java package namespace for generated `R` and `BuildConfig` classes and maps to the source file directory hierarchy. | `dev.hossain.hilight` |
| **Application ID** | `android.defaultConfig.applicationId` | Defines the unique identity of the application on the Android device, the Linux UID sandbox (`/data/data/<applicationId>/`), and the **Google Play Store listing URL**. | `dev.hossain.codesnippet` |

### Benefits of Using `dev.hossain.codesnippet` for `applicationId`
1. **Zero Code Refactoring:** No need to rename all 19 modules, package directories, import statements, Room entities, or Circuit inject keys. All Kotlin code remains cleanly scoped under `dev.hossain.hilight.*`.
2. **Branded Google Play Listing:** The public Play Store URL will be:
   ```text
   https://play.google.com/store/apps/details?id=dev.hossain.codesnippet
   ```
   This matches the app's brand and functionality cleanly.
3. **Dynamic Manifest & Authority Interpolation:**
   - In `app/src/main/AndroidManifest.xml`, authorities are already parameterized:
     ```xml
     android:authorities="${applicationId}.fileprovider"
     ```
   - In `core/export/SnippetImageExporter.kt`, the package name is dynamically queried from the Android runtime:
     ```kotlin
     "${context.packageName}.fileprovider"
     ```
     As documented in [Context.getPackageName()](https://developer.android.com/reference/android/content/Context#getPackageName()), this API always returns the `applicationId`, ensuring export and share intents stay fully in sync.
4. **Macrobenchmark Alignment:**
   - In `:benchmark`, macrobenchmarks (`StartupBenchmark.kt`, `ScrollBenchmark.kt`, `BaselineProfileGenerator.kt`) target `TARGET_PACKAGE = "dev.hossain.codesnippet"`.

### Crucial AGP Caveat: Fully Qualified `android:appComponentFactory`
> [!CAUTION]
> When `applicationId` differs from `namespace`, **`android:appComponentFactory` must use a fully-qualified class name** (e.g., `dev.hossain.hilight.di.ComposeAppComponentFactory`) in `AndroidManifest.xml`.
>
> While the Android Gradle Plugin (AGP) manifest merger automatically expands relative shorthand component names like `<activity android:name=".MainActivity">` to `dev.hossain.hilight.MainActivity` using the module `namespace`, it leaves `android:appComponentFactory=".di.ComposeAppComponentFactory"` untouched. At runtime, the Android OS package manager resolves relative class paths against the manifest `package` attribute (`applicationId = "dev.hossain.codesnippet"`), resulting in `ClassNotFoundException`. The OS then silently falls back to standard reflection (`MainActivity()`), which crashes constructor-injected components with:
> ```text
> Caused by: java.lang.InstantiationException: java.lang.Class<dev.hossain.hilight.MainActivity> has no zero argument constructor
> ```
> Always specify the full package name (`dev.hossain.hilight.*`) for `appComponentFactory`, `application`, and components.

### Important Google Play Constraint
> [!IMPORTANT]
> **Once an app is published to production on Google Play, its `applicationId` cannot be changed.** Doing so causes Google Play to treat updates as a completely separate, distinct application. Because Snippet is preparing for its initial Google Play release, setting `applicationId = "dev.hossain.codesnippet"` now is safe and recommended.

