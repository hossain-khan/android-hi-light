# Contributing to Snippet

Thank you for your interest in contributing to Snippet! This guide covers the project setup, architecture rules, and verification steps required before submitting a pull request.

## Prerequisites

- Android Studio (latest stable) or JDK 17+
- Android SDK 37 (`compileSdk = 37`, `targetSdk = 37`, `minSdk = 24`)

## Getting Started

1. Fork the repository and clone your fork:
   ```bash
   git clone https://github.com/<your-username>/android-hi-light.git
   cd android-hi-light
   ```
2. Create a dedicated branch for your work:
   ```bash
   git checkout -b feature/<short-name>
   ```
   (or `fix/<short-name>` for bug fixes).

## Project Guidelines

- **Multi-Module Architecture**: Feature modules (`:feature:*`) may only depend on `:core:*` modules. Feature-to-feature dependencies are forbidden and enforced by `./gradlew checkModuleBoundaries`.
- **Navigation Keys**: All Circuit `Screen` keys live in `:core:screens`.
- **Syntax Highlighting**: `:core:highlight` is the only module that declares a direct dependency on `dev.hossain:compose-highlight`.
- **UI & Theming**: Use `MaterialTheme.colorScheme.*` tokens rather than hardcoded colors, and include `@ThemePreviews` for new composables.
- **Formatting & Linting**: The project uses Kotlinter (`ktlint`) and treats Kotlin compiler warnings as errors (`-Werror`).
- **Changelog**: Update `CHANGELOG.md` under `[Unreleased]` for user-facing features, bug fixes, or notable architectural changes.

## Verification Before Opening a PR

Run the full verification suite locally before committing:

```bash
./gradlew formatKotlin
./gradlew lintKotlin
./gradlew checkModuleBoundaries
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

If you modify Compose UI or screenshot-tested screens, also verify Roborazzi golden screenshots:

```bash
./gradlew verifyRoborazziDebug
```

## Pull Request Process

1. Push your branch to your fork and open a pull request against `main`.
2. Describe what changed, why, and how it was verified.
3. Ensure all CI checks and review feedback are addressed.
