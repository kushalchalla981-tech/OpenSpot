# Contributing

Thanks for wanting to help. OpenSpot is a small project, so this is short.

## Before you start

- **Bugs:** open an issue with the bug form. Settings > About can copy your system details for you.
- **Bigger changes** (a new page, a new integration, anything that changes playback or
  extraction): open an issue first and describe what you want to build, so we can agree on the
  scope before you write code. Bug fixes can go straight to a pull request.

## Building from source

### Windows

Install Rust with MSVC, Visual Studio C++ Build Tools, Node.js 24, pnpm, 7-Zip and WebView2. From the repository root run

```powershell
powershell -ExecutionPolicy Bypass -File scripts/build-windows.ps1 -PrepareOnly
powershell -ExecutionPolicy Bypass -File scripts/dev-windows.ps1
```

The desktop app uses [Tauri](src-tauri) and [Svelte](ui). Run `pnpm check` and `pnpm test` in `ui` for frontend changes.

### Android

Build the [native core](android/core/README.md) before opening `android/` in Android Studio. The [Android workflow](.github/workflows/android.yml) lists the toolchain, native libraries and Gradle commands.

### Shared Rust code

Playback, search, downloads and the library live in [crates/core](crates/core). Keep changes focused, format edited code with rustfmt and include the checks you ran in your pull request.

## Pull requests

- One change per pull request, opened from a branch.
- Say why: what problem the change fixes, not only what the code does.
- Say what you tested ("played five tracks, checked the queue after a restart").
- Used AI to write the code? Name the model in the description.

## A note on scope

OpenSpot talks to YouTube's private API and breaks whenever YouTube changes something. Anything
extraction-related has to stay updatable (client versions in config, not hard-coded) and degrade
gracefully when a step fails.
