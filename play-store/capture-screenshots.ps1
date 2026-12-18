param(
    [string]$AdbPath = "",
    [string]$Serial = "",
    [string]$OutputDir = ""
)

$ErrorActionPreference = "Stop"

if (-not $OutputDir) {
    $OutputDir = Join-Path $PSScriptRoot "screenshots"
}

if (-not $AdbPath) {
    $candidates = @()
    if ($env:ANDROID_HOME) { $candidates += (Join-Path $env:ANDROID_HOME "platform-tools\adb.exe") }
    if ($env:ANDROID_SDK_ROOT) { $candidates += (Join-Path $env:ANDROID_SDK_ROOT "platform-tools\adb.exe") }
    $cmd = Get-Command adb -ErrorAction SilentlyContinue
    if ($cmd) { $candidates += $cmd.Source }
    $AdbPath = $candidates | Where-Object { $_ -and (Test-Path $_) } | Select-Object -First 1
}
if (-not $AdbPath) {
    throw "adb.exe not found. Pass -AdbPath <path-to-adb.exe> or set ANDROID_HOME."
}

$adbArgs = @()
if ($Serial) { $adbArgs += @("-s", $Serial) }

$deviceLines = & $AdbPath @adbArgs devices | Where-Object { $_ -match "^\S+\s+device$" }
if (-not $deviceLines) {
    throw "No authorized Android device found. Connect the phone with USB debugging enabled and check 'adb devices'."
}
Write-Host "Using device: $($deviceLines -join ', ')"

New-Item -ItemType Directory -Force -Path $OutputDir | Out-Null
$remotePath = "/sdcard/smsforwarder-playstore-shot.png"

& $AdbPath @adbArgs shell am start -n ch.benlu.smsforwarderapp/.MainActivity | Out-Null

$shots = @(
    @{ Name = "01-rules.png"; Prompt = "Rules list with one enabled demo rule (use demo numbers only)" },
    @{ Name = "02-add-rule.png"; Prompt = "Add Rule dialog with demo recipient and filter options" },
    @{ Name = "03-settings.png"; Prompt = "Settings screen (Background Service + Battery Optimization visible)" },
    @{ Name = "04-privacy.png"; Prompt = "Permission rationale dialog or Terms & Privacy screen" }
)

foreach ($shot in $shots) {
    Write-Host ""
    Write-Host "Navigate to: $($shot.Prompt)"
    Read-Host "Press Enter to capture $($shot.Name)" | Out-Null

    & $AdbPath @adbArgs shell screencap -p $remotePath | Out-Null
    $localPath = Join-Path $OutputDir $shot.Name
    & $AdbPath @adbArgs pull $remotePath $localPath | Out-Null
    & $AdbPath @adbArgs shell rm $remotePath | Out-Null
    Write-Host "Saved: $localPath"
}

Write-Host ""
Write-Host "Done. Review the PNGs in $OutputDir for personal data before uploading to Play Console."
