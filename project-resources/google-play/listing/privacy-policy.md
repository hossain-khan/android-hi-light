# Privacy Policy for Snippet

> **Last Updated:** September 13, 2026  
> **Application ID:** `dev.hossain.codesnippet`  
> **Developer:** Hossain Khan (`contact@hossainkhan.com`)  

This Privacy Policy explains how **Snippet** ("we", "our", or "the application") handles information when you use our mobile application.

---

## 1. Summary: Offline-First & Zero Tracking

Snippet is built on an **offline-first, privacy-respecting architecture**:
- **No Personal Data Collected:** We do not collect, store, sell, or transmit your name, email, phone number, location, or personal identity.
- **No Analytics or Telemetry SDKs:** The application does not contain Google Analytics, Firebase Analytics, Sentry, Facebook SDK, or any marketing/advertising trackers.
- **No Advertising:** Snippet does not display advertisements or access your Android Advertising ID.

---

## 2. Information Handled on Your Device

### A. Local Code Snippets & Notes
All code snippets, tags, timestamps, and search indexes you create or import are saved **locally on your device** in a private SQLite database managed by Android Jetpack Room. We have no access to your code notebook.

### B. User Credentials & API Keys
If you configure an AI service API key (such as Cloudflare Workers AI or OpenRouter) or a GitHub Personal Access Token (PAT), these credentials are saved locally on your device in secure, private application storage (Android DataStore). Credentials are never transmitted to the application developer or any third party other than the specific API provider you configured.

---

## 3. Third-Party Service Interactions (User-Initiated)

Snippet does not run an intermediary server. Any external communication occurs directly between your device and the third-party service provider you explicitly interact with:

1. **GitHub API (`api.github.com`):**
   - When you connect a GitHub Personal Access Token to sync Gists, your device connects directly to GitHub's servers over secure HTTPS.
   - GitHub's processing of your data is governed by the [GitHub Privacy Statement](https://docs.github.com/en/site-policy/privacy-policies/github-privacy-statement).
2. **AI Language Model Providers (BYOK):**
   - When you prompt the AI Code Assistant, your query and configured API key are sent over secure HTTPS directly to your selected provider (e.g. Cloudflare Workers AI or OpenRouter).
   - Interaction data is governed by the privacy policy of the respective AI provider.

---

## 4. Device Permissions

Snippet requests only the minimal necessary permission to function:
- **`android.permission.INTERNET`:** Required solely for user-directed AI chat queries and GitHub Gist syncing.

Snippet does not request access to device location, contacts, calendar, camera, microphone, or external storage.

---

## 5. Data Retention & Deletion

Because all your data is stored locally on your device:
- You can delete any snippet, tag, or conversation at any time from within the app interface.
- You can clear your API keys or disconnect GitHub at any time in Settings.
- Clearing the application data in Android Settings or uninstalling the app permanently removes all local data from your device.

---

## 6. Open Source Transparency

Snippet is open source under the Apache 2.0 license. The complete source code, dependencies, and network logic are publicly verifiable at:  
[https://github.com/hossain-khan/android-hi-light](https://github.com/hossain-khan/android-hi-light)

---

## 7. Contact Us

If you have any questions or concerns regarding this Privacy Policy, please contact:
- **Email:** contact@hossainkhan.com
- **Website:** [https://hossain.dev](https://hossain.dev)
- **GitHub Issues:** [https://github.com/hossain-khan/android-hi-light/issues](https://github.com/hossain-khan/android-hi-light/issues)
