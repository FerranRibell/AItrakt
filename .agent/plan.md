# Project Plan

AiTrakt is an Android app that connects Trakt.tv media history with Gemini AI via Vertex AI for
Firebase. It features Google Sign-In, Trakt OAuth, a chat interface for media insights, and an
adaptive Material 3 dashboard.

## Project Brief

# Project Brief: AiTrakt (MVP)

AiTrakt is an intelligent companion for media enthusiasts. It seamlessly bridges your **Trakt.tv**
media history with the reasoning power of **Gemini AI** via **Vertex AI for Firebase**, allowing you
to chat with your library and gain deep insights into your viewing habits.

### Features

1. **Unified Authentication**: Securely sign in using the modern **Android Credential Manager** with
   **Google Sign-In** to link your identity.
2. **Trakt.tv Secure Sync**: Authenticate with Trakt.tv via OAuth to securely import and sync your
   movie/TV show history, watchlist, and personalized collections.
3. **AI-Powered Media Chat**: A chat interface powered by **Vertex AI for Firebase** (Gemini 1.5
   Flash). Ask complex questions like *"Which of my watchlisted movies is best for a rainy Friday
   night?"* or *"What was that show I watched last year about space travelers?"*
4. **Adaptive M3 Dashboard**: A responsive, Material 3 dashboard that adapts to any screen size (
   phone, foldable, or tablet). It displays your media tracking status alongside the intelligent
   chat interface.

### High-Level Technical Stack

* **Language**: Kotlin
* **UI Framework**: Jetpack Compose (Material 3)
* **Navigation**: **Jetpack Navigation 3** (State-driven approach for robust navigation management)
* **Adaptive Layouts**: **Compose Material Adaptive** library (utilizing `ListDetailPaneScaffold`
  and `NavigationSuiteScaffold`)
* **AI Engine**: **Vertex AI for Firebase** (Gemini 1.5 Flash for production-ready, secure AI logic)
* **Authentication**: **Google Sign-In** (via Android Credential Manager API)
* **Networking**: Retrofit & OkHttp (for Trakt.tv REST API communication)
* **Asynchrony**: Kotlin Coroutines & Flow
* **Image Loading**: Coil (for movie posters and backdrop processing)

## Implementation Steps

**Total Duration:** 16m 6s

### Task_1_Auth_Networking_Config: Setup project dependencies, implement authentication (Google Sign-In via Credential Manager, Trakt.tv OAuth), and initialize networking clients (Retrofit for Trakt, Vertex AI for Gemini).

- **Status:** COMPLETED
- **Updates:** Coder agent completed Task 1: Setup project dependencies, implemented Google Sign-In
  and Trakt.tv OAuth, and initialized networking clients (Retrofit and Vertex AI).
- **Acceptance Criteria:**
    - Missing Firebase and Vertex AI dependencies are added
    - Google Sign-In is functional
    - Trakt.tv OAuth retrieves access tokens
    - Retrofit and Vertex AI clients are correctly initialized with necessary API configurations
- **Duration:** 1m 44s

### Task_2_Data_AI_Logic: Implement the data layer (Room, DataStore) and repositories for syncing Trakt.tv media data and managing AI chat interactions.

- **Status:** COMPLETED
- **Updates:** Coder agent completed Task 2: Implemented Room database, DataStore for preferences,
  Trakt networking, and AI repository using Vertex AI for Firebase. Verified with a successful
  build.
- **Acceptance Criteria:**
    - Trakt media history and watchlist are successfully fetched and stored locally
    - AI repository correctly handles Gemini 1.5 Flash prompt/response cycles
    - Local storage manages user sessions and API tokens securely
- **Duration:** 7m 5s

### Task_3_Adaptive_UI_Navigation: Build the adaptive Material 3 dashboard and navigation system using Jetpack Navigation 3 and Compose Material Adaptive libraries.

- **Status:** COMPLETED
- **Updates:** Coder agent completed Task 3: Built adaptive M3 dashboard and navigation system using
  Jetpack Navigation 3 and Compose Material Adaptive. Implemented vibrant theme, Edge-to-Edge
  display, and functional Chat/Dashboard screens. Verified with a successful build.
- **Acceptance Criteria:**
    - Navigation 3 state-driven logic is implemented
    - App uses NavigationSuiteScaffold and ListDetailPaneScaffold for adaptive layouts
    - Vibrant Material 3 theme with Edge-to-Edge display is applied
    - Media dashboard and Chat interface are functional and responsive
- **Duration:** 7m 17s

### Task_4_Polish_Verification: Finalize app assets (adaptive icon) and perform comprehensive verification to ensure stability and requirements alignment.

- **Status:** IN_PROGRESS
- **Acceptance Criteria:**
    - Adaptive app icon matching the app's function is implemented
    - Project builds successfully without errors
    - All existing tests pass
    - App does not crash during usage
    - Stability and UI consistency verified by critic_agent
- **StartTime:** 2026-04-23 14:51:03 CEST

