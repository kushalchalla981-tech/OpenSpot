<div align="center">

<img src="docs/readme/free-music.png" width="100%" alt="OpenSpot. Free music. No monthly fee. Windows and Android.">

**Listen to YouTube Music without ads, a paid subscription, or an account.**

<a href="https://github.com/kushalchalla981-tech/OpenSpot/releases/download/v1.0.0/OpenSpot_1.0.0_x64-setup.exe"><img alt="Download OpenSpot for Windows x64" src="https://img.shields.io/badge/Windows_x64-Download_EXE-C1FA52?style=for-the-badge&amp;labelColor=19182E"></a>
<a href="https://github.com/kushalchalla981-tech/OpenSpot/releases/download/v1.0.0/OpenSpot-1.0.0-android-arm64.apk"><img alt="Download OpenSpot for Android ARM64" src="https://img.shields.io/badge/Android_ARM64-Download_APK-FF6395?style=for-the-badge&amp;labelColor=19182E"></a>

[Other downloads](https://github.com/kushalchalla981-tech/OpenSpot/releases/latest) &nbsp; / &nbsp; [Why OpenSpot?](#why-openspot) &nbsp; / &nbsp; [Install](#installation) &nbsp; / &nbsp; [Build from source](#build-from-source)

</div>

## Why OpenSpot?

I built OpenSpot for people who love music but would rather skip the monthly bill for Spotify Premium or YouTube Music Premium. OpenSpot is a free, open source player that streams from YouTube Music. Pick a song, press play, and build a library on your device.

<p align="center">
  <img src="docs/readme/mac-home.png" alt="OpenSpot desktop player showing the music library, playlists and lyrics" width="100%">
</p>

## What you can do for free

- **Start with one song.** Play it on demand, queue up the next track, or start a radio mix to discover similar music.
- **Bring your favorites along.** Pin favorites, organize playlists into folders, and download music for offline listening.
- **Follow the lyrics.** See synced lyrics when available and check the credits behind a track.
- **Tune the sound.** Adjust the equalizer, set a crossfade between songs, or fall asleep to a playlist with the sleep timer.

## Installation

| Device | Choose a file from the [latest release](https://github.com/kushalchalla981-tech/OpenSpot/releases/latest) |
| --- | --- |
| Windows PC | Run the **x64 setup EXE**, then open OpenSpot from the Start menu. |
| Android phone | Open the **ARM64 APK** and tap **Install**. If you're unsure which APK fits your phone, choose **Universal**. |

<details>
<summary><b>Can I use my Spotify account?</b></summary>

OpenSpot streams from YouTube Music. It doesn't play from Spotify or require a Spotify login.

</details>

<details>
<summary><b>Where does my library live?</b></summary>

OpenSpot stores your local playlists, listening history, and settings on your device. Installing the app on a second device doesn't automatically transfer that library.

</details>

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
