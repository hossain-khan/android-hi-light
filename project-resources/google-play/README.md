# Google Play Distribution & Store Listing Guide

> **Application Name:** `Snippet`  
> **Google Play Application ID:** `dev.hossain.codesnippet`  
> **Google Play Store URL:** [dev.hossain.codesnippet](https://play.google.com/store/apps/details?id=dev.hossain.codesnippet)  
> **Current Version:** `0.12.0` (versionCode `12`)  
> **Target SDK:** `compileSdk = 37`, `targetSdk = 37`, `minSdk = 24`  

This directory contains all documentation, marketing copy, graphics specifications, and release notes required to publish and maintain **Snippet** on the Google Play Store Console.

---

## 📁 Directory Structure

```
project-resources/google-play/
├── README.md                           # This master guide and Play Console checklist
├── listing/
│   ├── store-listing.txt              # Plain-text Title, short & full description, keywords, tags
│   ├── data-safety-guidance.md        # Exact answers for Google Play Data Safety declaration
│   ├── privacy-policy.md              # Complete, developer-friendly privacy policy
│   └── content-rating-answers.md      # Questionnaire answers for IARC rating (Everyone / PEGI 3)
├── release-notes/
│   ├── README.md                      # Release notes naming convention & rules
│   ├── 6-v0.6.0-release-notes.txt     # Release notes for v0.6.0 (under 500 characters)
│   ├── 7-v0.7.0-release-notes.txt     # Release notes for v0.7.0 (under 500 characters)
│   ├── 8-v0.8.0-release-notes.txt     # Release notes for v0.8.0 (under 500 characters)
│   ├── 9-v0.9.0-release-notes.txt     # Release notes for v0.9.0 (under 500 characters)
│   └── 10-v0.10.0-release-notes.txt   # Release notes for v0.10.0 (under 500 characters)
└── graphics/
    ├── README.md                      # Graphic asset specifications (App icon, Feature Graphic, Screenshots)
    └── screenshot-storyboard.md       # Visual storyboard & marketing copy for 6-8 store screenshots
```

---

## 🚀 Google Play Console Launch Checklist

Use this step-by-step checklist when preparing a new release in the [Google Play Console](https://play.google.com/console):

### 1. App Setup & Policy Declarations
- [ ] **Privacy Policy:** Link to [Privacy Policy](https://liquidlabs.ca/android/snippet/privacy.html) (also mirrored locally in [listing/privacy-policy.md](listing/privacy-policy.md)).
- [ ] **App Access:** Select "All functionality is available without special access" (or BYOK note).
- [ ] **Ads:** Select "No, my app does not contain ads".
- [ ] **Content Rating:** Complete questionnaire using [Content Rating Answers](listing/content-rating-answers.md) (Expected: Everyone / PEGI 3).
- [ ] **Target Audience:** Select 13+ (Developers, students, hobbyists).
- [ ] **Data Safety:** Complete questionnaire using [Data Safety Guidance](listing/data-safety-guidance.md).
- [ ] **Financial Features:** Select "My app doesn't provide any financial features".
- [ ] **Government Apps:** Select "No".

### 2. Store Presence & Listing
- [ ] **App Name:** `Snippet — Code Notebook & AI` (28 chars, see [Store Listing](listing/store-listing.txt)).
- [ ] **Short Description:** `Code notebook & demo for the compose-highlight Jetpack Compose library.` (71 chars).
- [ ] **App Category:** `Libraries & Demo` (`LIBRARIES_AND_DEMO`, Secondary: `Tools / Productivity`).
- [ ] **Tags:** `Developer tools`, `Programming`, `Code editor`, `Software libraries`, `Demo`.
- [ ] **Contact Details:** Email (`contact@hossainkhan.com`), Website (`https://liquidlabs.ca/android/snippet/`).

### 3. Graphic Assets
- [ ] **App Icon:** 512 × 512 px PNG (32-bit with alpha).
- [ ] **Feature Graphic:** 1024 × 500 px PNG/JPG (no alpha).
- [ ] **Phone Screenshots:** At least 4-6 high-res screenshots (see [Screenshot Storyboard](graphics/screenshot-storyboard.md)).
- [ ] **7-inch & 10-inch Tablet Screenshots:** At least 1 screenshot per form factor.

### 4. Build & Release
- [ ] Obtain signed Android App Bundle (AAB):
  ```bash
  # Option A (Recommended): Download from GitHub Release
  gh release download 0.12.0 -p "*.aab"

  # Option B (Manual local build fallback):
  ./gradlew bundleRelease
  ```
- [ ] Create release in **Production** (or **Closed Testing** / **Internal Testing**).
- [ ] Paste release notes from [`release-notes/12-v0.12.0-release-notes.txt`](release-notes/12-v0.12.0-release-notes.txt).
- [ ] Review rollout percentage and submit for review.

