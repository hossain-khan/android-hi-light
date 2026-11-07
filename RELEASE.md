# Snippet Release Guide

This document outlines the standard end-to-end process for cutting and publishing a new release of the **Snippet** Android application to GitHub and Google Play.

---

## 📋 Prerequisites

Ensure your local development environment meets the following requirements:
- **Java / JVM:** 17
- **Android SDK:** `compileSdk = 37`, `targetSdk = 37`, `minSdk = 24`
- **GitHub CLI (`gh`):** Installed and authenticated with repository permissions (`gh auth status`)
- **Android Virtual Device (AVD) / Hardware Device:** For generating Baseline Profiles (API 28+ recommended)

---

## 🚀 Release Process (Step-by-Step)

### 1. Pre-Release Verification
Run the verification suite across all 19 modules to ensure tests, lint rules, and architectural boundaries pass cleanly:

```bash
# Code formatting & lint
./gradlew formatKotlin lintKotlin

# Verify feature isolation (no feature-to-feature dependencies)
./gradlew checkModuleBoundaries

# Run unit tests across all modules
./gradlew testDebugUnitTest

# Verify Roborazzi screenshot test goldens
./gradlew verifyRoborazziDebug
```

> [!NOTE]
> If UI changes were intentional, update golden images first with `./gradlew recordRoborazziDebug`.

---

### 2. Version Bump
Update the version code and name in [`app/build.gradle.kts`](app/build.gradle.kts):

```kotlin
android {
    defaultConfig {
        versionCode = 11        // Increment by 1
        versionName = "0.11.0"  // Semantic versioning (Major.Minor.Patch)
    }
}
```

---

### 3. Update Changelog
In [`CHANGELOG.md`](CHANGELOG.md):
1. Rename the current `## [Unreleased]` section to the new version header with today's date:
   ```markdown
   ## [Unreleased]

   ## [0.11.0] - 2026-09-20
   ```
