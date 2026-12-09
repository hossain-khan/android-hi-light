# Snippet

<div align="center">

**A personal code notebook for Android and the flagship demonstration showcase for [`dev.hossain:compose-highlight`](https://github.com/hossain-khan/android-compose-highlight).**

[Website](https://liquidlabs.ca/android/snippet/) • [Privacy](https://liquidlabs.ca/android/snippet/privacy.html) • [Terms](https://liquidlabs.ca/android/snippet/terms-of-service.html) • [Features](project-resources/docs/FEATURES.md) • [Developer Guide](project-resources/docs/DEV-GUIDE.md)

</div>

---

## 🌟 What is Snippet?

**Snippet** is an offline-first code notebook and developer companion for Android. It serves as the official live demonstration showcase for [`dev.hossain:compose-highlight`](https://github.com/hossain-khan/android-compose-highlight), bringing desktop-grade syntax highlighting to Jetpack Compose on mobile.

Capture code from anywhere - system share sheets, clipboard, local files, GitHub Gists, or AI coding conversations - and render it with publication-quality syntax highlighting, high-performance scrolling, and customizable editor themes.

<a href="https://play.google.com/store/apps/details?id=dev.hossain.codesnippet&pcampaignid=web_share" target="_blank"><img src="https://liquidlabs.ca/img/google-play.svg" height="40"></a>

---

## ✨ Highlights

- ⚡ **Flagship `compose-highlight` Showcase**: Experience fast, desktop-grade syntax highlighting in Jetpack Compose across 190+ languages and popular editor color themes (*Dracula*, *Monokai*, *GitHub Dark/Light*, *Nord*, *Solarized*, *Material Ocean*, and more).
- 📓 **Personal Code Notebook**: Save, tag, and organize snippets locally. Instant full-text search powered by SQLite FTS4 lets you find any snippet, function, or tag in milliseconds.
- 🐙 **GitHub Gists Cloud Integration**: Connect your GitHub account with a Personal Access Token (PAT) to browse, view, and edit multi-file Gists with 1-tap import and export between your local notebook and GitHub.
- 💬 **AI Code Assistant (BYOK)**: Ask coding questions, debug syntax, and explore concepts with streaming responses and live highlighted code blocks. Bring Your Own Key (BYOK) for Cloudflare Workers AI, OpenRouter, or custom OpenAI-compatible endpoints.
- ▶️ **Code Playground & Execution**: Run code snippets remotely across Kotlin, Rust, Go, Python, TypeScript, Java, and Swift with instant compiler output, diagnostics, and metrics via community compiler runners (100% opt-in).
- 🖼️ **Styled Code Cards**: Turn snippets into beautiful, high-resolution code images with customizable padding, gradient backdrops, and macOS-style window controls (*Carbon / Ray.so style*) to share on social media or with your team.
- 🎨 **Custom Typography & Themes**: Tailor font sizing (10sp-24sp), monospace font families, line numbers, and theme switching to your exact reading preference.
- 🚀 **Blazing Fast**: Engineered with AndroidX Baseline Profiles for sub-second cold starts and smooth 120Hz scrolling out of the box.
- 🔒 **100% Private & Offline-First**: Zero ads, zero tracking SDKs, zero telemetry. All snippets, tags, and search indexes remain strictly on your device in a private SQLite Room database.

---

## 👨‍💻 For Developers & Contributors

Snippet is designed as a reference implementation of state-of-the-art native Android craftsmanship. It features an enterprise-grade **multi-module architecture (19 modules)** demonstrating modern patterns:
- **UI & Presentation:** Jetpack Compose, Material 3 Expressive, Slack Circuit (UDF architecture).
- **Dependency Injection:** Metro compile-time DI (no KSP/kapt overhead).
- **Data & Persistence:** Room SQLite with FTS4 full-text search, Android DataStore.
- **Syntax Highlighting:** Direct integration with `dev.hossain:compose-highlight`.
- **Performance & Benchmarking:** AndroidX Baseline Profiles & Macrobenchmark.

### 📚 Documentation Links
- 📖 **[Developer & Architecture Guide](project-resources/docs/DEV-GUIDE.md)**: Deep dive into the 19-module graph, Circuit UDF, Metro DI, and local setup.
- 📑 **[Complete Features Inventory](project-resources/docs/FEATURES.md)**: Screen-by-screen inventory of all app capabilities.
- 🎨 **[Design Guidelines](project-resources/docs/DESIGN_GUIDELINES.md)**: Material 3 Expressive styling, color systems, and component rules.
- 📦 **[Google Play Store Resources](project-resources/google-play/README.md)**: Plain-text store listing copy (Libraries & Demo category), Data Safety guide, and privacy policy.
- 🚀 **[Release Process Guide](RELEASE.md)**: Step-by-step checklist for cutting and publishing new releases.
- 🤝 **[Contributing Guide](CONTRIBUTING.md)**: Setup, PR workflow, and local verification checklist.
- 🤖 **[Agent Guidelines](AGENTS.md)**: Architectural boundaries and constraints for AI coding agents.

### Quick Build & Test Commands

```bash
# Build debug APK
./gradlew assembleDebug

# Run verification suite (formatting, lints, architectural module boundaries, screenshot tests, and unit tests)
./gradlew formatKotlin lintKotlin checkModuleBoundaries testDebugUnitTest verifyRoborazziDebug
```

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
