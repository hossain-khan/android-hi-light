# HiLight

<div align="center">

[![Latest Release](https://img.shields.io/github/v/release/hossain-khan/android-hi-light?color=blue&label=Release)](https://github.com/hossain-khan/android-hi-light/releases)
[![Android Min SDK](https://img.shields.io/badge/minSdk-24-brightgreen.svg)](https://developer.android.com/)
[![Android Target SDK](https://img.shields.io/badge/targetSdk-37-blue.svg)](https://developer.android.com/)
[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

**A sleek personal code notebook for Android and the flagship showcase for [`dev.hossain:compose-highlight`](https://github.com/hossain-khan/android-compose-highlight).**

[Download Latest APK](https://github.com/hossain-khan/android-hi-light/releases/latest) • [Features](project-resources/docs/FEATURES.md) • [Developer Guide](project-resources/docs/DEV-GUIDE.md)

</div>

---

## 🌟 What is HiLight?

**HiLight** is an offline-first code notebook designed for developers and learners on Android. It lets you capture code from anywhere on your phone — system share sheets, clipboard, local files, GitHub Gists, or AI coding conversations — and renders it with genuine, publication-quality syntax highlighting.

---

## ✨ Highlights

- 📓 **Personal Code Journal**: Collect, tag, and organize snippets in your pocket. Full-text search (SQLite FTS4) lets you find any snippet instantly.
- ⚡ **True Syntax Highlighting**: Powered by [`dev.hossain:compose-highlight`](https://github.com/hossain-khan/android-compose-highlight) with support for 190+ programming languages and 8 designer themes (*Tomorrow*, *Dracula*, *GitHub Dark/Light*, *Atom One*, and more).
- 🐙 **GitHub Gist Cloud Integration**: Connect your GitHub account with a Personal Access Token to browse, view, and edit multi-file Gists offline, with 1-tap import and export between your local notebook and GitHub.
- 💬 **AI Coding Tutor (BYOK)**: Chat with AI coding models with streaming responses and live syntax-highlighted code blocks. Bring Your Own Key (BYOK) for OpenRouter, OpenCode, or use the built-in tutor.
- 🖼️ **Styled Image Cards**: Turn snippets into beautiful, high-resolution code cards with designer gradient backdrops (*Ray.so / Carbon style*) to share on social media or with your team.
- 🎨 **Custom Typography & Material 3**: Tailor font sizing (10sp–24sp), monospace font families, line numbers, and soft wrap to your exact reading preference.
- 🚀 **Blazing Fast**: Engineered with Baseline Profiles for sub-second cold starts and smooth 120Hz scrolling from the moment you install.

---

## 📲 Download & Install

- **Universal APK**: Download [`app-release.apk`](https://github.com/hossain-khan/android-hi-light/releases/latest) directly from GitHub Releases and install on any device running Android 7.0 (API 24) or newer.
- **Android App Bundle**: Download [`app-release.aab`](https://github.com/hossain-khan/android-hi-light/releases/latest) for Google Play distribution.

---

## 👨‍💻 For Developers & Contributors

HiLight is built with an enterprise-grade, **19-module architecture** showcasing modern Android development patterns: Jetpack Compose, Slack Circuit UDF, Metro compile-time DI, Room SQLite FTS4, and Macrobenchmarks.

For detailed architectural diagrams, module explanations, quality gate commands, and contribution guides, see our dedicated developer documentation:

- 📖 **[Developer & Architecture Guide](project-resources/docs/DEV-GUIDE.md)**: Deep dive into the 19-module graph, Circuit UDF, Metro DI, and local setup.
- 📑 **[Complete Features Inventory](project-resources/docs/FEATURES.md)**: Screen-by-screen inventory of all current app capabilities.
- 🎨 **[Design Guidelines](project-resources/docs/DESIGN_GUIDELINES.md)**: Material 3 Expressive styling, color systems, and component rules.
- 🚀 **[Release Process Guide](RELEASE.md)**: Step-by-step checklist for cutting and publishing new releases.
- 🤖 **[Agent Guidelines](AGENTS.md)**: Strict architectural rules and constraints for AI coding agents.

### Quick Build & Test Commands

```bash
# Build debug APK
./gradlew assembleDebug

# Run verification suite
./gradlew formatKotlin lintKotlin checkModuleBoundaries testDebugUnitTest
```

---

## 📄 License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.