2. Ensure all user-facing features, architecture changes, and bug fixes are accurately cataloged following [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

---

### 4. Regenerate Baseline Profiles (Recommended for Major/Feature Releases)
When new screens, dependencies, or navigation flows are added, regenerate Baseline Profiles to guarantee **30-40% faster cold starts** on user devices:

1. **Start an Android Emulator or connect a device:**
   ```bash
   android emulator start Pixel_10_Pro_XL
   # Or launch via Android Studio Device Manager
   ```

2. **Generate profile rules via Macrobenchmark:**
   ```bash
   ./gradlew :app:generateReleaseBaselineProfile -Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.suppressErrors=EMULATOR
   ```

3. **Sync profile files into source control:**
   ```bash
   cp app/src/release/generated/baselineProfiles/baseline-prof.txt app/src/main/baseline-prof.txt
   cp app/src/release/generated/baselineProfiles/startup-prof.txt app/src/main/startup-prof.txt
   ```

4. **Stop emulator (optional):**
   ```bash
   adb emu kill
   ```

---

### 5. Documentation & Guidelines Sync
Keep project documentation aligned with the new version:
- Update version in [`project-resources/docs/FEATURES.md`](project-resources/docs/FEATURES.md) header and TOC.
- If new modules were created, verify module count in [`AGENTS.md`](AGENTS.md) and [`project-resources/docs/plans/README.md`](project-resources/docs/plans/README.md).

---

### 6. Create Dedicated Branch, Commit, and PR

Follow the repository workflow by cutting a dedicated release branch:

```bash
# Create dedicated release branch
git checkout -b release/<version>

# Stage changes
git add -A

# Commit release metadata
git commit -m "release: v<version> - <brief summary of highlights>"

# Push branch and open Pull Request
git push -u origin release/<version>
gh pr create --title "Release v<version> (versionCode <code-number>)" --body "..."
```

Once the PR is reviewed and merged into `main`:

```bash
# Switch to main and pull latest
git checkout main
git pull origin main

# Tag the release (use semver without 'v' prefix to match repo tags: 0.26.1, etc.)
git tag -a <version> -m "Snippet <version> Release"

# Push tag to GitHub
git push origin <version>
```

---

### 7. Publish GitHub Release
Publish the release on GitHub using the GitHub CLI or GitHub Web UI.

```bash
gh release create 0.10.0 \
  --title "0.10.0" \
  --notes-file <path-to-release-notes.md>
```

> [!TIP]
> **No manual artifact upload needed!** You no longer need to build release artifacts locally or supply `.apk` and `.aab` file arguments. Creating the GitHub release automatically triggers the [Android Release Build](.github/workflows/android-release.yml) GitHub Actions workflow.

---

### 8. Automated CI Release Build & Asset Attachment
Once the GitHub release is published, GitHub Actions automatically executes the release pipeline:

1. **Production Keystore Setup:** Decodes the secure release keystore from repository secrets (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`).
2. **Release Build:** Executes `./gradlew assembleRelease bundleRelease`.
3. **Cryptographic Signature Verification:** Verifies the APK's cryptographic signature against the production keystore's SHA-256 fingerprint using `apksigner`.
4. **Asset Attachment:** Automatically uploads and attaches `app-v<version>.apk` and `app-v<version>.aab` directly to the published GitHub release.
5. **Workflow Artifacts:** Saves the built APK and AAB in GitHub Actions run artifacts with 90-day retention.

> [!IMPORTANT]
> **Release Signing Fails Closed:** Release builds (`assembleRelease`, `bundleRelease`) strictly require production signing credentials and fail closed - they will **never** fall back to `debug.keystore` or default passwords.
> Furthermore, R8 minification (`isMinifyEnabled = true`) and resource shrinking (`isShrinkResources = true`) are enforced for production artifacts.
>
> **Manual Local Build:** If producing release artifacts locally without CI, provide credentials via environment variables or Gradle properties (`-P`):
> ```bash
> KEYSTORE_FILE=path/to/release.keystore \
> KEYSTORE_PASSWORD=your-keystore-password \
> KEY_ALIAS=your-key-alias \
> ./gradlew :app:bundleRelease :app:assembleRelease
> ```
> Artifacts will be generated in `app/build/outputs/bundle/release/` and `app/build/outputs/apk/release/`.

---

### 9. Google Play Console Upload & Release Verification
1. Download the signed release `.aab` bundle directly from the published GitHub release:
   ```bash
   gh release download <tag> -p "*.aab"
   ```
   *(Or download `app-v<version>.aab` directly from the release page on GitHub).*
2. Log in to the [Google Play Console](https://play.google.com/console).
3. Select **Snippet** (`dev.hossain.codesnippet`).
4. Navigate to **Release > Production** (or **Internal testing** / **Closed testing**).
5. Create a new release and drag & drop the downloaded `app-v<version>.aab`.
6. Enter user-facing release notes extracted from `CHANGELOG.md`.
7. Review and roll out release.
8. **Live Store Verification:** Once Google Play completes review and publication, verify the live listing, screenshots, and installed app update on the [Google Play Store](https://play.google.com/store/apps/details?id=dev.hossain.codesnippet).

---

## 🛠️ Quick Reference Commands

| Action | Command |
| :--- | :--- |
| **Full Validation** | `./gradlew formatKotlin lintKotlin checkModuleBoundaries testDebugUnitTest` |
| **Publish GitHub Release** | `gh release create <tag> --title "<tag>" --notes-file <notes.md>` |
| **Download Release AAB** | `gh release download <tag> -p "*.aab"` |
| **Local Release Build (Optional)** | `./gradlew :app:bundleRelease :app:assembleRelease` |
| **Generate Baseline Profile** | `./gradlew :app:generateReleaseBaselineProfile -Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.suppressErrors=EMULATOR` |
| **Record Screenshot Goldens** | `./gradlew recordRoborazziDebug` |
| **Check Module Boundaries** | `./gradlew checkModuleBoundaries` |

