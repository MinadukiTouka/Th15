# Build the TH15 Android APK, publish it to dist/ and write a SHA256 sidecar.
#
#   powershell -NoProfile -ExecutionPolicy Bypass -File scripts\build-apk.ps1
#   ... -VersionName 0.1.1 -Channel dev
#   ... -BundleData   # personal full package: th15.dat + thbgm.dat + msgothic.ttc
#
# EVERY build embeds msgothic.ttc (user rule). Default non-full builds contain no
# original TH15 game data or music. Any APK pushed to the user's phone must use
# -BundleData so it is the full data+music+font package; never push the public one.
param(
  [string]$VersionName = "1.0.10",
  [string]$Channel = "release",
  [string]$Abis = "arm64-v8a",
  [int]$MinSdk = 21,
  [switch]$Minify,
  [switch]$BundleData
)
$ErrorActionPreference = "Stop"
$root = Split-Path $PSScriptRoot -Parent
$original = (Get-Location).Path
. (Join-Path $root "tools\env.ps1")

if (-not (Test-Path -LiteralPath (Join-Path $root "th15-port\game\Types.hpp"))) {
  throw "th15-port/game missing; restore the imported saekaze/th15-switch baseline"
}
if (-not (Test-Path -LiteralPath (Join-Path $root "third_party\SDL2\Android.mk"))) {
  throw "third_party/SDL2 missing"
}
if (-not (Test-Path -LiteralPath (Join-Path $root "third_party\freetype\include\freetype\freetype.h"))) {
  throw "third_party/freetype missing"
}
if (-not (Test-Path -LiteralPath $env:TH15_GRADLE)) { throw "Gradle not found: $($env:TH15_GRADLE)" }
if (-not (Test-Path -LiteralPath $env:TH15_NDK_BUILD)) { throw "ndk-build not found: $($env:TH15_NDK_BUILD)" }

& (Join-Path $root "tools\make-debug-keystore.ps1")
if ($LASTEXITCODE -ne 0) { throw "debug keystore setup failed" }

# GNU make (ndk-build) on Windows cannot stat the Unicode workspace path.
# A temporary subst drive is only an alias to the same files: it creates no
# project files outside the workspace and is always removed in finally{}.
$alias = $null
foreach ($letter in @("T","U","V","W","X","Y","Z","S","R","Q","P")) {
  if (-not (Get-PSDrive -Name $letter -ErrorAction SilentlyContinue)) {
    & subst.exe "${letter}:" $root
    if ($LASTEXITCODE -eq 0 -and (Test-Path -LiteralPath "${letter}:\th15-port\game\Types.hpp")) {
      $alias = "${letter}:"; break
    }
    if ($LASTEXITCODE -eq 0) { & subst.exe "${letter}:" /D | Out-Null }
  }
}
if (-not $alias) { throw "no free drive letter for temporary subst alias" }
Write-Host "temporary ASCII build alias: $alias -> $root"

try {
  $vc = 100
  $parts = $VersionName -split '[.]'
  if ($parts.Count -ge 2) {
    $vc = [int]($parts[0] -replace '[^0-9].*$','') * 10000 +
          [int]($parts[1] -replace '[^0-9].*$','') * 100 +
          $(if ($parts.Count -ge 3) { [int]($parts[2] -replace '[^0-9].*$','') } else { 0 })
  }
  $props = @(
    "-Pth15.abis=$Abis",
    "-Pth15.minSdk=$MinSdk",
    "-Pth15.channel=$Channel",
    "-Pth15.versionName=$VersionName",
    "-Pth15.versionCode=$vc",
    "-Pth15.minify=$($Minify.IsPresent.ToString().ToLowerInvariant())",
    "-Pth15.bundleData=$($BundleData.IsPresent.ToString().ToLowerInvariant())"
  )
  # Gradle's -p is resolved relative to the current directory. Work from the
  # ASCII aliased th15-port and pass the relative project path "android".
  Set-Location -LiteralPath (Join-Path $alias "th15-port")
  Write-Host "building com.zun.th15 $VersionName ($vc), channel=$Channel abis=$Abis bundleData=$($BundleData.IsPresent)"
  & $env:TH15_GRADLE "-p" "android" "assembleRelease" @props
  if ($LASTEXITCODE -ne 0) { throw "Gradle assembleRelease failed ($LASTEXITCODE)" }

  $built = Join-Path $root "th15-port\android\app\build\outputs\apk\release\app-release.apk"
  if (-not (Test-Path -LiteralPath $built)) { throw "APK missing: $built" }
  $dist = Join-Path $root "dist"
  if (-not (Test-Path -LiteralPath $dist)) { New-Item -ItemType Directory -Force -Path $dist | Out-Null }
  $suffix = if ($Channel -eq "release") { "" } else { "-$Channel" }
  $abiSuffix = if ($Abis -eq "arm64-v8a") { "" } else { "-" + ($Abis -replace ',', '_') }
  $fullSuffix = if ($BundleData) { "-full" } else { "" }
  $name = "th15-$VersionName-android-apk$suffix$abiSuffix$fullSuffix.apk"
  $out = Join-Path $dist $name
  Copy-Item -LiteralPath $built -Destination $out -Force

  $apksigner = Join-Path $env:ANDROID_HOME "build-tools\36.0.0\apksigner.bat"
  if (Test-Path -LiteralPath $apksigner) {
    & $apksigner verify --verbose $out
    if ($LASTEXITCODE -ne 0) { throw "apksigner verification failed" }
  }
  $hash = (Get-FileHash -LiteralPath $out -Algorithm SHA256).Hash.ToLowerInvariant()
  "$hash  $name" | Set-Content -LiteralPath "$out.sha256" -Encoding ASCII
  Write-Host "APK: $out"
  Write-Host "size: $((Get-Item -LiteralPath $out).Length) bytes"
  Write-Host "sha256: $hash"
} finally {
  Set-Location -LiteralPath $original
  if ($alias) { & subst.exe $alias /D | Out-Null }
}
