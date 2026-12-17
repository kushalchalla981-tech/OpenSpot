<#!
.SYNOPSIS
  Build OpenSpot on Windows (local dev / contributor setup).

.DESCRIPTION
  Automates the manual steps from docs/BUILD-PLATFORMS.md:
  - downloads a pinned shinchiro libmpv dev package (x64, non-v3)
  - generates an MSVC mpv.lib import library from libmpv-2.dll
  - copies libmpv-2.dll next to src-tauri (bundled by Tauri)
  - installs UI deps and builds the app

  Requirements: Rust (MSVC toolchain), Node + pnpm, Visual Studio Build Tools
  (for dumpbin/lib), 7z, and WebView2 Runtime (ships on Win10/11).

.EXAMPLE
  powershell -ExecutionPolicy Bypass -File scripts/build-windows.ps1
  powershell -ExecutionPolicy Bypass -File scripts/build-windows.ps1 -Release
  powershell -ExecutionPolicy Bypass -File scripts/build-windows.ps1 -SkipMpv
#>
param(
  [switch]$Release,
  [switch]$SkipMpv,
  [switch]$SkipUi
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

# Pinned libmpv dev build (same as CI). Keep in sync with .github/workflows/release-windows.yml.
$MpvDevUrl = 'https://github.com/fjenn/openspot__KEEP__/releases/download/deps/libmpv-2-x86_64-20260610-git-304426c.7z'
$MpvDevFallback = 'https://github.com/SimoHypers/limusic/releases/download/deps/libmpv-2-x86_64-20260610-git-304426c.7z'
$MpvDevSha256 = 'AF708EDCDF6ED12AC7B2BB31B4CBEBA0BF7D4EEF345A715EF5DE782C0DDD6671'
$MpvDir = Join-Path $root '.libmpv'

function Need($name) {
  if (-not (Get-Command $name -ErrorAction SilentlyContinue)) {
    throw "Missing required tool '$name'. Install it and make sure it is on PATH."
  }
}

function Enter-VsDev {
  $vswhere = "${env:ProgramFiles(x86)}\Microsoft Visual Studio\Installer\vswhere.exe"
  if (-not (Test-Path $vswhere)) { throw "vswhere.exe not found. Install Visual Studio Build Tools (C++)." }
  $vs = & $vswhere -latest -products * -property installationPath
  if (-not $vs) { throw "Visual Studio Build Tools not found (needed for dumpbin/lib to generate mpv.lib)." }
  Import-Module "$vs\Common7\Tools\Microsoft.VisualStudio.DevShell.dll"
  Enter-VsDevShell -VsInstallPath $vs -SkipAutomaticLocation -DevCmdArguments '-arch=x64 -host_arch=x64' | Out-Null
}

Need cargo
Need node
Need pnpm

if (-not $SkipMpv) {
  Need curl.exe
  Need 7z
  New-Item -ItemType Directory -Force -Path $MpvDir | Out-Null

  $archive = Join-Path $MpvDir 'mpv-dev.7z'
  $dll = Join-Path $MpvDir 'libmpv-2.dll'
  $lib = Join-Path $MpvDir 'mpv.lib'

  if (-not (Test-Path $dll) -or -not (Test-Path $lib)) {
    if (-not (Test-Path $archive)) {
      Write-Host "Downloading libmpv dev package..."
      & curl.exe -fSL --retry 3 -o $archive $MpvDevUrl
      if ($LASTEXITCODE -ne 0) {
        Write-Warning "Primary download failed, trying fallback..."
        & curl.exe -fSL --retry 3 -o $archive $MpvDevFallback
      }
    }
    $hash = (Get-FileHash $archive -Algorithm SHA256).Hash
    if ($hash -ne $MpvDevSha256) { throw "mpv-dev.7z SHA256 mismatch. Expected $MpvDevSha256 got $hash" }

    Write-Host "Extracting mpv-dev..."
    & 7z x $archive "-o$MpvDir" -y | Out-Null
    if ($LASTEXITCODE -ne 0) { throw "7z extraction failed" }

    # The DLL may be in a nested folder depending on package layout.
    $foundDll = Get-ChildItem -Path $MpvDir -Recurse -Filter 'libmpv-2.dll' | Select-Object -First 1
    if (-not $foundDll) { throw "libmpv-2.dll not found in extracted package" }
    if ($foundDll.FullName -ne $dll) { Copy-Item $foundDll.FullName $dll -Force }

    Write-Host "Generating MSVC import library (mpv.lib)..."
    Enter-VsDev
    Push-Location $MpvDir
    try {
      $exports = & dumpbin /exports libmpv-2.dll
      $names = $exports |
        Select-String -Pattern '^\s+\d+\s+[0-9A-Fa-f]+\s+[0-9A-Fa-f]+\s+(\w+)' |
        ForEach-Object { $_.Matches[0].Groups[1].Value }
      if ($names.Count -lt 50) { throw "Parsed only $($names.Count) exports from libmpv-2.dll; package layout may have changed." }
      @('EXPORTS') + ($names | ForEach-Object { "    $_" }) | Set-Content -Path (Join-Path $MpvDir 'mpv.def') -Encoding ascii
      & lib /def:mpv.def /name:libmpv-2.dll /out:mpv.lib /machine:x64 | Out-Null
      if (-not (Test-Path $lib)) { throw "lib.exe did not produce mpv.lib" }
    } finally {
      Pop-Location
    }
  } else {
    Write-Host "Using existing libmpv in $MpvDir"
  }

  Copy-Item (Join-Path $MpvDir 'libmpv-2.dll') (Join-Path $root 'src-tauri\libmpv-2.dll') -Force
  # Also place next to target exe for local cargo run / 	arget\debug runs.
  foreach ($d in @('target\debug','target\release')) {
    $td = Join-Path $root $d
    if (Test-Path $td) { Copy-Item (Join-Path $MpvDir 'libmpv-2.dll') (Join-Path $td 'libmpv-2.dll') -Force }
  }
  if ($env:RUSTFLAGS) { $env:RUSTFLAGS = "-L native=$MpvDir $env:RUSTFLAGS" } else { $env:RUSTFLAGS = "-L native=$MpvDir" }
  Write-Host "libmpv ready. RUSTFLAGS=$env:RUSTFLAGS"
}

# Match CI: static VC runtime for release-like builds.
$env:STATIC_VCRUNTIME = 'true'

if (-not $SkipUi) {
  Write-Host "Installing UI deps..."
  Push-Location (Join-Path $root 'ui')
  try {
    & pnpm install
    if ($LASTEXITCODE -ne 0) { throw "pnpm install failed" }
  } finally { Pop-Location }
}

if (-not (Get-Command cargo-tauri -ErrorAction SilentlyContinue)) {
  Write-Host "Installing tauri-cli (cargo-tauri)..."
  & cargo install tauri-cli --version '^2' --locked
}

if ($PrepareOnly) {
  Write-Host 'Setup complete. For dev: ="-L native="; cargo tauri dev'
  Write-Host 'For release: powershell -ExecutionPolicy Bypass -File scripts/build-windows.ps1 -Release'
  exit 0
}

Write-Host "Building (Release=$Release)..."
if ($Release) {
  Push-Location (Join-Path $root 'ui')
  try { & pnpm build; if ($LASTEXITCODE -ne 0) { throw "pnpm build failed" } } finally { Pop-Location }
  & cargo tauri build --bundles nsis
} else {
  # Dev build: build frontend once then launch tauri dev would be interactive.
  # We do a non-interactive debug build so this script is usable in CI/automation too.
  Push-Location (Join-Path $root 'ui')
  try { & pnpm build; if ($LASTEXITCODE -ne 0) { throw "pnpm build failed" } } finally { Pop-Location }
  & cargo build -p limusic-app
  Write-Host "Debug binary: target\debug\limusic-app.exe"
  Write-Host "For hot-reload dev: set RUSTFLAGS='-L native=$MpvDir' then run: cargo tauri dev"
}

Write-Host "Done."



