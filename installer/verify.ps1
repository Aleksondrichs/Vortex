$ErrorActionPreference='Stop'
$checks=Join-Path $env:RUNNER_TEMP 'LaunchChecks'
New-Item -ItemType Directory -Path $checks | Out-Null
Copy-Item installer/performance.lock $checks
$csc=Join-Path $env:WINDIR 'Microsoft.NET\Framework64\v4.0.30319\csc.exe'
& $csc /nologo /target:exe /main:Vortex.LaunchChecks /platform:x64 /r:System.IO.Compression.FileSystem.dll /r:System.IO.Compression.dll /r:System.Web.Extensions.dll /r:System.Windows.Forms.dll /r:System.Drawing.dll "/out:$checks\Test.exe" "$PSScriptRoot\Vortex.cs" "$PSScriptRoot\LaunchChecks.cs"
if ($LASTEXITCODE) {throw 'Regression tests did not compile'}
& "$checks\Test.exe"
if ($LASTEXITCODE) {throw 'Launcher fallback checks failed'}
$dest=Join-Path $env:RUNNER_TEMP 'Vortex Test'
$instance=Join-Path $dest 'data\instances\Vortex'
$game=Join-Path $instance 'minecraft'
function Install-Vortex {
    $process=Start-Process ./dist/VortexClient-Setup.exe -ArgumentList ('/VERYSILENT /SUPPRESSMSGBOXES /NORESTART /DIR="'+$dest+'"') -PassThru -Wait
    if ($process.ExitCode) {throw "Setup failed $($process.ExitCode)"}
}
function Prepare-Vortex {
    $process=Start-Process "$dest\VortexClient.exe" -ArgumentList '--prepare' -PassThru -Wait
    if ($process.ExitCode) {
        Get-Content "$dest\setup-error.txt" -ErrorAction Continue
        throw "Preparation failed $($process.ExitCode)"
    }
}
Install-Vortex
Prepare-Vortex
$clean = Get-Content "$dest\data\instances\Vanilla12111\mmc-pack.json" -Raw | ConvertFrom-Json
if ($clean.components.Count -ne 1 -or $clean.components[0].uid -ne 'net.minecraft') { throw 'Vanilla instance must contain only Minecraft' }
$check=Start-Process "$dest\VortexClient.exe" -ArgumentList '--check-performance' -PassThru -Wait
if ($check.ExitCode) {
    Get-Content "$dest\setup-error.txt" -ErrorAction Continue
    throw 'Performance download or offline preset switching failed'
}
if (@(Get-ChildItem "$game\mods\vortex-managed-*.jar").Count -ne 10) {throw 'Expected all 10 packages'}
Write-Host 'Verified all presets with offline cache and vanilla separation'
$engine="$dest\engine\12.0.0\prismlauncher.exe"
$proc=Start-Process $engine -ArgumentList '--version' -RedirectStandardOutput "$dest\version.txt" -PassThru
if (!$proc.WaitForExit(30000) -or $proc.ExitCode) {throw 'Prism failed to start'}
Get-Content "$dest\version.txt"
if (!(Select-String -Quiet -Path "$dest\data\prismlauncher.cfg" -Pattern 'AutomaticJavaDownload=true')) {throw 'Java missing'}
if ((Get-Content "$instance\mmc-pack.json" -Raw | ConvertFrom-Json).components.version -notcontains '0.18.6') {throw 'Missing Fabric'}
$jar='VortexClient-1.21.11.jar'
if ((Get-FileHash "$game\mods\$jar").Hash -ne (Get-FileHash "build/libs/$jar").Hash) {throw 'Bad mod'}
if ((Get-FileHash "$game\mods\fabric-api.jar").Hash -ne (Get-FileHash 'build/setup/fabric-api.jar').Hash) {throw 'Bad API'}
$sentinels=@("$game\options.txt","$game\mods\keep.txt","$dest\data\accounts.json","$game\saves\world\level.dat","$game\config\vortex\profiles.json")
foreach($file in $sentinels){New-Item -ItemType Directory -Force (Split-Path $file) | Out-Null;Set-Content $file 'preserve'}
Add-Content "$instance\instance.cfg" "KeepMe=true"
Install-Vortex
Prepare-Vortex
if (!(Select-String -Quiet -Path "$instance\instance.cfg" -Pattern 'KeepMe=true')) {throw 'Settings lost'}
foreach($file in $sentinels){if ((Get-Content $file) -ne 'preserve') {throw "Overwrote $file"}}
$remove=Start-Process "$dest\unins000.exe" -ArgumentList '/VERYSILENT /SUPPRESSMSGBOXES /NORESTART' -PassThru -Wait
if ($remove.ExitCode -or (Test-Path "$game\mods\$jar")) {throw 'Uninstall failed'}
foreach($file in $sentinels){if ((Get-Content $file) -ne 'preserve') {throw "Lost $file"}}
Write-Host 'Fresh install, verified engine startup, update, user data preservation and uninstall passed.'
