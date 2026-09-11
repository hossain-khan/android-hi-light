# HiLight

<div align="center">

[![Android Min SDK](https://img.shields.io/badge/minSdk-24-brightgreen.svg)](https://android-developers.googleblog.com/)
[![Android Target SDK](https://img.shields.io/badge/targetSdk-37-blue.svg)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/kotlin-2.4-orange.svg)](https://kotlinlang.org)
[![Circuit](https://img.shields.io/badge/architecture-Circuit_UDF-purple.svg)](https://github.com/slackhq/circuit)
[![Metro](https://img.shields.io/badge/DI-Metro-success.svg)](https://zacsweers.github.io/metro/)
[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

**A personal code notebook for Android and the flagship showcase for [`compose-highlight`](https://github.com/hossain-khan/compose-highlight).**

</div>

---

## 🌟 Overview

**HiLight** is an offline-first personal code notebook for Android. It ingests code from anywhere on your device — share sheets, clipboard, text files, URLs, or AI chat answers — renders it with genuine syntax highlighting, and lets you organize, search, and export it.

HiLight is also the flagship production showcase for [`dev.hossain:compose-highlight`](https://github.com/hossain-khan/compose-highlight), exercising all of the library's capabilities across real-world workflows: static reading, live syntax-highlighted editing, and real-time token-by-token streaming code blocks.

---

## ✨ Features

- 📓 **Personal Code Notebook & Library**: Save, tag, organize, and search your snippets. Full-text search (FTS4) allows instant retrieval across your local code collection.
- ⚡️ **Rich Syntax Highlighting**: Powered by [`dev.hossain:compose-highlight`](https://github.com/hossain-khan/compose-highlight) with support for dozens of languages and 8 bundled themes (Tomorrow, Dracula, GitHub Dark/Light, Atom One, and more).
- 💬 **AI Coding Assistant & Streaming Chat**: Chat with AI assistants (Bring Your Own Key support for **OpenRouter** and **OpenCode**, plus built-in tutor proxy) with dynamic model discovery. Responses stream smoothly with zero-flicker markdown rendering and live syntax-highlighted code fences.
- 🛠️ **Syntax-Highlighted Code Editor**: Write and tweak code with real-time syntax highlighting, line numbers, automatic language detection, and custom tags.
- 🖼️ **Styled Image Export**: Transform snippets into beautiful, shareable high-resolution code cards with custom themes, padding, and styling via Android's `FileProvider`.
- 🎨 **Material 3 Expressive UI**: Fluid layouts following modern Material 3 Expressive guidelines, dynamic color adaptation, surface container tiers, ambient radial scrims, and full edge-to-edge support.
- 🛡️ **Graceful Degraded Mode**: Resilient UI architecture that falls back cleanly to monospace rendering with user feedback if WebView or highlighting services encounter exceptions.

---

## 🏗️ Architecture

HiLight is built with a strictly decoupled **17-module architecture** enforcing unidirectional data flow (UDF) and clean boundaries:

```text
                                       :app
                                         │
        ┌────────────────────────────────┼────────────────────────────────┐
        ▼                                ▼                                ▼
 :feature:snippet-list          :feature:snippet-detail          :feature:snippet-editor
 :feature:chat                  :feature:showcase                :feature:settings
        │                                │                                │
        └────────────────────────────────┼────────────────────────────────┘
                                         ▼
                                   :core:screens (Circuit Screen keys seam)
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
```

### Key Architectural Patterns

- **Circuit UDF**: UI logic is implemented as pure `Presenter` and `Ui` composables via [Slack Circuit](https://github.com/slackhq/circuit). Presenters emit immutable `State` and handle user events via `eventSink`.
- **Navigation Seam (`:core:screens`)**: Screen keys live in `:core:screens`. Feature modules never depend directly on other feature modules; cross-feature navigation is completely decoupled and enforced at build time.
- **Metro DI**: Dependency injection is wired at compile time using [Metro](https://zacsweers.github.io/metro/) (`@ContributesBinding`, `AppScope`), providing fast builds and clean graph validation.
- **Isolated Highlighting (`:core:highlight`)**: `:core:highlight` is the **only** module declaring a direct dependency on `dev.hossain:compose-highlight`. All other modules consume high-level components (`CodeBlock`, `StreamingMarkdown`, `StreamingCodeBlock`) transitively.
- **Streaming Markdown AST Integration**: Streaming LLM responses use `multiplatform-markdown-renderer` with state hoisting (`retainState = true`) and custom AST interception to parse in-flight unclosed code fences without layout jumping or blank flashes.

---

## 📦 Modules

| Module | Responsibility |
| --- | --- |
| `:app` | Application shell, navigation graph, Metro DI root, and intent routing |
| `:feature:snippet-list` | Notebook home, search, tags, saved & recent snippet lists |
| `:feature:snippet-detail` | Snippet reader, copy/share actions, metadata inspection |
| `:feature:snippet-editor` | Interactive code editor with live syntax highlighting & language picker |
| `:feature:chat` | AI coding assistant with token-by-token streaming markdown and code blocks |
| `:feature:showcase` | Interactive gallery demonstrating `compose-highlight` themes & languages |
| `:feature:settings` | Appearance settings, theme selection, font sizing, and BYOK AI providers |
| `:core:screens` | Circuit `Screen` navigation keys (decoupling seam between features) |
| `:core:highlight` | Wrapper around `compose-highlight`, theme registry, streaming markdown |
| `:core:model` | Pure JVM domain models (zero Android or Compose dependencies) |
| `:core:data` | Repository implementations coordinating local and remote sources |
| `:core:database` | Room database with SQLite FTS4 full-text search and migrations |
| `:core:datastore` | User preferences and appearance settings persistence |
| `:core:network` | Retrofit & OkHttp client for Server-Sent Events (SSE) AI streaming |
| `:core:designsystem` | Material 3 Expressive theme, typography, previews, and visual tokens |
| `:core:export` | High-res snippet image rendering and Android `FileProvider` sharing |
| `:core:testing` | Test doubles, fakes, and sample fixtures |

---

## 🚀 Getting Started

### Prerequisites

- **Android Studio**: Ladybug / Meerkat or newer
- **JDK**: Java 17
- **Android SDK**: `compileSdk = 37`, `minSdk = 24`

### Building the Project

Clone the repository and build debug APK:

```bash
git clone https://github.com/hossain-khan/android-hi-light.git
cd android-hi-light
./gradlew assembleDebug
```

### Running Quality Gates

HiLight maintains strict code quality and architectural integrity. Before submitting code, run:

```bash
# Format Kotlin source code
./gradlew formatKotlin

# Run Ktlint static analysis
./gradlew lintKotlin

# Enforce feature module separation (bans feature-to-feature dependencies)
./gradlew checkModuleBoundaries

# Run unit tests across all 17 modules
./gradlew testDebugUnitTest
```

### AI Chat Configuration (Optional)

The AI chat feature supports Bring Your Own Key (BYOK):
1. Launch the app and navigate to **Settings** → **AI Provider Settings**.
2. Select **OpenRouter** or **OpenCode** and enter your personal API key.
3. Tap **Fetch Models** to dynamically discover and select your preferred model (e.g., Claude 3.5 Sonnet, GPT-4o, DeepSeek, Llama 3).

---

## 📚 Documentation

- [Agent & Architecture Guidelines](AGENTS.md)
- [Design Guidelines & M3 Styling](docs/DESIGN_GUIDELINES.md)
- [HiLight Design Specification](docs/specs/2026-09-10-hilight-demo-app-design.md)
- [Implementation Plans & Milestones](docs/plans/README.md)

---

## 📄 License

```text
MIT License

Copyright (c) 2026 Hossain Khan

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```
