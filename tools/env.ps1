# TH15 Android port - local toolchain environment (Windows PowerShell 5.1+).
#
# This file is deliberately ASCII-only: Windows PowerShell 5.1 reads BOM-less
# .ps1 files in the ANSI code page, so CJK here could corrupt parsing.
#
# Reuses only the binaries under C:\th08-toolchain. All project caches and
# outputs stay inside this workspace:
#   .gradle-home/  Gradle dependency cache      .android/  adb/key config
#   .build-tmp/    TEMP for compiler/daemon     secrets/  debug keystore
#
# Usage:
#   . .\tools\env.ps1
#
# Native builds also need a temporary ASCII drive alias (GNU make cannot stat
# a Chinese path on Windows); scripts\build-apk.ps1 creates and removes it.

$root = Split-Path $PSScriptRoot -Parent
$tools = "C:\th08-toolchain"

$env:TH15_TOOLS       = $tools
$env:TH15_PORT_ROOT   = $root
$env:JAVA_HOME        = Join-Path $tools "jdk17"
$env:ANDROID_HOME     = Join-Path $tools "android-sdk"
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
$env:ANDROID_NDK_HOME = Join-Path $env:ANDROID_HOME "ndk\27.1.12297006"
$env:TH15_GRADLE      = Join-Path $tools "gradle\gradle-9.8.2\bin\gradle.bat"
$env:TH15_NDK_BUILD   = Join-Path $env:ANDROID_NDK_HOME "ndk-build.cmd"

# Never inherit the toolchain's shared Gradle home: it would write caches for
# this port outside the workspace. The installed Gradle distribution is still
# reused, only its writable state moves here.
$env:GRADLE_USER_HOME  = Join-Path $root ".gradle-home"
$env:ANDROID_USER_HOME = Join-Path $root ".android"
$env:TH15_TMP          = Join-Path $root ".build-tmp"
foreach ($d in @($env:GRADLE_USER_HOME, $env:ANDROID_USER_HOME, $env:TH15_TMP)) {
  if (-not (Test-Path -LiteralPath $d)) { New-Item -ItemType Directory -Force -Path $d | Out-Null }
}
$env:TEMP = $env:TH15_TMP
$env:TMP  = $env:TH15_TMP

$env:GRADLE_OPTS = "-Dorg.gradle.jvmargs=-Xmx2048m -XX:MaxMetaspaceSize=512m -Dorg.gradle.daemon=false -Dorg.gradle.parallel=false -Dorg.gradle.workers.max=2"

$prepend = @(
  (Join-Path $tools "jdk17\bin"),
  (Join-Path $tools "gradle\gradle-9.8.2\bin"),
  (Join-Path $env:ANDROID_HOME "platform-tools"),
  (Join-Path $tools "cmake\bin"),
  (Join-Path $tools "git\cmd")
)
foreach ($p in $prepend) {
  if ((Test-Path -LiteralPath $p) -and (($env:PATH -split ';') -notcontains $p)) {
    $env:PATH = "$p;$env:PATH"
  }
}
