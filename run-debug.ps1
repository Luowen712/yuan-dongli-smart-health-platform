$ErrorActionPreference = 'Stop'

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$configPath = Join-Path $projectRoot '.gradle\config.properties'
$javaHome = $null

if (Test-Path -LiteralPath $configPath) {
    $javaHome = (Get-Content -LiteralPath $configPath |
        Where-Object { $_ -match '^java\.home=' } |
        Select-Object -First 1) -replace '^java\.home=', ''
    $javaHome = $javaHome -replace '\\:', ':' -replace '\\\\', '\'
}

if ([string]::IsNullOrWhiteSpace($javaHome) -or -not (Test-Path -LiteralPath (Join-Path $javaHome 'bin\java.exe'))) {
    $javaHome = $env:JAVA_HOME
}

if ([string]::IsNullOrWhiteSpace($javaHome) -or -not (Test-Path -LiteralPath (Join-Path $javaHome 'bin\java.exe'))) {
    throw 'JDK 17 was not found. Select a valid Gradle JDK in Android Studio or set JAVA_HOME.'
}

$env:JAVA_HOME = $javaHome
$adb = Join-Path $env:LOCALAPPDATA 'Android\Sdk\platform-tools\adb.exe'
if (-not (Test-Path -LiteralPath $adb)) {
    throw "adb was not found at $adb. Verify the Android SDK installation."
}

Push-Location $projectRoot
try {
    & .\gradlew.bat :app:assembleDebug
    if ($LASTEXITCODE -ne 0) { throw "Gradle build failed with exit code $LASTEXITCODE" }

    $apk = Join-Path $projectRoot 'app\build\outputs\apk\debug\app-debug.apk'
    & $adb install -r $apk
    if ($LASTEXITCODE -ne 0) { throw "APK install failed with exit code $LASTEXITCODE" }

    & $adb shell am force-stop com.yuandl.health.platform
    & $adb shell monkey -p com.yuandl.health.platform -c android.intent.category.LAUNCHER 1
}
finally {
    Pop-Location
}
