[Setup]
AppId=VortexStandalone12111
AppName=Vortex Client
AppVersion=0.3.0
DefaultDirName={localappdata}\VortexClient
DisableDirPage=yes
DisableProgramGroupPage=yes
PrivilegesRequired=lowest
OutputDir=..\dist
OutputBaseFilename=VortexClient-Setup
WizardStyle=modern
UninstallDisplayIcon={app}\VortexClient.exe
ArchitecturesAllowed=x64compatible
DisableWelcomePage=no
UsePreviousAppDir=yes
AppMutex=Local\VortexClientLauncher12111
[Messages]
WelcomeLabel2=Install Vortex for Minecraft Java 1.21.11.%n%nYour first online launch downloads portable Prism Launcher, Java, Minecraft and Fabric automatically. Use a licensed Microsoft account. No official launcher is needed.%n%nClose Vortex, Prism and Minecraft before updating. Your worlds, settings and login stay on this PC.
[Files]
Source: "..\build\setup\VortexClient.exe"; DestDir: "{app}"; Flags: ignoreversion
Source: "..\build\setup\engine.sha256"; DestDir: "{app}"; Flags: ignoreversion
Source: "..\build\libs\VortexClient-1.21.11.jar"; DestDir: "{app}\data\instances\Vortex\minecraft\mods"; Flags: ignoreversion
Source: "..\build\setup\fabric-api.jar"; DestDir: "{app}\data\instances\Vortex\minecraft\mods"; Flags: ignoreversion
Source: "mmc-pack.json"; DestDir: "{app}\data\instances\Vortex"; Flags: ignoreversion
Source: "..\THIRD_PARTY_LICENSES.md"; DestDir: "{app}"; Flags: ignoreversion
Source: "performance.lock"; DestDir: "{app}"; Flags: ignoreversion
Source: "vanilla.json"; DestDir: "{app}\data\instances\Vanilla12111"; DestName: "mmc-pack.json"; Flags: ignoreversion
[Icons]
Name: "{userprograms}\Vortex Client"; Filename: "{app}\VortexClient.exe"
Name: "{userdesktop}\Vortex Client"; Filename: "{app}\VortexClient.exe"
[Run]
Filename: "{app}\VortexClient.exe"; Description: "Open Vortex Client"; Flags: postinstall nowait skipifsilent
