# Garden LiveTV (Android TV, Jetpack Compose)

A modern, remote-friendly Android TV application to stream live TV channels from the open TVGarden channel list. Supports HLS (`.m3u8`) via Media3 ExoPlayer and YouTube Live via an embedded YouTube player with a clean TV UI.

## Features

- Country preference: auto-filters channel list on startup.
- Favorites: mark/unmark channels; persists locally via DataStore.
- Modern TV UI: focusable cards, clean grid, large artwork.
- HLS player: ExoPlayer (Media3) with standard controls.
- YouTube player: IFrame-based player with fallback to HLS when available.
- Update check on startup: downloads latest APK from GitHub Releases and installs.
- Basic logo resolver: tries iptv-org logo CDN, Clearbit domain logo, else letter-tile fallback.
- Version and author display: Dinitha Fernando (www.dinitha.me).

## Project Setup

1. Open the project in Android Studio (Electric Eel or newer).
2. Ensure JDK 17 and Android Gradle Plugin >= 8.5 are installed.
3. Sync Gradle.

## Configure Update Hosting (GitHub Releases)

1. Create a new public repo on GitHub (e.g., `dinitha/gardenlivetv`).
2. Build a signed release APK (Android Studio: Build > Generate Signed APK).
3. Create a new Release and upload the APK (e.g., `app-release.apk`).
4. In `app/build.gradle.kts`, set:
   - `buildConfigField("String", "GITHUB_OWNER", "\"dinitha\"")`
   - `buildConfigField("String", "GITHUB_REPO", "\"gardenlivetv\"")`
5. The app checks `https://api.github.com/repos/<owner>/<repo>/releases/latest` on startup. If `tag_name` differs from `versionName`, a prompt appears to download & install.

Note: To install from app, TV must allow installing unknown apps. The app uses `FileProvider` and `REQUEST_INSTALL_PACKAGES` permission to hand off the APK to the system installer.

## Channel Data Source

The app fetches channel JSON from TVGarden GitHub raw URLs:

- `channels/raw/countries/<code>.json` (e.g., `lk.json`) for per-country lists
- Cached locally under `files/channels_cache/` for offline use.

You may pre-bundle assets if you prefer offline-first: copy JSON files into `app/src/main/assets` and wire the repository to load them before remote.

## Logos

Because TVGarden JSON does not include logos, the app attempts:

1. iptv-org logo CDN using a slug from the channel name.
2. Clearbit domain logo based on IPTV URL host.
3. Fallback: letter-tile artwork with channel name.

To guarantee logos, place PNG files under a CDN and update `LogoResolver.candidates()` to return that URL pattern.

## Build & Run

```
./gradlew :app:assembleDebug
```

Install on an Android TV device:

```
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Notes on YouTube Live

- The app uses the IFrame-based `android-youtube-player` which is the most reliable long-term approach within YouTube terms of service.
- Quality selection is automatically managed by YouTube; HLS playback has manual track selection if implemented later via Media3 track APIs.
- If a YouTube link fails to initialize, toggle to HLS when available.

## Next Improvements

- Track selection UI for HLS quality.
- Search and category grids.
- Better logos via curated mapping.
- Background update worker and release notes screen.

---

Author: Dinitha Fernando (www.dinitha.me)
