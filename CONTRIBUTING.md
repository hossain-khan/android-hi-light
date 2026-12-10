# Contributing to Snippet

Thank you for your interest in contributing to Snippet! Please open an issue first to discuss proposal before making any pull-requests.

## Prerequisites

- Android Studio (latest stable) or JDK 17+
- Android SDK 37 (`compileSdk = 37`, `targetSdk = 37`, `minSdk = 24`)

## Getting Started

1. Fork the repository and clone your fork:
   ```bash
   git clone https://github.com/<your-username>/android-hi-light.git
   cd android-hi-light
   ```
2. Create a dedicated branch for your work (`feature/<short-name>` or `fix/<short-name>`).
3. Review the architecture rules, module boundaries, and styling constraints in [AGENTS.md](AGENTS.md) and the [Developer & Architecture Guide](project-resources/docs/DEV-GUIDE.md) (plus [DESIGN_GUIDELINES.md](project-resources/docs/DESIGN_GUIDELINES.md) for UI changes).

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

1. Update `CHANGELOG.md` under `[Unreleased]` for user-facing features, bug fixes, or notable changes.
2. Push your branch to your fork and open a pull request against `main`, describing what changed, why, and how it was verified.
3. Ensure all CI checks and review feedback are addressed.
