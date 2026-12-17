<div align="center">

# OpenSpot

**Free music, podcasts, and audiobooks. No ads. No account. No tracking.**

OpenSpot is an open-source player for Windows, macOS, Linux, iPhone, and Android.

<p>
  <a href="https://github.com/kushalchalla981-tech/OpenSpot/releases/latest">
    <img alt="Latest release" src="https://img.shields.io/github/v/release/kushalchalla981-tech/OpenSpot?style=flat-square&label=release&labelColor=1b1b20&color=FF2D7A">
  </a>
  <a href="LICENSE">
    <img alt="License" src="https://img.shields.io/badge/license-GPL--3.0-FF2D7A?style=flat-square&labelColor=1b1b20">
  </a>
  <img alt="Platforms" src="https://img.shields.io/badge/Windows%20%7C%20macOS%20%7C%20Linux%20%7C%20iOS%20%7C%20Android-FF2D7A?style=flat-square&labelColor=1b1b20&label=platforms">
</p>

<p>
  <a href="https://github.com/kushalchalla981-tech/OpenSpot/releases/latest/download/OpenSpot-1.0.0-windows-x64-setup.exe"><b>Download for Windows</b></a>
  ·
  <a href="https://github.com/kushalchalla981-tech/OpenSpot/releases/latest">All releases</a>
  ·
  <a href="https://github.com/kushalchalla981-tech/OpenSpot/issues">Report a bug</a>
</p>

</div>

<p align="center">
  <img src="docs/readme/mac-home.png" alt="OpenSpot desktop home screen" width="900">
</p>

<p align="center">
  <img src="docs/readme/iphone-row.png" alt="OpenSpot on mobile screens" width="880">
</p>

<details>
<summary><b>More screens</b></summary>
<br>
<p align="center">
  <img src="docs/readme/mac-album.png" alt="Album page on desktop" width="900">
</p>
<p align="center">
  <img src="docs/readme/iphone-more.png" alt="Lyrics, search, audiobooks and import on mobile" width="880">
</p>
</details>

---

## Why OpenSpot

OpenSpot is built to feel like a real music app — without ads, accounts, or tracking.

- **No account required** to use the app
- **No ads, no analytics, no telemetry**
- **Local-first** library, playlists, history, and downloads
- **Cross-platform** codebase with shared Rust core
- **Open source** (GPL-3.0-or-later)

## What it does

### Music
- Search and browse songs, albums, artists, playlists, charts, moods, and new releases
- Radio from any song and smart shuffle
- Queue management and smooth playback controls
- Six-band equalizer with presets, speed/pitch, reverb, crossfade, and sleep timer
- Downloads for offline listening

### Podcasts
- Search and follow podcasts
- New episode feed and episode pages
- Chapters, playback speed, and downloads
- OPML import/export
- Optional sponsor-segment skipping (SponsorBlock)

### Audiobooks
- Free public-domain audiobooks from LibriVox and the Internet Archive
- Chapters and resume support

### Lyrics
- Synced lyrics when available
- Credits and artist info next to the player

### Your library
- Playlists, folders, pins, liked songs, followed artists/shows
- Import playlists from links or supported data exports
- Listening stats kept on your device

### Desktop & mobile extras
- **Windows/macOS/Linux:** native desktop app (Tauri + Svelte + Rust)
- **iPhone/Android:** mobile apps with platform playback integration
- **Media controls:** system media integration where supported

## Install

### Windows

