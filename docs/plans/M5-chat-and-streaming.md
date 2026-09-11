# M5 — Chat & Streaming

**Goal:** Implement the `:feature:chat` module as an interactive AI coding tutor powered by `https://hossain.dev/api/ai-code-chat` with optional BYOK (OpenRouter / OpenAI-compatible), showcasing `StreamingSyntaxHighlightedCode` with interleaved markdown prose and syntax-highlighted code blocks.
**Parent:** [`README.md`](README.md) · **Spec:** [`../../specs/2026-09-10-hilight-demo-app-design.md`](../../specs/2026-09-10-hilight-demo-app-design.md) §4, §7
**Status:** Complete (Merged to main)
**Preconditions:** M4 merged.

---

## 1. Scope Fence

### In scope
- **Network Layer (`:core:network`):**
  - OkHttp-based SSE streaming client reading `text/event-stream`.
  - Cloudflare AI API client (`POST https://hossain.dev/api/ai-code-chat`) with `prompt`, `language`, `conversationHistory`, and `sessionId`.
  - Parser for SSE chunks supporting both `choices[0].delta.content` (Cloudflare Gemma / OpenRouter / OpenAI) and `response` (Workers AI fallback).
  - OpenRouter / Custom OpenAI-compatible endpoint support for BYOK.
  - Robust error handling: 400 Bad Request, 429 Rate Limited ("Daily learning limit reached"), 500 inference failure, and network timeouts.
- **Data & Preferences Layer (`:core:datastore`, `:core:data`):**
  - Settings for Chat: Active provider (Default Cloudflare vs OpenRouter BYOK vs Custom), API key, and optional model name.
  - `ChatRepository`:
    - `sendPrompt(prompt, language, history): Flow<String>` emitting accumulated response text.
    - Conversation session persistence (or in-memory session history for current conversation turns).
