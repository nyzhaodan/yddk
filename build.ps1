param(
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]]$GradleArgs = @("assembleRelease")
)

$ErrorActionPreference = "Stop"
$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$sdkRoot = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } else { "C:\Android\Sdk" }
$jdkRoot = Get-ChildItem "C:\Android\Jdk21" -Directory -ErrorAction SilentlyContinue | Select-Object -First 1 -ExpandProperty FullName
if (-not $jdkRoot -and $env:JAVA_HOME -and (Test-Path "$env:JAVA_HOME\bin\java.exe")) {
    $jdkRoot = $env:JAVA_HOME
}

if (-not $jdkRoot) {
    throw "JDK 21 was not found. Install the build tools first."
}
if (-not (Test-Path "$sdkRoot\platforms\android-35\android.jar")) {
    throw "Android 35 SDK was not found: $sdkRoot"
}

$asciiLink = "C:\Android\Yingda"
if (-not (Test-Path $asciiLink)) {
    New-Item -ItemType Junction -Path $asciiLink -Target $projectRoot | Out-Null
}

$env:JAVA_HOME = $jdkRoot
$env:ANDROID_HOME = $sdkRoot
$env:ANDROID_SDK_ROOT = $sdkRoot
$env:GRADLE_USER_HOME = if ($env:GRADLE_USER_HOME) { $env:GRADLE_USER_HOME } else { "C:\Android\gradle-home" }

Push-Location $asciiLink
try {
    & ".\gradlew.bat" @GradleArgs
    exit $LASTEXITCODE
} finally {
    Pop-Location
}
