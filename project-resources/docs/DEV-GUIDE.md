# Snippet - Developer & Architecture Guide

This guide provides deep technical documentation for developers, contributors, and agents working on the **Snippet** Android codebase.

---

## 🏗️ Architecture Overview

Snippet is architected as an offline-first, highly modular Android application adhering to strict Unidirectional Data Flow (UDF) and compile-time dependency injection across **19 decoupled modules**.

```text
                                       :app
                                         │
        ┌────────────────────────────────┼────────────────────────────────┐
        ▼                                ▼                                ▼
 :feature:snippet-list          :feature:snippet-detail          :feature:snippet-editor
 :feature:chat                  :feature:showcase                :feature:settings
 :feature:gist                           │
        │                                │                                │
        └────────────────────────────────┼────────────────────────────────┘
                                         ▼
                                   :core:screens (Circuit Screen keys navigation seam)
                                         │
        ┌───────────────────┬────────────┴───────┬────────────────────┐
        ▼                   ▼                    ▼                    ▼
   :core:highlight     :core:data          :core:designsystem    :core:export
        │                   │
        │             ┌─────┴───────┐
        ▼             ▼             ▼
   :core:model   :core:database  :core:network
                      │
                 :core:datastore

:benchmark (Isolated com.android.test module for Macrobenchmark & Baseline Profiles)
```

### Core Architectural Principles

1. **Unidirectional Data Flow via Slack Circuit**:
   - Every screen is structured into an immutable `CircuitUiState`, an `@CircuitInject`-annotated `Presenter` with an `eventSink: (UiEvent) -> Unit`, and a pure `@Composable Ui` function.
   - Presenters handle business logic and repository flows without holding Compose UI views; `Ui` composables never touch repositories or database DAOs directly.
2. **Strict Navigation Seam (`:core:screens`)**:
   - All Circuit `Screen` keys live in `:core:screens` and nowhere else.
   - **Feature-to-feature dependencies are strictly forbidden**. Screen transitions between features (e.g. from `SnippetDetail` to `GistEditor` or `Chat`) pass typed `Screen` instances to Circuit's `Navigator`. This rule is mechanically enforced on every build by the `./gradlew checkModuleBoundaries` task.
