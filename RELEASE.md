# HiLight Release Guide

This document outlines the standard end-to-end process for cutting and publishing a new release of the **HiLight** Android application to GitHub and Google Play.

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
        versionCode = 5        // Increment by 1
        versionName = "0.5.0"  // Semantic versioning (Major.Minor.Patch)
    }
}
```

---

### 3. Update Changelog
In [`CHANGELOG.md`](CHANGELOG.md):
1. Rename the current `## [Unreleased]` section to the new version header with today's date:
   ```markdown
   ## [Unreleased]

   ## [0.5.0] - 2026-09-15
   ```
2. Ensure all user-facing features, architecture changes, and bug fixes are accurately cataloged following [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

---

### 4. Regenerate Baseline Profiles (Recommended for Major/Feature Releases)
When new screens, dependencies, or navigation flows are added, regenerate Baseline Profiles to guarantee **30–40% faster cold starts** on user devices:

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

### 6. Commit, Tag, and Push
Per `AGENTS.md` guidelines, **do not include Slack `Co-Authored-By` trailers in commits**.

```bash
# Stage changes
git add -A

# Commit release metadata
git commit -m "release: v0.5.0 - <brief summary of highlights>"

# Tag the release (use semver without 'v' prefix to match repo tags: 0.1.0, 0.2.0, 0.3.0, 0.4.0)
git tag -a 0.5.0 -m "HiLight 0.5.0 Release"

# Push commit and tags to GitHub
git push origin main --tags
```

---

### 7. Build Production Release Artifacts
Build the signed release Android App Bundle (`.aab`) and universal APK (`.apk`):

```bash
./gradlew :app:bundleRelease :app:assembleRelease
```

Artifact output locations:
- **AAB (for Google Play):** `app/build/outputs/bundle/release/app-release.aab`
- **APK (for direct testing/install):** `app/build/outputs/apk/release/app-release.apk`

---

### 8. Publish GitHub Release
Create the GitHub release and attach the packaged artifacts using the GitHub CLI:

```bash
gh release create 0.5.0 \
  app/build/outputs/apk/release/app-release.apk \
  app/build/outputs/bundle/release/app-release.aab \
  --title "0.5.0" \
  --notes-file <path-to-release-notes.md>
```

---

### 9. Google Play Console Upload
1. Log in to the [Google Play Console](https://play.google.com/console).
2. Select **HiLight** (`dev.hossain.hilight`).
3. Navigate to **Release > Internal testing** (or **Closed testing** / **Production**).
4. Create a new release and drag & drop `app/build/outputs/bundle/release/app-release.aab`.
5. Enter user-facing release notes extracted from `CHANGELOG.md`.
6. Review and roll out release.

---

## 🛠️ Quick Reference Commands

| Action | Command |
| :--- | :--- |
| **Full Validation** | `./gradlew formatKotlin lintKotlin checkModuleBoundaries testDebugUnitTest` |
| **Build Release AAB & APK** | `./gradlew :app:bundleRelease :app:assembleRelease` |
| **Generate Baseline Profile** | `./gradlew :app:generateReleaseBaselineProfile -Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.suppressErrors=EMULATOR` |
| **Record Screenshot Goldens** | `./gradlew recordRoborazziDebug` |
| **Check Module Boundaries** | `./gradlew checkModuleBoundaries` |
