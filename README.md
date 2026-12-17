<div align="center">

# OpenSpot

**Free, open-source music player for Windows, macOS, Linux, iPhone, and Android.**  
No ads. No account. No tracking.

[Windows](#windows) · [macOS](#macos) · [Linux](#linux) · [iPhone](#iphone) · [Android](#android) · [Build from source](#build-from-source)

</div>

---

## What is OpenSpot?

OpenSpot is a desktop/mobile music app for listening to music, podcasts, and audiobooks with a clean native-feeling experience.

- **Music:** search/browse songs, albums, artists, playlists, charts, moods, and new releases
- **Playback:** queue/radio, smart shuffle, downloads/offline mode, equalizer, speed/pitch, sleep timer
- **Podcasts:** search/follow shows, episode feed, chapters, playback speed, OPML import/export
- **Audiobooks:** free public-domain audiobooks (LibriVox / Internet Archive) with chapters and resume
- **Lyrics:** synced lyrics when available, plus credits/artist info
- **Library:** playlists, folders, pins, liked songs, local library/import tools
- **Privacy-first:** no OpenSpot account, no analytics, no telemetry, no tracking

> OpenSpot connects directly to third-party services needed for content/metadata (e.g. YouTube/YouTube Music, podcast feeds, lyrics/audiobook providers). Your library and playback data stay on your device.

## Windows

### Download / Install
- Download the latest Windows installer (`.exe`, NSIS) from Releases.
- If SmartScreen appears (unsigned build), choose **More info** → **Run anyway**.

### Build locally on Windows (recommended for contributors)
Prereqs: **Rust (MSVC)**, **Node.js + pnpm**, **Visual Studio Build Tools (C++)**, **7-Zip**, and WebView2 (normally present on Windows 10/11).

```powershell
# from the project root
powershell -ExecutionPolicy Bypass -File scripts/build-windows.ps1 -PrepareOnly
powershell -ExecutionPolicy Bypass -File scripts/dev-windows.ps1
```

Release installer build:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/build-windows.ps1 -Release
```

The Windows build script automatically downloads the pinned libmpv dependency, generates the MSVC import library, and places `libmpv-2.dll` where the app needs it.

## macOS

```bash
brew install mpv
cd ui && pnpm install && pnpm build && cd ..
export LIBRARY_PATH="$(brew --prefix)/lib:$LIBRARY_PATH"
cargo tauri dev
```

See `docs/BUILD-PLATFORMS.md` for release packaging and signing notes.

## Linux

Install system dependencies (WebKitGTK, libmpv, OpenSSL, etc.), then:

```bash
cd ui && pnpm install && pnpm build && cd ..
cargo tauri build
```

See `docs/BUILD-PLATFORMS.md` for distro-specific packages.

## iPhone

iOS source is in `ios/`. You’ll need Xcode, XcodeGen, and Rust iOS targets. See `docs/BUILD-PLATFORMS.md` and project scripts for the current iOS build flow.

## Android

Android source is in `android/`. Build using Android Studio / Gradle after preparing the Rust core (`scripts/build-android-core.sh`).

## Build from source

### Common prerequisites
- Rust (stable)
- Node.js 20+ and pnpm
- Platform-specific Tauri dependencies

### Quick dev (desktop)
```bash
cd ui
pnpm install
pnpm build
cd ..
cargo tauri dev
```

For platform details and packaging, see:
- `docs/BUILD-PLATFORMS.md`
- `CONTRIBUTING.md`

## Project structure

- `src-tauri/` — Tauri desktop app (Rust)
- `ui/` — Svelte frontend
- `crates/` — shared Rust core/player/ffi/innertube
- `ios/` — iOS app
- `android/` — Android app
- `scripts/` — build/release helpers

## Privacy

- No OpenSpot servers for your library
- No analytics/telemetry/tracking
- Local-first library/settings/downloads
- Third-party requests go directly to the services you use/play from

## Credits & License

OpenSpot is open-source software licensed under **GPL-3.0-or-later** (see `LICENSE`).

Built with Rust, Tauri, Svelte, mpv/libmpv, and other open-source projects.  
Upstream project credits and third-party notices are listed in `THIRD-PARTY-NOTICES.md`.