3. **Compile-Time Metro DI**:
   - Dependency injection is wired via [Metro](https://zacsweers.github.io/metro/) using Kotlin FIR compiler plugins.
   - Core modules declare `@ContributesTo(AppScope::class)` with module-owned `@BindingContainer` interfaces.
   - Interface implementations use `@ContributesBinding(AppScope::class)` with implicit constructor injection.
   - Built-in Circuit codegen (`enableCircuitCodegen = true`) automatically discovers and binds Circuit presenters and UIs without KSP overhead.
4. **Single Highlighting Seam (`:core:highlight`)**:
   - `:core:highlight` is the **only** module declaring a direct dependency on `dev.hossain:compose-highlight`.
   - All other feature modules consume high-level components (`CodeBlock`, `CodeEditor`, `StreamingCodeBlock`, `StreamingMarkdown`) transitively via `:core:highlight`'s `api()`.
5. **Zero-Flicker Streaming Markdown AST Integration**:
   - In `:feature:chat`, live LLM responses stream via Server-Sent Events (SSE).
   - Powered by `multiplatform-markdown-renderer` (`0.45.0`) with hoisted state (`retainState = true`) and a custom AST preprocessor that intercepts in-flight unclosed code fences (```` ``` ````), preventing screen flashes or layout thrashing during active token generation.
6. **Ambient Appearance Settings Propagation**:
   - `HiLightHighlightProvider` provides `LocalAppearanceSettings` at the root of the Compose hierarchy.
   - Highlighting components automatically resolve user font sizes, line heights, soft wrap, line numbers, and font families (`resolveMonospaceFontFamily`) from settings.

---

## 📦 Module Inventory (19 Modules)

| Module | Type | Primary Responsibility |
| :--- | :--- | :--- |
| **`:app`** | Application | Shell, `MainActivity`, Metro DI graph root, intent routing, and `ProfileInstaller` |
| **`:feature:snippet-list`** | Android Feature | Home screen, notebook list, tags bar, search query bar, and quick actions |
| **`:feature:snippet-detail`** | Android Feature | Code reader, copy/share bar, metadata viewer, remote code execution runner, and 1-tap export transitions |
| **`:feature:snippet-editor`** | Android Feature | Code editor with live syntax highlighting, language picker, code runner, and tag manager |
| **`:feature:chat`** | Android Feature | AI coding tutor with token-by-token streaming markdown and code blocks |
| **`:feature:showcase`** | Android Feature | Interactive gallery demonstrating `compose-highlight` themes and languages |
| **`:feature:settings`** | Android Feature | Appearance customization, syntax theme pickers, BYOK AI configuration, and Code Playground execution & attributions |
| **`:feature:gist`** | Android Feature | GitHub Gist PAT auth, cached gist browser, multi-file viewer, and Gist editor |
| **`:core:screens`** | Android Library | Centralized Circuit `Screen` navigation keys (navigation decoupling seam) |
| **`:core:highlight`** | Android Library | Encapsulated `compose-highlight` integration, theme registry, and code blocks |
| **`:core:model`** | JVM Library | Pure Kotlin domain models (Snippets, Tags, Gists, Settings) with zero Android dependencies |
| **`:core:data`** | Android Library | Repository implementations coordinating Room, DataStore, and Retrofit network |
| **`:core:database`** | Android Library | SQLite Room database with FTS4 full-text search, entities, and migrations |
| **`:core:datastore`** | Android Library | Preferences DataStore (appearance, non-sensitive settings) and Keystore-backed encrypted credential store |
| **`:core:network`** | Android Library | OkHttp SSE client for AI streaming, Retrofit `GitHubGistApi`, `PlaygroundApi` remote execution & attributions endpoints, and DTOs |
| **`:core:designsystem`** | Android Library | Material 3 Expressive theme tokens, typography, colors, and reusable components |
| **`:core:export`** | Android Library | Publication-quality code image rendering, gradients, and `FileProvider` sharing |
| **`:core:testing`** | Android Library | Fakes, test doubles, and sample test fixtures |
| **`:benchmark`** | Android Test | Standalone Macrobenchmark test module capturing Baseline Profiles |

---

## 🛠️ Development Setup & Workflow

### Prerequisites
- **Android Studio**: Quail / Meerkat or newer
- **Java / JDK**: 17
- **Android SDK**: `compileSdk = 37`, `targetSdk = 37`, `minSdk = 24`

### Building the Project
```bash
# Clone the repository
git clone https://github.com/hossain-khan/android-hi-light.git
cd android-hi-light

# Build debug APK
./gradlew assembleDebug
```

### Running Verification & Quality Gates
Snippet enforces strict quality gates. All of the following must pass before committing:

```bash
# 1. Format Kotlin source code
./gradlew formatKotlin

# 2. Run static analysis (ktlint)
./gradlew lintKotlin

# 3. Enforce feature boundary isolation (fails if :feature depends on another :feature)
./gradlew checkModuleBoundaries

# 4. Run unit tests across all modules
./gradlew testDebugUnitTest

# 5. Verify Roborazzi screenshot test goldens
./gradlew verifyRoborazziDebug
```

> [!TIP]
> If UI changes were intentional, update golden images with `./gradlew recordRoborazziDebug`.

---

## ⚡ Performance & Baseline Profiles

Snippet utilizes **Profile-Guided Optimization (PGO)** via Baseline Profiles to achieve sub-second cold starts and 120Hz frame rates on first install:

- **Source Profiles**: [`app/src/main/baseline-prof.txt`](../../app/src/main/baseline-prof.txt) and [`app/src/main/startup-prof.txt`](../../app/src/main/startup-prof.txt).
- **Benchmarking Engine**: Defined in [`:benchmark`](../../benchmark) with `BaselineProfileGenerator.kt`, `StartupBenchmark.kt`, and `ScrollBenchmark.kt`.
- **Regenerating Profiles**:
  ```bash
  # Launch emulator or connect device
  android emulator start Pixel_10_Pro_XL

  # Generate and extract profile rules
  ./gradlew :app:generateReleaseBaselineProfile -Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.suppressErrors=EMULATOR

  # Copy into src/main for version control
  cp app/src/release/generated/baselineProfiles/baseline-prof.txt app/src/main/baseline-prof.txt
  cp app/src/release/generated/baselineProfiles/startup-prof.txt app/src/main/startup-prof.txt
  ```

---

## 🔐 Credential Storage & Backup Policy

- **Credential Security**: Sensitive developer credentials (GitHub PATs and BYOK AI API keys) are **never** stored in plaintext DataStore Preferences. They are encrypted at rest using AES-256-GCM via `AndroidKeyStoreCipher` and stored in isolated private app storage (`files/credentials/`) managed by `SecureCredentialStore`. Non-sensitive configuration (themes, active provider, model name) remains in `user_preferences.preferences_pb`.
- **Backup & Data Extraction Policy**:
  - `backup_rules.xml` (API < 31) and `data_extraction_rules.xml` (API 31+) explicitly **exclude** `files/credentials/` from both cloud backup and device-to-device transfers. Hardware-bound Keystore keys cannot transfer across devices, preventing decryption errors and token leakage.
  - User snippet database (`databases/`) and appearance/theme preferences (`files/datastore/`) are safely included so user notes and preferences persist across backups.

---

## 🔑 Optional Local Configuration (BYOK)

To develop with live AI Chat or authenticated Edge Playground execution using local proxy keys, create a `local.properties` file in the root directory:
```properties
SERVICE_API_KEY=your-cloudflare-or-proxy-key-here
PLAYGROUND_AUTH_TOKEN=your-optional-edge-playground-token
```
*(Never commit `local.properties` or real credentials into source control.)*

---

## 📖 Further Reading
- [Complete Feature Inventory](FEATURES.md)
- [Design Guidelines & M3 Styling](DESIGN_GUIDELINES.md)
- [Release Process Guide](../../RELEASE.md)
- [Agent Constraints](../../AGENTS.md)
