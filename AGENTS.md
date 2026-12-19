# openspot_android (OpenSpot)

## What
- OpenSpot Android-focused workspace (full repo copy, no build artifacts).
- Stack: Kotlin/Compose Android app + shared Rust core (`crates/`, `android/core`) + Svelte UI assets.

## Key paths
- `android/` - Android app + Gradle config.
- `android/core/` - Rust core JNI/UniFFI build for Android.
- `android/app/src/main/java/app/openspot/shell/RootView.kt` - Compose root/tabs/chrome.
- `android/app/src/main/java/app/openspot/shell/NowPlaying.kt` - now-playing overlay.
- `android/app/src/main/java/app/openspot/design/Gestures.kt` - gesture helpers (`allowsHitTesting`, drag).
- `android/app/src/main/java/app/openspot/screens/Import.kt` - Spotify import flow.
- `ui/src/lib/zoom.svelte.ts` - web/Tauri zoom (Android CSS zoom fallback disabled).
- `scripts/build-android-core.sh` - builds Rust core for ABIs + regenerates UniFFI Kotlin bindings.
- `.github/workflows/android.yml` - Android CI (trigger: `ci/android**`, `workflow_dispatch`).

## Build / install
- Local Windows Rust cross-build for Android was previously broken (`rquickjs-sys` bindgen/libclang). Prefer CI for full core builds.
- CI APKs are the reliable way to ship: CI builds `.so` and regenerates `encore_ffi.kt` before Gradle build.
- Do NOT mix a CI-built `libencore_ffi.so` with a locally built APK using stale checked-in Kotlin bindings (causes `UniFFI API checksum mismatch` / "OpenSpot couldn't start").
- Local Gradle build works if JNI libs + matching UniFFI bindings are consistent: `cd android; $env:JAVA_HOME=...; java -classpath gradle\wrapper\gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain :app:assembleDebug`.
- MIUI may block ADB installs (`INSTALL_FAILED_USER_RESTRICTED: Invalid apk`). Workaround: push APK to `/sdcard/Download/` and install manually on device.

## Android touch-freeze (2026-12-19)
- Symptom: after playing a playlist/import flow, touches reached `ViewRootImpl` but Compose UI did not respond (could not navigate/change track). Some earlier builds allowed only random miniplayer taps.
- Fixes applied:
  - `RootView.kt`: render only the active tab (nav state stays in router) to avoid overlapping full-screen pointer targets.
  - `NowPlaying.kt`: compose Now Playing view only when open/animating.
  - `Import.kt`: timeout/error surfacing for Spotify import start/status/read to avoid silent hangs.
- Verify on device: open playlist, start playback, tap Search/Home/Library and next/prev; check `adb logcat` for `openspot.hang`/`FATAL`/`UniFFI`.

## Device / ADB
- Wireless ADB endpoint can change; reconnect with current `IP:PORT` from Wireless debugging.
- Example: `$adb="C:\Users\kusha\AppData\Local\Microsoft\WinGet\Packages\Google.PlatformTools_Microsoft.Winget.Source_8wekyb3d8bbwe\platform-tools\adb.exe"` then `& $adb connect <ip:port>`.
- Package: `app.openspotmusic.android`.

## Rules
- Read code before edits. Keep fixes minimal.
- Do not push unless asked.
- Test on device with ADB when possible.
- No gradients in UI.


## Scrolling
- Use platform-default fling (`ScrollableDefaults.flingBehavior()`) via `rememberIosFlingBehavior()` in `android/app/src/main/java/app/openspot/design/Scroll.kt` for smooth Spotify-like scrolling.
- Avoid custom decay implementations that feel blocky/sudden; prefer platform defaults unless there's a measured reason.
- Check all scroll surfaces: LazyVStack/LazyHStack/ScrollView wrappers and raw LazyColumn usages.

## Release (v1.0.2)
- GitHub release: `OpenSpot v1.0.2` (`v1.0.2` tag on `main`).
- Android asset: `OpenSpot-v1.0.2-Android.apk` (includes latest touch/scroll fixes from this session).
- Windows: `Release Windows` workflow runs on tag push; attach/verify installer asset when complete.
- Repo state requested by user: main branch only (other ci branches removed).
