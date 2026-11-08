# Google Play Data Safety Declaration Guide

> **Application:** `Snippet` (`dev.hossain.codesnippet`)  
> **Target Version:** `0.26.2`  
> **Last Updated:** November 2026  

This document provides exact, verified answers for the Google Play Console **Data Safety** questionnaire.

---

## 1. Data Collection and Sharing Overview

| Question in Play Console | Recommended Answer | Rationale |
| :--- | :--- | :--- |
| **Does your app collect or share any of the required user data types?** | **No** *(or "Yes" only for user-initiated network endpoints below)* | Snippet has **no telemetry SDKs**, **no analytics**, **no ads**, and **no third-party tracking**. All notes, tags, and database records remain strictly on the local device. |
| **Is all of the user data collected by your app encrypted in transit?** | **Yes** | All network communications (AI streaming and GitHub Gist syncing) occur exclusively over **HTTPS/TLS 1.3**. |
| **Do you provide a way for users to request that their data be deleted?** | **Yes** | Users can delete individual snippets, reset API keys, delete Gists, or clear all app data via Android App Settings / uninstall. |

---

## 2. Data Types Breakdown

### A. Personal Info (Name, Email, Address, Phone, etc.)
- **Collected?** No.
- **Shared?** No.

### B. Financial Info (Credit card, Bank info, etc.)
- **Collected?** No.
- **Shared?** No.

### C. Health & Fitness
- **Collected?** No.
- **Shared?** No.

### D. Messages (SMS, Emails, etc.)
- **Collected?** No.
- **Shared?** No.

### E. Photos & Videos
- **Collected?** No.
- **Shared?** No.
*(Exported code cards are generated locally in cache and shared solely via Android's native system Intent chooser).*

### F. Audio Files
- **Collected?** No.
- **Shared?** No.

### G. Files and Docs
- **Collected?** No *(Local SQLite database only; never uploaded to developer servers).*
- **Shared?** No.

### H. App Activity & Performance Info (Page views, Crashes, Diagnostics)
- **Collected?** No.
- **Shared?** No.
*(Snippet does NOT include Firebase Crashlytics, Google Analytics, Sentry, or any third-party diagnostics SDK).*

### I. Device or Other IDs (Advertising ID, IMEI, etc.)
- **Collected?** No.
- **Shared?** No.

---

## 3. Ephemeral User-Directed Network Activity (API Integrations)

When using **AI Code Assistant**, **GitHub Gists**, or **Code Playground**, Snippet interacts with third-party APIs **directly from the device** upon explicit user action:

1. **GitHub Gists (`api.github.com`):**
   - If the user provides a GitHub Personal Access Token (PAT), Snippet queries GitHub to fetch or export Gists.
   - The token is encrypted at rest using Android Keystore (AES-256-GCM) in secure private storage, excluded from cloud backups and device transfers, and never sent to any intermediary server.
2. **AI Code Assistant (Cloudflare / OpenRouter BYOK):**
   - The user's prompt text and API key are transmitted directly to the chosen provider via HTTPS.
   - API keys are encrypted at rest with Android Keystore, excluded from backups, and stored solely on the device.
   - Snippet operates on a **BYOK (Bring Your Own Key)** model; the developer runs no proxy or user tracking backend.
3. **Remote Code Execution Playground (Opt-In):**
   - When Code Execution is explicitly enabled by the user in Settings and the user taps "Run", the source code of the snippet is transmitted over secure HTTPS to remote community compiler runners (such as JetBrains Kotlin Playground, Rust Playground, Go Playground, Compiler Explorer, or Codapi) for sandboxed compilation and execution.
   - Zero network requests are made when Code Execution is disabled. No personal identifiers or authentication secrets are transmitted.

---

## 4. Permissions Disclosure

Snippet requests only **1 permission** in its `AndroidManifest.xml`:
- `android.permission.INTERNET`: Used exclusively to communicate with the user-configured AI assistant endpoint, GitHub Gist API, and opt-in code execution runners over HTTPS.
- No storage permissions (Scoped Storage / cacheDir FileProvider used for image exports).
- No location permissions.
- No camera or microphone permissions.
