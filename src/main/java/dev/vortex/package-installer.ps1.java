$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$compiler = Join-Path ${env:ProgramFiles(x86)} 'Inno Setup 6\ISCC.exe'
if (!(Test-Path $compiler)) { throw 'Install Inno Setup 6 first.' }
if (!(Test-Path 'build/libs/VortexClient-1.21.11.jar')) { throw 'Run the Gradle build first.' }
& $compiler installer\Vortex.iss
if ($LASTEXITCODE -ne 0) { throw 'Installer compilation failed' }