- **Markdown & Code Streaming Parsing (`:core:model` / `:core:highlight` / `:feature:chat`):**
  - Fast, pure-function markdown stream segmenter:
    - Splits streaming text into `List<ChatSegment>`: `Prose(text)` and `CodeBlock(language, code, isComplete)`.
    - Correctly handles unterminated code fences (e.g. ````kotlin\nval x = 1` while still streaming) so code highlights progressively without breaking or flickering.
- **Chat UI (`:feature:chat`):**
  - Material 3 Expressive chat interface:
    - User message bubbles.
    - Assistant message bubbles with mixed prose text and interactive syntax-highlighted code blocks (`StreamingCodeBlock` / `CodeBlock`).
    - Action row on each code block: "Copy Code", "Save to Notebook" (inserts into Room DB), and "Open in Editor".
    - Input bar with multi-line text input, quick language selector chip (Kotlin, Python, Rust, Swift, Go, etc.), Send button, and Stop generation button.
    - Empty state with curated developer prompt chips (e.g., "Explain Kotlin coroutines", "Write a debounce function in TypeScript", "Rust error handling").
    - Rate-limit banner and retry capability on error.
- **Settings UI (`:feature:settings`):**
  - "AI Chat Provider" configuration: Default (Free Cloudflare Demo), OpenRouter (BYOK with API key input), Custom endpoint.
- **Testing:**
  - Unit tests for SSE parser, Markdown segment splitter, `ChatRepository`, and `ChatPresenter`.
  - Roborazzi screenshot tests for Chat screen (empty state, active streaming, multi-turn conversation).

### Out of scope
- Audio input / voice (not planned).
- Multi-modal image attachments (not supported by endpoint).
- Benchmark & baseline profiles (Phase 4 / M6).

---

## 2. Architecture & Data Flow

```mermaid
flowchart TD
    subgraph UI [Feature: Chat]
        ChatScreen[ChatScreen]
        Presenter[ChatPresenter]
        Segmenter[MarkdownStreamSegmenter]
        CodeView[StreamingCodeBlock]
    end

    subgraph Data [Core: Data & DataStore]
        Repo[ChatRepositoryImpl]
        Settings[ChatSettingsDataStore]
        Snippets[SnippetRepository]
    end

    subgraph Net [Core: Network]
        ChatApi[ChatStreamingClient]
        SSE[OkHttp EventSource / Stream]
    end

    subgraph Backend [Remote AI Services]
        CF[Cloudflare: hossain.dev/api/ai-code-chat]
        OR[OpenRouter / OpenAI BYOK]
    end

    ChatScreen --> Presenter
    Presenter --> Segmenter
    Segmenter --> CodeView
    Presenter --> Repo
    Presenter --> Snippets
    Repo --> Settings
    Repo --> ChatApi
    ChatApi --> SSE
    SSE -->|Default| CF
    SSE -->|BYOK| OR
```

---

## 3. Checkpoints

### Checkpoint 5.1: Network Models & SSE Streaming Client
- Add models in `:core:network`:
  - `ChatApiRequest` (`prompt`, `language`, `conversationHistory`, `sessionId`).
  - `ChatMessageDto` (`role`, `content`).
  - `ChatChunkDto` (`choices`, `response`, `error`).
- Implement `ChatStreamingClient` with OkHttp `Request` executing streaming `ResponseBody.source().readUtf8Line()`.
- Unit test SSE chunk extraction with simulated network responses.

### Checkpoint 5.2: Chat Preferences & Data Layer
- Add Chat preferences in `:core:datastore` (`ChatProvider`: `CLOUDFLARE_DEMO`, `OPENROUTER_BYOK`, `CUSTOM`; `apiKey`; `customModel`).
- Create `ChatRepository` in `:core:data`:
  - Routes to Cloudflare or BYOK based on preferences.
  - Emits `Flow<String>` of accumulated text tokens.
- Add "AI Chat Settings" section in `:feature:settings`.

### Checkpoint 5.3: Markdown Stream Segmenter
- Create `MarkdownStreamSegmenter`:
  - Pure function parsing accumulated markdown into `List<ChatSegment>` (`Prose(text: String)`, `Code(language: String?, code: String, isComplete: Boolean)`).
  - Handles unterminated fences (````kotlin ...` without closing ```` `).
  - Comprehensive unit tests covering tricky edge cases (nested backticks, unclosed fences, multiple code blocks, prose before/after).

### Checkpoint 5.4: Presenter & Circuit UDF in `:feature:chat`
- Configure `feature/chat/build.gradle.kts`.
- Implement `ChatState` and `ChatEvent` (Send, Stop, ChangeLanguage, CopyCode, SaveToNotebook, OpenInEditor, Retry, ResetChat).
- Implement `ChatPresenter` with `@CircuitInject(ChatScreen::class, AppScope::class)`.
- Unit tests in `ChatPresenterTest`.

### Checkpoint 5.5: Chat UI & Material 3 Expressive Design
- Implement `ChatContent` with:
  - TopAppBar with Chat title, current language chip, and "Clear Conversation" action.
  - Empty state with prompt suggestion chips.
  - Chat message bubbles (user bubble right-aligned; assistant bubble left-aligned).
  - Interleaved prose text and `StreamingCodeBlock` with code action bar.
  - Bottom input bar with text field, language selector modal/menu, and Send/Stop toggle button.
  - Error banner (e.g. 429 rate limit or network offline).
- Add `@ThemePreviews` and `@DevicePreviews`.

### Checkpoint 5.6: App Wiring & Verification
- Wire `:feature:chat` into `app/build.gradle.kts`.
- Replace placeholder `ChatScreen.kt` in `:app`.
- Run `./gradlew checkModuleBoundaries`, `lintKotlin`, and `formatKotlin`.
- Add Roborazzi screenshot tests in `ChatScreenshotTest`.
- Install on Pixel emulator and test live conversation with `https://hossain.dev/api/ai-code-chat`.

---

## 4. Implementation Evolution & Enhancements

Following the initial M5 baseline, three major enhancements were introduced to significantly elevate UX and production readiness:

1. **Dynamic Model Discovery for BYOK Providers (`:core:network`, `:feature:settings`)**:
   - Added `ModelListDto` and API endpoints for OpenRouter (`GET /api/v1/models`) and OpenCode (`GET /v1/models`).
   - Added a dynamic model selection sheet in Settings so users can discover and pick from their plan's supported models (e.g. Claude 3.5 Sonnet, GPT-4o, DeepSeek, Llama 3) with real-time feedback.

2. **Zero-Flicker Streaming Markdown Engine (`:core:highlight`, `:feature:chat`)**:
   - Transitioned from manual regex chunking to `multiplatform-markdown-renderer` and `multiplatform-markdown-renderer-m3` (`v0.45.0`).
   - **State Hoisting**: Implemented `rememberMarkdownState(content, retainState = true)` to prevent layout jumps and stroboscopic flashes between incoming tokens.
   - **Defensive AST Interception**: Intercepts `codeFence` and `codeBlock` AST nodes via `markdownComponents(...)`. Implemented `extractCodeFenceInfo` to handle in-flight unclosed code fences seamlessly while streaming.
   - **Rich Code Actions**: Integrated `StreamingCodeBlock` with Copy, Save to Notebook, Open in Editor, and Export Image actions.

3. **Styled Code Image Export (`:core:export`)**:
   - Built styled code card preview bottom sheet with customizable padding, themes, and Android `FileProvider` export.
