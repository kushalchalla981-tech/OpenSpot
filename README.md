<div align="center">

# <span style="color:#B8F04A">OpenSpot</span>

### The free, reliable alternative for Spotify / YouTube Music listeners.

**Play music without ads, accounts, or tracking — on Windows and Android.**

<p>
  <a href="https://github.com/kushalchalla981-tech/OpenSpot/releases/latest">
    <img alt="Download" src="https://img.shields.io/badge/Download-Latest%20Release-B8F04A?style=for-the-badge&labelColor=14181d&logo=github&logoColor=white">
  </a>
  <a href="LICENSE">
    <img alt="License GPL-3.0" src="https://img.shields.io/badge/License-GPL--3.0-7CC7FF?style=for-the-badge&labelColor=14181d">
  </a>
  <img alt="Windows Android" src="https://img.shields.io/badge/Platforms-Windows%20%7C%20Android-FFB86B?style=for-the-badge&labelColor=14181d">
  <img alt="No Ads" src="https://img.shields.io/badge/Ads-None-B8F04A?style=for-the-badge&labelColor=14181d">
</p>

<p>
  <a href="https://github.com/kushalchalla981-tech/OpenSpot/releases/latest"><b>⬇ Download</b></a>
  &nbsp;•&nbsp;
  <a href="#-why-people-switch-to-openspot"><b>Why OpenSpot</b></a>
  &nbsp;•&nbsp;
  <a href="#-build-from-source"><b>Build</b></a>
  &nbsp;•&nbsp;
  <a href="https://github.com/kushalchalla981-tech/OpenSpot/issues"><b>Issues</b></a>
</p>

</div>

<p align="center">
  <img src="docs/readme/hero-v1.0.6-3d.svg" alt="OpenSpot 3D hero" width="1000">
</p>

<p align="center">
  <img src="docs/readme/mac-home.png" alt="OpenSpot desktop UI" width="920">
</p>

---

## 🎧 Why people switch to OpenSpot

<table>
<tr>
<td width="50%">

### 🟢 Free, for real
No premium plan. No paywall. No "trial ended".  
Just download and play.

### 🔒 Private by default
No account required. No analytics. No tracking.  
Your playlists, history, and settings stay on your device.

</td>
<td width="50%">

### ⚡ Reliable daily player
Built for fast search, smooth playback, queue control, downloads, and local-first use.

### 🪟📱 Windows + Android
Same OpenSpot experience where you actually use it — desktop and phone.

</td>
</tr>
</table>

> **OpenSpot** is an independent open-source player project. It’s built as a clean, free alternative for people who are tired of ads, heavy apps, and locked-down listening.

---

## ✨ What you get

|  | Feature | Why it matters |
|---|---|---|
| 🎵 | **Music** | Search songs, albums, artists, playlists, charts, moods, radio |
| 🎚️ | **Real controls** | Queue, downloads, EQ, speed/pitch, reverb, crossfade, sleep timer |
| 🎙️ | **Podcasts** | Follow shows, new episodes, chapters, OPML import/export |
| 📚 | **Audiobooks** | LibriVox + Internet Archive with resume/chapters |
| 📝 | **Lyrics** | Synced lyrics when available, plus credits/info |
| 💾 | **Local library** | Playlists, folders, pins, liked songs, stats, imports |

---

## 🧊 Modern UI (built to feel good)

- **Midnight + Liquid Glass** look (clean, dark, readable)
- **No clutter** — focused on playing music
- **Fast navigation** with keyboard/mouse/touch support
- **Desktop + mobile layouts** tuned for real use

---

## ⬇️ Install

### 🪟 Windows
1. Download the latest **Windows Setup `.exe`** from **[Releases](https://github.com/kushalchalla981-tech/OpenSpot/releases/latest)**.
2. Run installer.
3. If SmartScreen appears: **More info → Run anyway** (unsigned community build).

### 🤖 Android
1. Download the latest APK from **[Releases](https://github.com/kushalchalla981-tech/OpenSpot/releases/latest)**.
2. Most phones: use **`arm64-v8a`** APK.
3. Install the APK (allow install from your browser/file manager if asked).

---

## 🆕 What's New

### v1.0.6 (current)
- **Windows + Android:** Latest glass/UI polish, scrolling fixes, and release/update reliability updates.

### v1.0.5
- **Windows + Android:** Update check fixed to use latest GitHub release and direct download/install link.
- **Windows:** Lower background activity by default (hidden-window update checks skipped; no new setting).
- **Windows + Android:** v1.0.4 liquid-glass/readability and Windows+Android-only release cleanup included.

### v1.0.4
- **Windows + Android:** Stronger liquid-glass menus/overlays with better blur and readable text contrast.
- **Windows:** Lower RAM/background activity by default (no new setting).
- **Android:** Smaller install footprint work (per-ABI APKs primary; packaging cleanup).
- **Windows + Android:** Update-check fix and in-app What's New.

### v1.0.3
- **Windows + Android:** Clear-glass menus/overlays and cumulative What's New notes.

### v1.0.2
- **Windows + Android:** UI refresh (Midnight Studio + Neo-Brutalist), display scale, zoom fixes.
- **Android:** Touch/freeze fixes, hidden iPhone-link option.

### v1.0.1
- **Windows + Android:** Spotify profile import fixes.
- **Android:** Build/Gradle packaging fixes.

### v1.0.0
- Initial OpenSpot release (forked from Spotless) with full rebrand and local-first playback.

---

## 🛠 Build from source

### Windows
Prereqs: Rust (MSVC), Node.js 20+ + pnpm, Visual Studio C++ Build Tools, 7-Zip, WebView2.

```powershell
powershell -ExecutionPolicy Bypass -File scripts/build-windows.ps1 -PrepareOnly
powershell -ExecutionPolicy Bypass -File scripts/dev-windows.ps1
```

### Android
Use Android Studio / Gradle in `android/` (see project scripts/workflows).

---

## 🔐 Privacy

OpenSpot is designed to be boring in the best way:

- no account
- no ads
- no analytics/tracking
- local-first data

See [PRIVACY.md](PRIVACY.md).

---

## 🤝 Contributing

PRs welcome. Keep changes focused and easy to review.

- [CONTRIBUTING.md](CONTRIBUTING.md)
- [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md)
- [SECURITY.md](SECURITY.md)

---

## Credits

- Forked from [Spotless](https://github.com/fjenn/spotless) by Frank
- Built with Rust, Tauri, Svelte, libmpv, and the YouTube Music ecosystem

## License

[GPL-3.0-or-later](LICENSE)
