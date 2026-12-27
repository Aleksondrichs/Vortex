$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$compiler = Join-Path ([Environment]::GetFolderPath('ProgramFilesX86')) 'Inno Setup 6\ISCC.exe'
if (!(Test-Path $compiler)) { throw 'Install Inno Setup 6 first.' }
if (!(Test-Path 'build/libs/VortexClient-1.21.11.jar')) { throw 'Run the Gradle build first.' }
$payload = Join-Path $PSScriptRoot 'build/setup'
New-Item -ItemType Directory -Force $payload | Out-Null
$csc = Join-Path $env:WINDIR 'Microsoft.NET\Framework64\v4.0.30319\csc.exe'
& $csc /nologo /target:winexe /platform:x64 /r:System.IO.Compression.FileSystem.dll /r:System.IO.Compression.dll /r:System.Web.Extensions.dll /r:System.Windows.Forms.dll /r:System.Drawing.dll "/out:$payload\VortexClient.exe" installer\Vortex.cs
if ($LASTEXITCODE) {throw 'Could not compile Vortex'}
function Receive-Dependency([string]$Uri,[string]$Target,[string]$Expected) {
    $hostName = ([uri]$Uri).Host
    if ($hostName -notin @('maven.fabricmc.net','libraries.minecraft.net','repo.maven.apache.org') -or !$Uri.StartsWith('https://')) {throw "Unexpected repository $Uri"}
    New-Item -ItemType Directory -Force (Split-Path $Target) | Out-Null
    Invoke-WebRequest -Uri $Uri -OutFile $Target -MaximumRetryCount 3
    if (!$Expected) { $Expected = (Invoke-RestMethod "$Uri.sha1" -MaximumRetryCount 3).ToString().Trim().Split(' ')[0] }
    if ((Get-FileHash $Target -Algorithm SHA1).Hash -ne $Expected) {throw "Upstream checksum mismatch for $Uri"}
}
$release = Invoke-RestMethod 'https://api.github.com/repos/PrismLauncher/PrismLauncher/releases/tags/12.0.0' -MaximumRetryCount 3
$archive = $release.assets | Where-Object name -eq 'PrismLauncher-Windows-MinGW-w64-Portable-12.0.0.zip'
if (!$archive -or $archive.digest -notmatch '^sha256:[0-9a-f]{64}$') {
    $release.assets.name
    throw 'No verified Windows portable asset'
}
$archive.digest.Substring(7) | Set-Content "$payload\engine.sha256" -Encoding ascii
Write-Host "Prism 12.0.0 $($archive.digest)"
$api='0.141.3+1.21.11'
Receive-Dependency "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/$api/fabric-api-$api.jar" "$payload\fabric-api.jar" ''
& $compiler installer\Vortex.iss
if ($LASTEXITCODE) { throw 'Installer compilation failed' }
