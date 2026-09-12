# M6 — GitHub Gist Integration (Cloud Code Journal)

**Goal:** Integrate GitHub Gist into HiLight as a cloud companion for code journaling. Users can authenticate with a GitHub Personal Access Token (PAT), browse and search their public/secret Gists offline via Room caching, inspect multi-file Gists with full syntax highlighting via a tabbed file switcher, perform full CRUD operations (create, edit, delete), import Gists into local notebook snippets, and export local snippets directly to GitHub Gists.

**Parent:** [`README.md`](README.md) · **Spec:** [`../specs/2026-09-10-hilight-demo-app-design.md`](../specs/2026-09-10-hilight-demo-app-design.md)
**Status:** Draft / Ready for Implementation
**Preconditions:** M5 merged, 0.3.0 released.

---

## 1. Scope Fence

### In Scope

- **Data Models (`:core:model`):**
  - Pure JVM models: `Gist`, `GistFile`, `GistOwner`, `GitHubUser`, `GitHubAuthState`, `GistVisibility` (Public / Secret).
  - Domain request payloads: `CreateGistRequest`, `UpdateGistRequest`.
- **Network Layer (`:core:network`):**
  - Retrofit service `GitHubGistApi`:
    - `GET /user`: Validates token and fetches user profile (username, avatar URL, gist counts).
    - `GET /gists`: Lists authenticated user's gists (paginated).
    - `GET /gists/{gist_id}`: Fetches complete gist details and full file contents.
    - `POST /gists`: Creates a new gist (public or secret) with one or more files.
    - `PATCH /gists/{gist_id}`: Updates gist description, file contents, or renames/deletes files.
    - `DELETE /gists/{gist_id}`: Deletes a gist.
  - OkHttp `GitHubAuthInterceptor`: Dynamically injects `Authorization: Bearer <token>`, `Accept: application/vnd.github+json`, and `X-GitHub-Api-Version: 2022-11-28`.
- **Database & Cache Layer (`:core:database`):**
  - Room entities:
    - `GistEntity`: `id`, `description`, `isPublic`, `htmlUrl`, `ownerLogin`, `ownerAvatarUrl`, `createdAt`, `updatedAt`, `filesCount`.
    - `GistFileEntity`: `gistId` (foreign key with cascade delete), `filename`, `language`, `rawUrl`, `size`, `content`.
  - `GistDao`: Reactive flows for gists list, single gist query with files, upsert, and delete.
- **Preferences Layer (`:core:datastore`):**
  - `GitHubAuthDataStore`: Securely persists encrypted/protected PAT, cached user profile info (`username`, `avatarUrl`, `name`, `publicGists`, `privateGists`), and last sync timestamp.
- **Repository Layer (`:core:data`):**
  - `GistRepository`:
    - Reactive `val gists: Flow<List<Gist>>` and `val authState: Flow<GitHubAuthState>`.
    - `saveToken(token: String): Result<GitHubUser>`: Validates against `/user` and stores profile.
    - `clearToken(): Result<Unit>`: Logs out and clears cached remote gists.
    - `refreshGists(): Result<Unit>`: Pulls user gists from GitHub API and synchronizes Room database.
    - `getGist(gistId: String): Flow<Gist?>`: Reactive local gist detail with live updates.
    - `createGist(request: CreateGistRequest): Result<Gist>`: Creates on GitHub and caches locally.
    - `updateGist(gistId: String, request: UpdateGistRequest): Result<Gist>`.
    - `deleteGist(gistId: String): Result<Unit>`: Deletes remotely and drops from Room.
    - `importGistFileToSnippet(gistId: String, filename: String): Result<Snippet>`: Maps file to local Room `Snippet`.
    - `exportSnippetToGist(snippetId: Long, isPublic: Boolean): Result<Gist>`: Uploads local snippet as a new Gist.
- **Circuit Navigation Screens (`:core:screens`):**
  - `GistListScreen : Screen`: Hub showing user's Gists, search, filter chips (All / Public / Secret), pull-to-refresh, empty states (unauthenticated CTA vs no gists), FAB to create.
  - `GistDetailScreen(val gistId: String) : Screen`: Tabbed file switcher, syntax highlighting, copy, share, import to local notebook, edit, delete.
  - `GistEditorScreen(val gistId: String? = null, val initialSnippetId: Long? = null) : Screen`: Create new or edit existing Gist with file manager and code editor.
  - `GitHubAuthScreen : Screen`: Token setup with guide links, input field with visibility toggle, token validation state, and disconnect button.
- **UI & Feature Module (`:feature:gist`):**
  - Pure Circuit UIs and Presenters with Metro DI.
  - Material 3 Expressive styling, container tiers, token badges, ambient glow accents.
  - `@ThemePreviews` and `@DevicePreviews` on all composables.
