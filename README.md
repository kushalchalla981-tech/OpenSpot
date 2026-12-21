<div align="center">

<br>

# OpenSpot

### Your music. Your library. Your space.

An independent music player for Windows and Android, built for everyday listening.

<br>

[**Get OpenSpot**](https://github.com/kushalchalla981-tech/OpenSpot/releases/latest) &nbsp; · &nbsp; [Features](#made-for-listening) &nbsp; · &nbsp; [Install](#get-started) &nbsp; · &nbsp; [Source](#build-from-source)

<br>

[![Latest release](https://img.shields.io/github/v/release/kushalchalla981-tech/OpenSpot?display_name=tag&style=for-the-badge&color=B8F04A&label=LATEST&labelColor=14181d)](https://github.com/kushalchalla981-tech/OpenSpot/releases/latest)
[![Platforms](https://img.shields.io/badge/WINDOWS-ANDROID-14181d?style=for-the-badge&labelColor=7CC7FF&color=B8F04A)](https://github.com/kushalchalla981-tech/OpenSpot/releases/latest)
[![License](https://img.shields.io/github/license/kushalchalla981-tech/OpenSpot?style=for-the-badge&color=FFB86B&labelColor=14181d)](LICENSE)

</div>

<br>

<p align="center">
  <img src="docs/readme/mac-home.png" alt="OpenSpot desktop player showing the music library, playlists and lyrics" width="100%">
</p>

<p align="center"><sub>Your library, queue and now-playing details together in one calm workspace.</sub></p>

## Music without the clutter

OpenSpot brings your music, playlists and playback controls into one focused player. Browse, listen, make mixes and keep a library that stays on your device.

| Listen | Make it yours | Keep your place |
|:--|:--|:--|
| Songs, albums, artists, charts, moods and radio | Playlists, folders, pins and liked songs | Queue, history, downloads and library export |
| Podcasts and audiobooks | Synced lyrics and track credits | Playback speed, pitch, EQ and sleep timer |

### Made for listening

- **A clear, personal library** — playlists, folders, liked songs, pins and history.
- **Controls that stay close** — queue, radio, crossfade, playback speed, pitch and equalizer.
- **More than tracks** — browse podcasts and audiobooks, and follow lyrics when available.
- **Made for your devices** — a desktop player for Windows and a native Android app.
- **Private by default** — no account required. Your library and settings stay local.

## Get started

**[Open the latest release](https://github.com/kushalchalla981-tech/OpenSpot/releases/latest)** for downloads, checksums and release notes.

### Windows

1. Download the **x64 setup** from the latest release.
2. Open the installer and follow the prompts.
3. Launch OpenSpot from the Start menu.

### Android

1. Download the **arm64 APK** from the latest release. It fits most current Android phones.
2. Open the downloaded APK and allow installation when Android asks.
3. Launch OpenSpot and start building your library.

The release also includes ARMv7, x86_64 and universal APKs for other devices.

## Build from source

<details>
<summary><b>Windows desktop</b></summary>

Install Rust with MSVC, Node.js 20 or later, pnpm, Visual Studio C++ Build Tools, 7-Zip and WebView2.

```powershell
powershell -ExecutionPolicy Bypass -File scripts/build-windows.ps1 -PrepareOnly
powershell -ExecutionPolicy Bypass -File scripts/dev-windows.ps1
```

</details>

<details>
<summary><b>Android</b></summary>

Open `android/` in Android Studio, or build with Gradle. The Android release workflow builds APKs for supported device architectures.

</details>

## Built in the open

OpenSpot is free software under the [GPL-3.0-or-later license](LICENSE). Browse the [source](https://github.com/kushalchalla981-tech/OpenSpot), [report an issue](https://github.com/kushalchalla981-tech/OpenSpot/issues), or read the [privacy policy](PRIVACY.md).

For bugs, include what you expected, what happened and how to reproduce it. See [contributing](CONTRIBUTING.md), the [code of conduct](CODE_OF_CONDUCT.md) and [security guidance](SECURITY.md).

---

<p align="center"><sub>Built by Kushal Challa · <a href="mailto:kushalchalla981@gmail.com">Feedback and questions</a></sub></p>
