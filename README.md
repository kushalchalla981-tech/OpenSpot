<div align="center">

# OpenSpot

**Music, podcasts, and audiobooks. Free, local-first, and yours.**

Open-source player for Windows, macOS, Linux, iPhone, and Android.

<p>
  <a href="https://github.com/kushalchalla981-tech/OpenSpot/releases/latest">
    <img alt="Latest release" src="https://img.shields.io/github/v/release/kushalchalla981-tech/OpenSpot?style=for-the-badge&label=Release&labelColor=14181d&color=b8f04a">
  </a>
  <a href="LICENSE">
    <img alt="License" src="https://img.shields.io/badge/License-GPL--3.0-b8f04a?style=for-the-badge&labelColor=14181d">
  </a>
  <img alt="Platforms" src="https://img.shields.io/badge/Platforms-Windows%20%7C%20macOS%20%7C%20Linux%20%7C%20iOS%20%7C%20Android-b8f04a?style=for-the-badge&labelColor=14181d">
</p>

<p>
  <a href="https://github.com/kushalchalla981-tech/OpenSpot/releases/latest"><b>Download</b></a>
  &nbsp;·&nbsp;
  <a href="#build-from-source"><b>Build from source</b></a>
  &nbsp;·&nbsp;
  <a href="https://github.com/kushalchalla981-tech/OpenSpot/issues"><b>Issues</b></a>
</p>

</div>

<p align="center">
  <img src="docs/readme/mac-home.png" alt="OpenSpot home screen on desktop" width="920">
</p>

<p align="center">
  <img src="docs/readme/iphone-row.png" alt="OpenSpot on mobile" width="900">
</p>

<details>
<summary><b>More screens</b></summary>
<br>
<p align="center">
  <img src="docs/readme/mac-album.png" alt="Album view on desktop" width="920">
</p>
<p align="center">
  <img src="docs/readme/iphone-more.png" alt="Lyrics, search, audiobooks, and import on mobile" width="900">
</p>
</details>

---

## What makes it different

- **No account needed** — open it and play.
- **No ads. No analytics. No tracking.**
- **Local-first** — playlists, history, settings, and downloads stay on your device.
- **One project, every platform** — shared Rust core with native desktop/mobile apps.
- **Open source** — GPL-3.0-or-later.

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
Grab the latest installer/portable build from **[Releases](https://github.com/kushalchalla981-tech/OpenSpot/releases/latest)**.

> Unsigned build: if Windows SmartScreen appears, choose **More info → Run anyway**.

### Android
Download the latest APK from **[Releases](https://github.com/kushalchalla981-tech/OpenSpot/releases/latest)**.

### macOS / Linux / iOS
Build from source (instructions below). Platform notes: [`docs/BUILD-PLATFORMS.md`](docs/BUILD-PLATFORMS.md).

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

### macOS

```bash
brew install mpv
cd ui && pnpm install && pnpm build && cd ..
export LIBRARY_PATH="$(brew --prefix)/lib:$LIBRARY_PATH"
cargo tauri dev
```

### Linux

Install Tauri/Linux dependencies (including WebKitGTK and libmpv), then:

```bash
cd ui && pnpm install && pnpm build && cd ..
cargo tauri dev
```

## How it works

OpenSpot fetches catalog/metadata from public sources (primarily YouTube Music) and plays audio with **mpv/libmpv**. Podcasts come from RSS feeds. Audiobooks come from LibriVox/Internet Archive. Lyrics come from third-party providers.

There is no OpenSpot backend for your personal library. Your data stays on your device.

## Privacy

- No OpenSpot account
- No analytics, telemetry, or tracking
- No OpenSpot cloud for your library
- Requests go only to services needed for content/metadata
- Optional YouTube sign-in is used only if you enable it

## Project layout

```text
src-tauri/   Desktop app (Tauri + Rust)
ui/          Svelte frontend
crates/      Shared Rust core
ios/         iOS app
android/     Android app
scripts/     Build/release scripts
docs/        Platform/build docs
```

## Contributing

Read [`CONTRIBUTING.md`](CONTRIBUTING.md), open an issue, or send a PR.
For Windows build issues, include logs and toolchain versions.

## Credits

Built with [Tauri](https://tauri.app), [Svelte](https://svelte.dev), [Rust](https://www.rust-lang.org/), and [mpv](https://mpv.io).
Lyrics/podcast/audiobook providers include [LRCLIB](https://lrclib.net), [SponsorBlock](https://sponsor.ajay.app), [LibriVox](https://librivox.org), and Internet Archive.

Third-party notices: [`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md)

## License

[GPL-3.0-or-later](LICENSE)
