<#!
.SYNOPSIS
  Run OpenSpot in Tauri dev mode on Windows.
.DESCRIPTION
  Ensures libmpv is present (runs build-windows.ps1 -SkipUi if needed) then launches `cargo tauri dev`.
#>
param([switch]$SkipSetup)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

$mpvDir = Join-Path $root '.libmpv'
$mpvLib = Join-Path $mpvDir 'mpv.lib'
$mpvDll = Join-Path $root 'src-tauri\libmpv-2.dll'

if (-not $SkipSetup -and ((-not (Test-Path $mpvLib)) -or (-not (Test-Path $mpvDll)))) {
  Write-Host "libmpv not set up; running setup..."
  & powershell -ExecutionPolicy Bypass -File (Join-Path $PSScriptRoot 'build-windows.ps1') -SkipUi
}

if (Test-Path $mpvLib) {
  if ($env:RUSTFLAGS) { $env:RUSTFLAGS = "-L native=$mpvDir $env:RUSTFLAGS" } else { $env:RUSTFLAGS = "-L native=$mpvDir" }
}
$env:STATIC_VCRUNTIME = 'true'

Push-Location (Join-Path $root 'ui')
try { pnpm install } finally { Pop-Location }

& cargo tauri dev
