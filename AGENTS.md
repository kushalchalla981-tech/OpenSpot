# OpenSpot

OpenSpot is a free music player for Windows and Android. Keep the README focused on listening, downloads and installation. Put build instructions in [CONTRIBUTING.md](CONTRIBUTING.md).

## Code

- Shared playback and library logic live in `crates/core`. Keep platform policies scoped to their target.
- Windows uses `src-tauri`, `ui` and libmpv. Preserve the Regular Glass interface, native scrolling, queue restoration and gapless playback.
- Android uses `android/app` and the native bindings in `android/core`. Preserve the package ID, signing identity and user data.

## Windows memory

Measure the sum of private working sets for OpenSpot and its WebView2 descendants. Compare the same track, window state and elapsed time. Report startup peaks separately from sustained playback. The 150 MB goal is a target, not a guaranteed limit.

Keep audio registrations usable when prefetched bytes expire. Active requests own their buffers. Retain playback helpers through track transitions and let idle resources go after a pause.

## Releases

The current Windows refresh uses public version `1.0.0` and internal revision `2`. The updater compares `release-revision.txt` with the suffix in `latest.json`. Use the existing signing key and verify downloaded assets before announcing a release. Keep credentials outside the repository.
