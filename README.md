<div align="center">

<img src="docs/readme/hero-v1.0.6-3d.svg" alt="OpenSpot 3D hero" width="980">

# OpenSpot

**A no-nonsense music player for Windows and Android.**  
Play from YouTube Music without ads, accounts, or tracking.

<p>
  <a href="https://github.com/kushalchalla981-tech/OpenSpot/releases/latest">
    <img alt="Download latest release" src="https://img.shields.io/badge/Download-v1.0.0-B8F04A?style=for-the-badge&labelColor=14181d&logo=github&logoColor=white">
  </a>
  <a href="LICENSE">
    <img alt="License GPL-3.0" src="https://img.shields.io/badge/License-GPL--3.0-7CC7FF?style=for-the-badge&labelColor=14181d">
  </a>
  <img alt="Platforms" src="https://img.shields.io/badge/Platforms-Windows%20%7C%20Android-FFB86B?style=for-the-badge&labelColor=14181d">
  <img alt="No ads" src="https://img.shields.io/badge/Ads-None-1f2937?style=for-the-badge&labelColor=14181d">
</p>

<p>
  <a href="https://github.com/kushalchalla981-tech/OpenSpot/releases/latest"><b>Download</b></a>
  ·
  <a href="#features"><b>Features</b></a>
  ·
  <a href="#install"><b>Install</b></a>
  ·
  <a href="#build"><b>Build</b></a>
  ·
  <a href="https://github.com/kushalchalla981-tech/OpenSpot/issues"><b>Issues</b></a>
</p>

</div>

<p align="center">
  <img src="docs/readme/mac-home.png" alt="OpenSpot desktop UI" width="920">
</p>

---

## Why OpenSpot

OpenSpot is a lightweight desktop/mobile client for listening without the usual baggage. It keeps your library local, starts fast, and stays out of the way.

- **No account required** — open it and play.
- **No ads / no tracking** — no analytics, no telemetry.
- **Local-first** — playlists, history, and settings stay on your device.
- **Built for daily use** — queue, downloads, lyrics, imports, and playback controls that actually matter.

## Features

| Area | What it includes |
|---|---|
| **Playback** | Queue, radio/mix, crossfade, speed/pitch, equalizer, reverb, sleep timer |
| **Library** | Playlists, folders, pins, liked songs, stats, local backup/import |
| **Content** | Songs, albums, artists, playlists, charts, moods, podcasts, audiobooks |
| **Lyrics** | Synced lyrics (when available) and track credits |
| **Platforms** | Windows (Tauri) and Android |

## Install

### Windows
1. Download `OpenSpot_1.0.0_x64-setup.exe` from [Releases](https://github.com/kushalchalla981-tech/OpenSpot/releases/latest).
2. Run the installer.
3. If Windows SmartScreen appears: **More info → Run anyway**.

### Android
1. Download an APK from [Releases](https://github.com/kushalchalla981-tech/OpenSpot/releases/latest).
2. Pick **`arm64-v8a`** for most phones (or the matching ABI).
3. Install the APK.

## Build

<details>
<summary><b>Windows (from source)</b></summary>

Prereqs: Rust (MSVC), Node.js 20+ + pnpm, Visual Studio C++ Build Tools, 7-Zip, WebView2.

```powershell
powershell -ExecutionPolicy Bypass -File scripts/build-windows.ps1 -PrepareOnly
powershell -ExecutionPolicy Bypass -File scripts/dev-windows.ps1
```

</details>

<details>
<summary><b>Android</b></summary>

Use Android Studio / Gradle in `android/`. CI workflow builds release APKs.

</details>

## Privacy

- No account
- No ads
- No analytics/tracking
- Local-first data

See [PRIVACY.md](PRIVACY.md).

## Contributing

Issues and PRs are welcome. Keep changes focused and include repro steps for bugs.

- [CONTRIBUTING.md](CONTRIBUTING.md)
- [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md)
- [SECURITY.md](SECURITY.md)

## Contact

Built by **Kushal Challa** from scratch.  
Feedback / reviews: [kushalchalla981@gmail.com](mailto:kushalchalla981@gmail.com)

## License

[GPL-3.0-or-later](LICENSE)
