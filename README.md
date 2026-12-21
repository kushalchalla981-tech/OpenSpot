<div align="center">

<img src="docs/readme/openspot.svg" width="100%" alt="OpenSpot for Windows and Android. Your music. Your library. Your space.">

**Stream YouTube Music without ads. Keep your library on your device. No account required.**

<a href="https://github.com/kushalchalla981-tech/OpenSpot/releases/download/v1.0.0/OpenSpot_1.0.0_x64-setup.exe"><img alt="Download OpenSpot for Windows x64" src="https://img.shields.io/badge/Windows_x64-Download_EXE-C1FA52?style=for-the-badge&amp;labelColor=19182E"></a>
<a href="https://github.com/kushalchalla981-tech/OpenSpot/releases/download/v1.0.0/OpenSpot-1.0.0-android-arm64.apk"><img alt="Download OpenSpot for Android ARM64" src="https://img.shields.io/badge/Android_ARM64-Download_APK-FF6395?style=for-the-badge&amp;labelColor=19182E"></a>

[All releases](https://github.com/kushalchalla981-tech/OpenSpot/releases/latest) &nbsp; / &nbsp; [Features](#made-for-listening) &nbsp; / &nbsp; [Install](#get-started) &nbsp; / &nbsp; [Build from source](#build-from-source)

</div>

<p align="center">
  <img src="docs/readme/mac-home.png" alt="OpenSpot desktop player showing the music library, playlists and lyrics" width="100%">
</p>

<p align="center"><sub>Your library, queue and now-playing details together in one calm workspace.</sub></p>

## Made for listening

- **A clear, personal library** — playlists, folders, liked songs, pins and history.
- **Controls that stay close** — queue, radio, crossfade, playback speed, pitch and equalizer.
- **More than tracks** — browse podcasts and audiobooks, and follow lyrics when available.
- **Made for your devices** — a desktop player for Windows and a native Android app.
- **Private by default** — no account required. Your library and settings stay local.

## Get started

**[Open the latest release](https://github.com/kushalchalla981-tech/OpenSpot/releases/latest)** for downloads and release notes.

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

OpenSpot is free software under the [GPL-3.0-or-later license](LICENSE). Browse the [source](https://github.com/kushalchalla981-tech/OpenSpot) or [report an issue](https://github.com/kushalchalla981-tech/OpenSpot/issues).

For bugs, include what you expected, what happened and how to reproduce it. See [contributing](CONTRIBUTING.md).

---

<p align="center"><sub>Built by Kushal Challa · <a href="mailto:kushalchalla981@gmail.com">Feedback and questions</a></sub></p>
