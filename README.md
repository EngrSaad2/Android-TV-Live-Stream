# Noor TV Live (Android TV)

Modern **Android TV live streaming app** for Islamic content built with **Kotlin + MVVM + Leanback**.

## Features
- TV-first Netflix-style home with horizontal rows:
  - Islamic Movies
  - Nasheed
  - Live Islamic Channels
  - Trending
  - Recently Added
- D-pad friendly cards with focus scale + gold glow animation.
- Dynamic content sources:
  - Public JSON feed (GitHub raw URL)
  - YouTube Data API v3 (free quota)
- Playback:
  - ExoPlayer for direct stream URLs (`m3u8`, `mp4`)
  - YouTube links open in YouTube app/browser (public videos only)
- Voice search trigger (TV microphone speech intent).
- Favorites storage using Room (offline metadata caching).
- Dark theme with black + gold accent designed for TV distance readability.

## Architecture
- `ui/` – Leanback activity, browse fragment, presenters, playback activity
- `viewmodel/` – `HomeViewModel`
- `data/` – Repository + API + Room database

MVVM flow:
`MainBrowseFragment -> HomeViewModel -> ContentRepository -> (Retrofit + Room)`

## Free API Setup

### 1) YouTube Data API v3 key
1. Go to Google Cloud Console.
2. Create a project and enable **YouTube Data API v3**.
3. Create API key (restrict by package/SHA when production ready).
4. Put it in `MainBrowseFragment.kt` as `youtubeKey` or move to `BuildConfig`.

### 2) JSON feed update
App expects array of items:

```json
[
  {
    "id": "movie_100",
    "title": "The Message",
    "type": "movie",
    "category": "Islamic Movies",
    "thumbnail": "https://example.com/image.jpg",
    "videoUrl": "https://www.youtube.com/watch?v=xxxx",
    "description": "Historical Islamic movie",
    "duration": "2h 57m",
    "isLive": false,
    "programTitle": ""
  }
]
```

Host it in any public source (GitHub raw/Firebase hosting) and change `githubFeedUrl` in `MainBrowseFragment.kt`.

## Build & Deploy on Android TV
1. Open project in Android Studio (JDK 17 recommended).
2. Sync Gradle.
3. Connect Android TV / emulator.
4. Run:
   ```bash
   ./gradlew assembleDebug
   ```
5. Install APK:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

## Security & Policy
- Uses free/public APIs and public video links only.
- No copyrighted hosting or piracy workflows included.
- YouTube videos are opened via official URL intents to stay compliant with platform policies.

## Optional Extensions
- Continue Watching (Room table with lastPosition)
- EN/BN multilingual resources (`values-bn/strings.xml`)
- Firebase Realtime DB for admin updates
- Connectivity monitor + auto reconnect strategy for live streams
- Parental lock PIN screen