**Recommended (installer):**
1. Download [`OpenSpot-1.0.0-windows-x64-setup.exe`](https://github.com/kushalchalla981-tech/OpenSpot/releases/latest/download/OpenSpot-1.0.0-windows-x64-setup.exe)
2. Run the installer
3. If Windows SmartScreen appears (unsigned build), click **More info** → **Run anyway**

**Portable:**
- Download [`OpenSpot-1.0.0-windows-x64-portable.zip`](https://github.com/kushalchalla981-tech/OpenSpot/releases/latest/download/OpenSpot-1.0.0-windows-x64-portable.zip)
- Extract and run `OpenSpot.exe`

### macOS

Build from source (see below), or use the project release workflow/scripts in this repository.

### Linux

Linux builds can be produced from source using the Tauri/Linux setup in `docs/BUILD-PLATFORMS.md`.

### iPhone

The iOS app source is in `ios/`. You can build with Xcode/XcodeGen and your own Apple developer/team settings.

### Android

The Android app source is in `android/`. Build with Android Studio/Gradle (and the Rust core build scripts).

## How it works

OpenSpot gets music/catalog data from public sources (primarily YouTube Music) and plays audio with **mpv/libmpv**. There is no embedded ad-driven web player.

Podcasts come from publisher RSS feeds. Audiobooks come from LibriVox/Internet Archive. Lyrics come from third-party lyrics providers.

There is no OpenSpot backend for your personal library. Your playlists, history, settings, and downloads are stored locally on your device.

## Privacy

- **No OpenSpot account**
- **No analytics, telemetry, or tracking**
- **No OpenSpot cloud for your library**
- Requests go directly to the services needed to fetch content/metadata (music, podcasts, lyrics, audiobooks, artwork, etc.)
- If you choose to sign in to YouTube (optional), that sign-in is used only for YouTube features

## Build from source

### Windows (quick start)

Prereqs:
- Rust (stable, MSVC toolchain)
- Node.js 20+ and pnpm
- Visual Studio Build Tools (C++)
- 7-Zip
- WebView2 (usually already installed on Windows 10/11)

```powershell
# from the project root
powershell -ExecutionPolicy Bypass -File scripts/build-windows.ps1 -PrepareOnly
powershell -ExecutionPolicy Bypass -File scripts/dev-windows.ps1
```

Build an installer:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/build-windows.ps1 -Release
```

The Windows script downloads the pinned libmpv build, generates the MSVC import library, and copies `libmpv-2.dll` into place automatically.

### macOS

```bash
brew install mpv
cd ui && pnpm install && pnpm build && cd ..
export LIBRARY_PATH="$(brew --prefix)/lib:$LIBRARY_PATH"
cargo tauri dev
```

### Linux

Install Linux/Tauri dependencies (including WebKitGTK and libmpv), then:

```bash
cd ui && pnpm install && pnpm build && cd ..
cargo tauri dev
```

For detailed platform notes, see [`docs/BUILD-PLATFORMS.md`](docs/BUILD-PLATFORMS.md).

## Project structure

```text
src-tauri/   Desktop app (Tauri + Rust)
ui/          Svelte frontend
crates/      Shared Rust core (player, innertube, ffi, etc.)
ios/         iOS app
android/     Android app
scripts/     Build and release scripts
docs/        Build/platform docs
```

## Contributing

Contributions are welcome.

- Read [`CONTRIBUTING.md`](CONTRIBUTING.md)
- Open issues for bugs/features
- For Windows build issues, include logs and your toolchain versions

## FAQ

<details>
<summary><b>Is OpenSpot free?</b></summary>
<br>
Yes. OpenSpot is free and open-source under GPL-3.0-or-later.
</details>

<details>
<summary><b>Do I need an account?</b></summary>
<br>
No OpenSpot account is required. Some optional integrations (like YouTube sign-in) are only used if you choose to enable them.
</details>

<details>
<summary><b>Does it support Windows?</b></summary>
<br>
Yes. Windows builds are supported, including local source builds and packaged releases.
</details>

<details>
<summary><b>Is there tracking?</b></summary>
<br>
No analytics, no telemetry, and no tracking by OpenSpot.
</details>

## Credits

OpenSpot is built on the work of open-source projects and contributors, including:

- [Limusic](https://github.com/SimoHypers/limusic) and its contributors
- [Tauri](https://tauri.app), [Svelte](https://svelte.dev), [Rust](https://www.rust-lang.org/)
- [mpv](https://mpv.io) / libmpv and FFmpeg ecosystem projects
- [LRCLIB](https://lrclib.net), [SponsorBlock](https://sponsor.ajay.app), [LibriVox](https://librivox.org), Internet Archive

See [`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md) for third-party licenses/notices.

## License

[GPL-3.0-or-later](LICENSE)
