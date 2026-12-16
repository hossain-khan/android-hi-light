<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="project-resources/gh-banner/readme-banner-dark.png">
    <source media="(prefers-color-scheme: light)" srcset="project-resources/gh-banner/readme-banner-light.png">
    <img alt="Snippet - Offline-first code notebook & compose-highlight showcase" src="project-resources/gh-banner/readme-banner-light.png" width="100%">
  </picture>
</p>

## 🌟 What is Snippet?

**Snippet** is an offline-first code notebook and developer companion for Android. It serves as the official live demonstration showcase for [`dev.hossain:compose-highlight`](https://github.com/hossain-khan/android-compose-highlight), bringing desktop-grade syntax highlighting to Jetpack Compose on mobile.

Capture code from anywhere - system share sheets, clipboard, local files, GitHub Gists, or AI coding conversations - and render it with publication-quality syntax highlighting, high-performance scrolling, and customizable editor themes.

<a href="https://play.google.com/store/apps/details?id=dev.hossain.codesnippet&pcampaignid=web_share" target="_blank"><img src="https://liquidlabs.ca/img/google-play.svg" height="40"></a>

---

## ✨ Highlights

- ⚡ **Flagship `compose-highlight` Showcase**: Experience fast, desktop-grade syntax highlighting in Jetpack Compose across 190+ languages and 8 bundled editor color themes (*Tomorrow*, *Tomorrow Night*, *Dracula*, *GitHub Dark/Light*, *Atom One Dark/Light*, and *Alucard*).
- 📓 **Personal Code Notebook**: Save, tag, and organize snippets locally. Instant full-text search powered by SQLite FTS4 lets you find any snippet, function, or tag in milliseconds.
- 🐙 **GitHub Gists Cloud Integration**: Connect your GitHub account with a Personal Access Token (PAT) to browse, view, and edit multi-file Gists with 1-tap import and export between your local notebook and GitHub.
- 💬 **AI Code Assistant (BYOK)**: Ask coding questions, debug syntax, and explore concepts with streaming responses, persistent conversation threads, 1-tap **Ask AI** from snippets/Gists, runnable code blocks, automatic title & tag generation (on Cloudflare Workers AI), and Markdown export. Supports Cloudflare Workers AI (Free) plus Bring Your Own Key (BYOK) for OpenRouter, OpenCode, or custom OpenAI-compatible endpoints.
- ▶️ **Code Playground & Execution**: Run code snippets remotely across Kotlin, Rust, Go, Python, TypeScript, Java, and Swift with instant compiler output, diagnostics, and metrics via community compiler runners (100% opt-in).
- 🖼️ **Styled Code Cards**: Turn snippets into beautiful, high-resolution code images with customizable padding, gradient backdrops, and macOS-style window controls (*Carbon / Ray.so style*) to share on social media or with your team.
- 🎨 **Custom Typography & Themes**: Tailor font sizing (10sp-24sp), monospace font families, line numbers, and theme switching to your exact reading preference.
- 🚀 **Blazing Fast**: Engineered with AndroidX Baseline Profiles for sub-second cold starts and smooth 120Hz scrolling out of the box.
- 🔒 **100% Private & Offline-First**: Zero ads, zero tracking SDKs, zero telemetry. All snippets, tags, and search indexes remain strictly on your device in a private SQLite Room database.

---

## 🛠️ Architecture & Tech Stack

Snippet uses a **19-module Android architecture**:
- **UI & Presentation:** Jetpack Compose, Material 3 Expressive, Slack Circuit (UDF architecture).
- **Dependency Injection:** Metro compile-time DI (no KSP/kapt overhead).
- **Data & Persistence:** Room SQLite with FTS4 full-text search, Android DataStore.
- **Syntax Highlighting:** Direct integration with `dev.hossain:compose-highlight`.
- **Performance & Benchmarking:** AndroidX Baseline Profiles & Macrobenchmark.

### 📚 Documentation
- 📖 **[Developer & Architecture Guide](project-resources/docs/DEV-GUIDE.md)**: Deep dive into the 19-module graph, Circuit UDF, Metro DI, and local setup.
- 📑 **[Complete Features Inventory](project-resources/docs/FEATURES.md)**: Screen-by-screen inventory of all app capabilities.
- 🎨 **[Design Guidelines](project-resources/docs/DESIGN_GUIDELINES.md)**: Material 3 Expressive styling, color systems, and component rules.
- 📦 **[Google Play Store Resources](project-resources/google-play/README.md)**: Plain-text store listing copy (Libraries & Demo category), Data Safety guide, and privacy policy.
- 🚀 **[Release Process Guide](RELEASE.md)**: Step-by-step checklist for cutting and publishing new releases.
- 🤝 **[Contributing Guide](CONTRIBUTING.md)**: Setup, PR workflow, and build/verification commands.
- 🤖 **[Agent Guidelines](AGENTS.md)**: Architectural boundaries and constraints for AI coding agents.

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
