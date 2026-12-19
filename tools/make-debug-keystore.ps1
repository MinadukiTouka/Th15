# Create the workspace-local debug keystore on first build. ASCII-only for PS 5.1.
param([string]$Path)
$ErrorActionPreference = "Stop"
. (Join-Path $PSScriptRoot "env.ps1")
if (-not $Path) { $Path = Join-Path $env:TH15_PORT_ROOT "secrets\debug.keystore" }
if (Test-Path -LiteralPath $Path) {
  Write-Host "debug keystore already present: $Path"
  exit 0
}
$dir = Split-Path $Path -Parent
if (-not (Test-Path -LiteralPath $dir)) { New-Item -ItemType Directory -Force -Path $dir | Out-Null }
& (Join-Path $env:JAVA_HOME "bin\keytool.exe") -genkeypair -noprompt `
  -keystore $Path -storetype PKCS12 -storepass android -keypass android `
  -alias th15debug -keyalg RSA -keysize 2048 -validity 10000 `
  -dname "CN=th15 debug,O=local,C=CN"
if ($LASTEXITCODE -ne 0 -or -not (Test-Path -LiteralPath $Path)) { throw "keytool failed" }
Write-Host "created debug keystore: $Path"
