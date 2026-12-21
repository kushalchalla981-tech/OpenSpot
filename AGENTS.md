# openspot_android (OpenSpot)

## What
- OpenSpot Windows and Android workspace (full repo copy, no build artifacts).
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

## Windows and Android release (v1.0.5)
- Both builds read src-tauri/tauri.conf.json. Increment release-revision.txt (1?99) before republishing a version. Reset it to 1 for a new version. Keep ui/package.json and the Gradle fallback in sync.
- Release Windows signs the updater package with OPENSPOT_UPDATER_KEY and OPENSPOT_UPDATER_PASSWORD. Release Android uses OPENSPOT_ANDROID_KEYSTORE and OPENSPOT_ANDROID_PASSWORD. Never commit secrets or use debug APKs for releases.
- Verify latest.json, android.json, SHA256SUMS and both installer types after publication. Older temporary Android signers cannot upgrade in place. Never uninstall or clear data to test an update.
- Windows uses ui/src/lib/kit/menus/glass.ts for popup snapshots. Preserve the CSS fallback and revoke blob URLs on close.
- Keep WebView2 scripts running during background playback. Measure private working set across OpenSpot and its WebView2 children. The 120 MB goal remains unverified.
- Android uses design/Material.kt for API 33+ refraction and keeps older API fallbacks. Check scrolling, playback and sheet dismissal.
- Run the UI checks and production build, Windows release check and Android workflow. Check the APK certificate against the prior release before publishing updates.
- Publish the x64 installer and arm64, armv7, x86_64 and universal APKs. Reusing a version may require a manual install.
