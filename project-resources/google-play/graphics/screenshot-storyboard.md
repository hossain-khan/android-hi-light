# Google Play Screenshot Storyboard & Marketing Copy

> **Target Device Formats:** Phone (Portrait), Tablet (Landscape/Adaptive Rail)  
> **Color Scheme:** Dark Mode (matching primary developer preference)  

This storyboard defines the exact visual flow and promotional copy for the 6 primary Google Play Store screenshots.

---

## Screenshot Flow Overview

```mermaid
flowchart LR
    S1["1. Unified Code Feed<br/><b>Your Code, Organized</b>"] --> S2["2. Syntax Highlighting<br/><b>Desktop-Grade Themes</b>"]
    S2 --> S3["3. AI Code Assistant<br/><b>Ask, Debug & Learn</b>"]
    S3 --> S4["4. Styled Code Cards<br/><b>Export & Share</b>"]
    S4 --> S5["5. GitHub Gists Sync<br/><b>Cloud Backup & Access</b>"]
    S5 --> S6["6. Live Syntax Editor<br/><b>Write & Tag on the Go</b>"]
    S6 --> S7["7. Code Playground<br/><b>Run Code Remotely</b>"]
```

---

## Screenshot Details

### 📱 Slide 1: Primary Value Proposition
- **Top Headline:** `Your Personal Code Notebook`
- **Sub-caption:** `Keep your snippets, clips, and code references in one fast, searchable stream.`
- **Screen Shown:** `SnippetListScreen` (populated with rich code snippets in Kotlin, Python, Rust, and TypeScript with language badges and tags).
- **Key Visual Elements:**
  - Search bar at the top with "Search snippets or tags...".
  - Clean card layout with syntax-highlighted snippets.
  - Floating action button to quickly add snippets.

---

### 📱 Slide 2: Syntax Highlighting & Themes
- **Top Headline:** `Desktop-Grade Syntax Highlighting`
- **Sub-caption:** `Powered by compose-highlight with dozens of dark & light themes.`
- **Screen Shown:** `SnippetDetailScreen` (full-screen code view showing a clean Kotlin coroutine or Rust async block highlighted in Dracula or GitHub Dark theme).
- **Key Visual Elements:**
  - Line numbers along the left edge.
  - Crisp, theme-matched token colors (keywords, strings, comments).
  - Language monogram emblem (`Kt` or `Rs`) and action buttons (Copy, Edit, Export, Share).

---

### 📱 Slide 3: AI Code Assistant
- **Top Headline:** `Smart AI Code Assistant`
- **Sub-caption:** `Ask coding questions, explain logic, and generate snippets in real time.`
- **Screen Shown:** `ChatScreen` (multi-turn conversation with topic emblem, code blocks, and language prompt chips).
- **Key Visual Elements:**
  - Topic emblem badge (`Kt Kotlin`, `Py Python`, `Go Go`).
  - Streaming markdown response with embedded syntax-highlighted code.
  - "Save to Notebook" 1-tap action button on code responses.

---

### 📱 Slide 4: Styled Code Card Generation
- **Top Headline:** `Turn Code into Beautiful Cards`
- **Sub-caption:** `Export Ray.so & Carbon-style high-resolution images for sharing.`
- **Screen Shown:** `SnippetExportSheet` / Code Card Preview (modal showing a styled code card with macOS-style window controls, radiant background gradient, and watermarked author tag).
- **Key Visual Elements:**
  - Window frame with red/yellow/green control dots.
  - Elegant background gradient with subtle radial glow.
  - Bottom controls: background color picker, padding slider, theme switcher.

---

### 📱 Slide 5: GitHub Gists Integration
- **Top Headline:** `Sync with GitHub Gists`
- **Sub-caption:** `Two-way sync. Browse multi-file gists and export snippets directly.`
- **Screen Shown:** `GistListScreen` (list of public and secret gists with file counts, descriptions, and commit timestamps).
- **Key Visual Elements:**
  - GitHub Octocat avatar and account badge.
  - Multi-file indicators (`3 files: Main.kt, build.gradle, README.md`).
  - One-tap "Import to Local Notebook" action.

---

### 📱 Slide 6: Live Ingestion & Syntax Editor
- **Top Headline:** `Capture & Edit Code on the Go`
- **Sub-caption:** `Live syntax highlighting as you type, tag management, and system share sheet ingestion.`
- **Screen Shown:** `SnippetEditorScreen` (editing a snippet with active keyboard, language selector dropdown, and tag editor).
- **Key Visual Elements:**
  - Language chip selector (`Kotlin`, `TypeScript`, `Rust`, etc.).
  - Colorized text input field with active cursor.
  - Tag chips (`#android`, `#coroutines`, `#compose`).

---

### 📱 Slide 7: Remote Code Playground
- **Top Headline:** `Run Code in 7+ Languages`
- **Sub-caption:** `Execute Kotlin, Rust, Go, Python, TypeScript, Java, and Swift with instant compiler output.`
- **Screen Shown:** `PlaygroundOutputBottomSheet` (terminal output bottom sheet showing standard output, execution duration, and compiler version badge).
- **Key Visual Elements:**
  - Terminal-styled execution card with monospace output.
  - Success status indicator (`Exit code 0`) and execution timing badge.
  - Upstream runner attribution footer.
