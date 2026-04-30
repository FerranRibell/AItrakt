# AiTrakt

AiTrakt is a personalized media tracking application that leverages AI to provide insights and
recommendations based on your Trakt history and watchlist.

## Features

- **Trakt Sync**: Seamlessly synchronize your movie and TV show history and watchlist from Trakt.tv.
- **AI Assistant**: A built-in chat assistant powered by Gemini (Vertex AI) that provides
  personalized recommendations and answers questions based on your media data.
- **Media Information**: Detailed metadata for movies and shows powered by TMDB.
- **Offline Support**: Local database integration with Room to keep your data accessible even when
  offline.
- **Modern Design**: Built with Jetpack Compose and Material 3 Adaptive for a responsive and
  consistent user experience.

## Tech Stack

- **UI**: [Jetpack Compose](https://developer.android.com/jetpack/compose)
- **Architecture**: MVVM with Navigation 3 (Experimental)
- **Local Database**: [Room](https://developer.android.com/training/data-storage/room)
- **Networking
  **: [Retrofit](https://square.github.io/retrofit/) & [OkHttp](https://square.github.io/okhttp/)
- **AI**: [Google Vertex AI (Gemini)](https://firebase.google.com/docs/vertex-ai) via Firebase
- **Serialization
  **: [Kotlinx Serialization](https://kotlinlang.org/docs/serialization.html) & [Moshi](https://github.com/square/moshi)
- **Image Loading**: [Coil](https://coil-kt.github.io/coil/)

## Getting Started

### Prerequisites

- Android Studio Ladybug | 2024.2.1 or newer.
- A Trakt.tv API key.
- A TMDB API key.
- A Firebase project with Vertex AI enabled.

### Configuration

1. **API Keys**: Add your API keys to `local.properties` in the root directory:
   ```properties
   TRAKT_CLIENT_ID=YOUR_TRAKT_CLIENT_ID
   TRAKT_CLIENT_SECRET=YOUR_TRAKT_CLIENT_SECRET
   TMDB_API_KEY=YOUR_TMDB_API_KEY
   GOOGLE_WEB_CLIENT_ID=YOUR_GOOGLE_WEB_CLIENT_ID
   ```
2. **Firebase**: Add your `google-services.json` to the `app/` directory.

## License

This project is licensed under the MIT License.
