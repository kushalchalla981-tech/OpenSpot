<div align="center">

# OpenSpot

**Music, podcasts, and audiobooks. Free, local-first, and yours.**

Open-source player for Windows and Android.

<p>
  <a href="https://github.com/kushalchalla981-tech/OpenSpot/releases/latest">
    <img alt="Latest release" src="https://img.shields.io/github/v/release/kushalchalla981-tech/OpenSpot?style=for-the-badge&label=Release&labelColor=14181d&color=b8f04a">
  </a>
  <a href="LICENSE">
    <img alt="License" src="https://img.shields.io/badge/License-GPL--3.0-b8f04a?style=for-the-badge&labelColor=14181d">
  </a>
  <img alt="Platforms" src="https://img.shields.io/badge/Platforms-Windows%20%7C%20Android-b8f04a?style=for-the-badge&labelColor=14181d">
</p>

<p>
  <a href="https://github.com/kushalchalla981-tech/OpenSpot/releases/latest"><b>Download v1.0.6</b></a>
  &nbsp;�&nbsp;
  <a href="#build-from-source"><b>Build from source</b></a>
  &nbsp;�&nbsp;
  <a href="https://github.com/kushalchalla981-tech/OpenSpot/issues"><b>Issues</b></a>
</p>

</div>

<p align="center">
  <img src="docs/readme/hero-v1.0.2.svg" alt="OpenSpot v1.0.5" width="1000">
</p>

<p align="center">
  <img src="docs/readme/mac-home.png" alt="OpenSpot on Windows" width="920">
</p>

---

## What's New

### v1.0.6 (current)
- **Windows + Android:** Latest glass/UI polish, scrolling fixes, and release/update reliability updates.

### v1.0.5

- Regular Glass updates menus and panels on Windows and Android. On Windows, playlist header colors blend into the glass across playlists.
- Windows hides scrollbars even on hover. In-page scrolling animates when motion is enabled. Returning to a page restores your position immediately.
- Android slides selected search filters into view and hides scrollbars during YouTube sign-in.

Use Settings > About > Check for updates from v1.0.4 revision 1. Earlier debug-signed Android builds cannot update in place. Verify your backup before uninstalling. Uninstalling deletes local data and offline downloads. Library exports cover liked songs and playlists only.

### v1.0.4

- Windows verifies installer signatures. Android uses a permanent signing key and checks package compatibility before installation.
- Windows menus and submenus now use LiquidGlass with a CSS fallback.
- Windows reduces memory use in inactive WebViews, trims cached pages when hidden and limits metadata retained during long listening sessions.
- Android 13 and newer use native glass refraction for menus, sheets and dialogs. Earlier versions retain the blur or solid backdrop.

### v1.0.3
- **Windows + Android:** Clear-glass menus/overlays (menus, search dropdown, modals/sheets).
- **Windows + Android:** Cumulative "What's New" notes kept in README for v1.0.0+.

### v1.0.2
- **Windows + Android:** Refreshed UI (Midnight Studio + Neo-Brutalist), no gradient colors.
- **Windows + Android:** Display scale setting in Settings (50%-200%) with persistent zoom.
- **Windows:** Zoom shortcuts fixed (Ctrl + + / - / 0, Ctrl + mouse wheel).
- **Android:** Hidden iPhone-link/device-sync option on Android (not applicable).
- **Android:** Fix for touch mis-tap / frozen-feeling playback controls caused by CSS zoom hit-testing.

### v1.0.1
- **Windows + Android:** Spotify profile import fixes (pagination / fetch all public playlists).
- **Android:** Android build/Gradle packaging fixes.

### v1.0.0
- Initial OpenSpot release (forked from Spotless) with Windows-ready build and full OpenSpot rename/rebrand.
- Local-first music, podcasts, audiobooks, lyrics, queue, downloads, EQ, and library features.

## What makes it different

- **No account needed** � open it and play.
- **No ads. No analytics. No tracking.**
- **Local-first** � playlists, history, settings, and downloads stay on your device.
- **One project, every platform** � shared Rust core with native desktop/mobile apps.
- **Open source** � GPL-3.0-or-later.

## Features

| Area | What you get |
|---|---|
| **Music** | Search, albums, artists, playlists, charts, moods, radio, queue, downloads |
| **Playback** | EQ presets, speed/pitch, reverb, crossfade, sleep timer, system media controls |
| **Podcasts** | Follow shows, new-episode feed, chapters, OPML import/export, SponsorBlock option |
| **Audiobooks** | LibriVox + Internet Archive, chapters, resume |
| **Lyrics** | Synced lyrics when available, credits and artist info |
| **Library** | Playlists, folders, pins, liked songs, stats, import from supported sources |

## Install

### Windows
Download the latest Windows installer (`.exe`) from **[Releases](https://github.com/kushalchalla981-tech/OpenSpot/releases/latest)**.

> Unsigned build: if Windows SmartScreen appears, choose **More info -> Run anyway**.

### Android
Download the latest APK from **[Releases](https://github.com/kushalchalla981-tech/OpenSpot/releases/latest)** (use the arm64 APK for most modern phones).

## Build from source

### Windows

Prereqs: Rust (MSVC), Node.js 20+ + pnpm, Visual Studio C++ Build Tools, 7-Zip, WebView2.

```powershell
powershell -ExecutionPolicy Bypass -File scripts/build-windows.ps1 -PrepareOnly
powershell -ExecutionPolicy Bypass -File scripts/dev-windows.ps1
```

Package a release build:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/build-windows.ps1 -Release
```

## How it works

OpenSpot fetches catalog/metadata from public sources (primarily YouTube Music) and plays audio with **mpv/libmpv**. Podcasts come from RSS feeds. Audiobooks come from LibriVox/Internet Archive. Lyrics come from third-party providers.

This project is an independent open-source codebase and release line maintained in this repository.

## License

GPL-3.0-or-later. See [`LICENSE`](LICENSE) and [`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md).
