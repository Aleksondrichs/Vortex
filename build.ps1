$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if (!(Test-Path .\gradlew.bat)) {
    & gradle wrapper --gradle-version 9.2.1
    if ($LASTEXITCODE -ne 0) { throw 'Bootstrap requires Gradle 9.2.1 and JDK 21.' }
}
& .\gradlew.bat clean build
exit $LASTEXITCODE