- **Integration Points (`:feature:snippet-list`, `:feature:snippet-detail`, `:feature:settings`):**
  - Top app bar icon in `SnippetListScreen` navigating to `GistListScreen`.
  - "GitHub Integration" navigation tile in `SettingsScreen`.
  - "Export to GitHub Gist" action in `SnippetDetailScreen` / `SnippetExportBottomSheet`.
- **Testing:**
  - Unit tests for Retrofit API, `GistRepository`, `GistDao`, Presenters.
  - Roborazzi screenshot tests for all Gist screens and states.

### Out of Scope

- GitHub OAuth web authorization server / deep-link proxy (PAT authentication meets security requirements with zero third-party backend dependencies).
- Real-time automatic background polling / push webhooks (explicit pull-to-refresh and reactive optimistic updates are used).
- Full git commit revision history browsing (viewing current commit / files is supported).

---

## 2. Architecture & Data Flow

```mermaid
flowchart TD
    subgraph UI [Feature: Gist]
        GLS[GistListScreen / GistListUi]
        GDS[GistDetailScreen / GistDetailUi]
        GES[GistEditorScreen / GistEditorUi]
        GAS[GitHubAuthScreen / GitHubAuthUi]
    end

    subgraph Presenters [Circuit Presenters]
        GLP[GistListPresenter]
        GDP[GistDetailPresenter]
        GEP[GistEditorPresenter]
        GAP[GitHubAuthPresenter]
    end

    subgraph CoreData [Core: Data & Repository]
        GR[GistRepositoryImpl]
        SR[SnippetRepositoryImpl]
    end

    subgraph CoreStorage [Core: Database & DataStore]
        GD[GistDao]
        RDB[(Room Database)]
        GDS_Store[GitHubAuthDataStore]
    end

    subgraph CoreNetwork [Core: Network]
        API[GitHubGistApi - Retrofit]
        Interceptor[GitHubAuthInterceptor]
        GH[(GitHub REST API)]
    end

    GLS --> GLP
    GDS --> GDP
    GES --> GEP
    GAS --> GAP

    GLP --> GR
    GDP --> GR
    GEP --> GR
    GAP --> GR

    GR --> GD
    GD --> RDB
    GR --> GDS_Store
    GR --> API
    API --> Interceptor
    Interceptor --> GH

    GDP -. "Import to Local" .-> SR
    SR -. "Export to Gist" .-> GR
```

---

## 3. Detailed Component Design

### 3.1 Network Layer (`:core:network`)

#### Retrofit Interface: `GitHubGistApi`
```kotlin
interface GitHubGistApi {
    @GET("user")
    suspend fun getUserProfile(): GitHubUserDto

    @GET("gists")
    suspend fun listGists(
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 100,
    ): List<GitHubGistDto>

    @GET("gists/{gist_id}")
    suspend fun getGist(
        @Path("gist_id") gistId: String,
    ): GitHubGistDto

    @POST("gists")
    suspend fun createGist(
        @Body request: CreateGistDto,
    ): GitHubGistDto

    @PATCH("gists/{gist_id}")
    suspend fun updateGist(
        @Path("gist_id") gistId: String,
        @Body request: UpdateGistDto,
    ): GitHubGistDto

    @DELETE("gists/{gist_id}")
    suspend fun deleteGist(
        @Path("gist_id") gistId: String,
    ): Response<Unit>
}
```

#### Auth Interceptor
Dynamically retrieves the saved token from `GitHubAuthDataStore` and attaches:
- `Authorization: Bearer <token>`
- `Accept: application/vnd.github+json`
- `X-GitHub-Api-Version: 2022-11-28`

### 3.2 Database Layer (`:core:database`)

#### Room Entities
```kotlin
@Entity(tableName = "gists")
data class GistEntity(
    @PrimaryKey val id: String,
    val description: String?,
    val isPublic: Boolean,
    val htmlUrl: String,
    val ownerLogin: String,
    val ownerAvatarUrl: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val filesCount: Int,
)

@Entity(
    tableName = "gist_files",
    primaryKeys = ["gistId", "filename"],
    foreignKeys = [
        ForeignKey(
            entity = GistEntity::class,
            parentColumns = ["id"],
            childColumns = ["gistId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index(value = ["gistId"])]
)
data class GistFileEntity(
    val gistId: String,
    val filename: String,
    val language: String?,
    val rawUrl: String?,
    val size: Long,
    val content: String,
)
```

### 3.3 UI / UX Design (`:feature:gist`)

1. **`GistListScreen` (Hub):**
   - **Top App Bar:** "GitHub Gists", Search icon, Profile avatar badge showing connected username (tappable to open `GitHubAuthScreen`).
   - **Filter Segment:** Chips for `All`, `Public`, `Secret`.
   - **Gist Cards:**
     - Title (first file name or description).
     - Badge for `Public` (globe) or `Secret` (lock).
     - File count chip (e.g. `3 files`).
     - Language indicator chip.
     - Relative timestamp (e.g. `Updated 2h ago`).
   - **Empty State:**
     - If not authenticated: Informative hero illustration with "Connect GitHub Account" button.
     - If authenticated: "No gists found" with "Create your first Gist" CTA.
   - **Floating Action Button:** "New Gist" (`+` icon).

