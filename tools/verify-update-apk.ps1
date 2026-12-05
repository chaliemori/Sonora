<#
.SYNOPSIS
    Checks that a Sonora APK can be installed over the existing app.

.DESCRIPTION
    Android installs an update only when the package, minSdk and signing
    certificate match the installed app and versionCode is greater. This
    script compares an APK with the identity pinned in gradle.properties and
    prints a pass/fail report. Run it before sending an APK to testers.

.EXAMPLE
    powershell -ExecutionPolicy Bypass -File tools\verify-update-apk.ps1 -Apk C:\builds\app-release.apk
#>
[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)]
    [string]$Apk
)

$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent $PSScriptRoot
$report = New-Object System.Collections.Generic.List[string]
$problems = New-Object System.Collections.Generic.List[string]

function Add-Problem([string]$text) {
    $problems.Add($text)
    $report.Add("FAIL  " + $text)
}

# Values pinned by the build: the published package and signing certificate.
$gradleProperties = @{}
$gradlePropertiesPath = Join-Path $repoRoot "gradle.properties"
foreach ($line in Get-Content -LiteralPath $gradlePropertiesPath) {
    $trimmed = $line.Trim()
    if ($trimmed.Length -eq 0 -or $trimmed.StartsWith("#")) { continue }
    $separator = $trimmed.IndexOf("=")
    if ($separator -lt 1) { continue }
    $gradleProperties[$trimmed.Substring(0, $separator).Trim()] = $trimmed.Substring($separator + 1).Trim()
}
$expectedPackage = "com.vzt.sonora"
$expectedMinSdk = 26
$expectedSigner = $gradleProperties["sonora.expectedCertSha256"]
$lastPublished = 0
[void][int]::TryParse($gradleProperties["sonora.lastPublishedVersionCode"], [ref]$lastPublished)
if (-not $expectedSigner) { throw "sonora.expectedCertSha256 is missing in gradle.properties." }
$expectedSignerHex = ($expectedSigner -replace ":", "").ToUpperInvariant()

# Locate the Android SDK the same way the build does (local.properties wins).
$sdk = $env:ANDROID_HOME
if (-not $sdk) {
    $localProperties = Join-Path $repoRoot "local.properties"
    if (Test-Path -LiteralPath $localProperties) {
        foreach ($line in Get-Content -LiteralPath $localProperties) {
            if ($line -match "^\s*sdk\.dir\s*=\s*(.+?)\s*$") {
                $sdk = $Matches[1]
                break
            }
        }
    }
}
if (-not $sdk) { throw "Android SDK not found. Set ANDROID_HOME or sdk.dir in local.properties." }
$buildToolsRoot = Join-Path $sdk "build-tools"
if (-not (Test-Path -LiteralPath $buildToolsRoot)) { throw "build-tools directory not found under $sdk." }
$buildTools = Get-ChildItem -LiteralPath $buildToolsRoot -Directory | Sort-Object Name -Descending
$aapt2 = $null
$apksigner = $null
foreach ($candidate in $buildTools) {
    $candidateAapt2 = Join-Path $candidate.FullName "aapt2.exe"
    $candidateSigner = Join-Path $candidate.FullName "apksigner.bat"
    if ((Test-Path -LiteralPath $candidateAapt2) -and (Test-Path -LiteralPath $candidateSigner)) {
        $aapt2 = $candidateAapt2
        $apksigner = $candidateSigner
        break
    }
}
if (-not $aapt2) { throw "aapt2/apksigner not found under $buildToolsRoot." }
if (-not $env:JAVA_HOME -and -not (Get-Command java -ErrorAction SilentlyContinue)) {
    throw "Java not found. Set JAVA_HOME to a JDK 17 installation before running this script."
}

if (-not (Test-Path -LiteralPath $Apk)) { throw "APK not found: $Apk" }
$apkPath = (Resolve-Path -LiteralPath $Apk).Path

# Package, version and minSdk from the APK manifest.
$badging = (& $aapt2 dump badging $apkPath 2>&1 | Out-String)
if ($LASTEXITCODE -ne 0) { throw "aapt2 failed to read the APK:" + [Environment]::NewLine + $badging }
$packageMatch = [regex]::Match($badging, "package: name='([^']+)' versionCode='([^']+)' versionName='([^']*)'")
if (-not $packageMatch.Success) { throw "Could not read package information from the APK." }
$packageName = $packageMatch.Groups[1].Value
$versionCode = 0
[void][int]::TryParse($packageMatch.Groups[2].Value, [ref]$versionCode)
$versionName = $packageMatch.Groups[3].Value
$minSdkMatch = [regex]::Match($badging, "minSdkVersion:'([0-9]+)'")
$minSdk = if ($minSdkMatch.Success) { [int]$minSdkMatch.Groups[1].Value } else { -1 }

# Signing certificate.
$certificateOutput = (& $apksigner verify --print-certs --verbose $apkPath 2>&1 | Out-String)
$signerHex = ""
if ($LASTEXITCODE -ne 0) {
    Add-Problem "The APK signature is invalid or the APK is unsigned."
} else {
    $signerMatch = [regex]::Match($certificateOutput, "Signer #1 certificate SHA-256 digest:\s*([0-9a-fA-F:]{64,95})")
    if ($signerMatch.Success) {
        $signerHex = ($signerMatch.Groups[1].Value -replace ":", "").ToUpperInvariant()
    } else {
        Add-Problem "Could not read the signing certificate."
    }
    if ($certificateOutput -notmatch "Number of signers: 1") {
        Add-Problem "Expected exactly one signer in the APK."
    }
}

# The checks Android performs on install.
if ($packageName -ne $expectedPackage) {
    Add-Problem "Package is '$packageName', expected '$expectedPackage'. The APK would install as a separate app."
}
if ($minSdk -ne $expectedMinSdk) {
    Add-Problem "minSdk is $minSdk, expected $expectedMinSdk."
}
if ($versionCode -le $lastPublished) {
    Add-Problem "versionCode $versionCode is not greater than the published $lastPublished; Android rejects it as a downgrade."
}
if ($signerHex -and $signerHex -ne $expectedSignerHex) {
    Add-Problem ("Signer is " + $signerHex + " but the installed app uses " + $expectedSignerHex + ". Android rejects this update; use the original release.keystore.")
}

$report.Insert(0, "APK:      " + $apkPath)
$report.Insert(1, "Package:  " + $packageName + "  versionCode: " + $versionCode + "  versionName: " + $versionName + "  minSdk: " + $minSdk)
$report.Insert(2, "Signer:   " + $signerHex)
$report.Insert(3, "Expected: " + $expectedSignerHex)
foreach ($line in $report) { Write-Host $line }
Write-Host ""
if ($problems.Count -gt 0) {
    Write-Host "RESULT: DO NOT SHIP - this APK cannot update the installed app in place." -ForegroundColor Red
    exit 1
}
Write-Host "RESULT: OK - this APK updates the installed app in place (same package and signer, versionCode is newer)." -ForegroundColor Green
exit 0