2. **`GistDetailScreen`:**
   - **Top App Bar:** Navigation back, Gist visibility chip, external link to open on `github.com`, Overflow menu (Edit, Delete, Export/Share).
   - **Header Card:** Description, owner avatar and handle, creation/update dates.
   - **Multi-File Tab Switcher:**
     - Horizontal scrollable tab row displaying all file names with language icons.
     - File metadata row: File size, language badge, "Copy File" button.
   - **Syntax Highlighted Code Block:** Powered by `compose-highlight` with active theme from settings.
   - **Bottom Action Bar:**
     - "Import to Local Notebook" (with option to import active file or all files).
     - "Edit Gist".

3. **`GistEditorScreen`:**
   - Mode: Create New or Edit Existing.
   - Fields: Gist Description (optional), Visibility Switch (Public vs Secret).
   - File Manager: List of files in the gist with "Add File" button.
   - Code Editor: Monospace editor with syntax detection and live line numbers.

4. **`GitHubAuthScreen`:**
   - Visual step-by-step instructions on generating a Personal Access Token on GitHub with `gist` scope.
   - Direct external link to `https://github.com/settings/tokens/new?scopes=gist&description=HiLight%20Code%20Journal`.
   - Token input field with password masking toggle.
   - "Connect & Validate" button with loading indicator.
   - Success state: Display connected profile (avatar, display name, handle, public and private gist counts) with "Disconnect" button.

---

## 4. Phased Implementation Plan

### Phase 1: Foundation (`:core:model`, `:core:network`, `:core:datastore`, `:core:database`)
- [x] Add `Gist`, `GistFile`, `GitHubUser`, and `GitHubAuthState` domain models to `:core:model`.
- [x] Define `GitHubGistApi` Retrofit interface and DTOs in `:core:network`.
- [x] Implement `GitHubAuthInterceptor` and Metro network bindings.
- [x] Add `GitHubAuthDataStore` in `:core:datastore` for token and profile storage.
- [x] Create `GistEntity`, `GistFileEntity`, and `GistDao` in `:core:database` (increment DB version with migration).
- [x] Implement `GistRepository` and `GistRepositoryImpl` in `:core:data`.
- [x] Write comprehensive unit tests for network API, DAO, and repository.

### Phase 2: Navigation & Feature Module Setup (`:core:screens`, `:feature:gist`, `:app`)
- [x] Register `GistListScreen`, `GistDetailScreen`, `GistEditorScreen`, and `GitHubAuthScreen` in `:core:screens`.
- [x] Create new module `:feature:gist` using `hilight.android.feature` convention plugin.
- [x] Add `:feature:gist` to `settings.gradle.kts` and `:app/build.gradle.kts`.
- [x] Add top app bar icon to `SnippetListScreen` and settings tile in `SettingsScreen`.

### Phase 3: Auth & Account Setup (`:feature:gist`)
- [x] Implement `GitHubAuthPresenter` and `GitHubAuthUi`.
- [x] Add validation feedback (token format check, invalid token error banner, network error handling).
- [x] Add Roborazzi screenshot tests for Auth screen states (empty, validating, connected, error).

### Phase 4: Gist Hub & Detail View (`:feature:gist`)
- [x] Implement `GistListPresenter` and `GistListUi` with pull-to-refresh, filters, and offline Room display.
- [x] Implement `GistDetailPresenter` and `GistDetailUi` with tabbed multi-file switcher and `compose-highlight`.
- [x] Add "Import to Local Notebook" action wiring with `SnippetRepository`.
- [x] Add Roborazzi screenshot tests for Gist list and detail views.

### Phase 5: Gist CRUD & Export Integration (`:feature:gist`, `:feature:snippet-detail`)
- [x] Implement `GistEditorPresenter` and `GistEditorUi` for creating and editing gists.
- [x] Implement delete confirmation dialog and cascade deletion.
- [x] Add "Export to GitHub Gist" action in `SnippetDetailScreen` and `SnippetExportBottomSheet`.
- [x] Add unit tests and Roborazzi golden tests for the editor and export flows.

### Phase 6: Verification & Polish
- [x] Run full test suite: `./gradlew testDebugUnitTest`.
- [x] Run Roborazzi record/verify tests: `./gradlew verifyRoborazziDebug`.
- [x] Run architecture linting: `./gradlew checkModuleBoundaries`, `./gradlew lintKotlin`, `./gradlew formatKotlin`.
- [x] Update `CHANGELOG.md` under `[Unreleased]`.
- [x] Verify build: `./gradlew assembleDebug`.
