[Setup]
AppId=VortexFabric12111
AppName=Vortex Client - Fabric Edition
AppVersion=0.1.0
DefaultDirName={userappdata}\VortexClient\game
DisableDirPage=no
DisableProgramGroupPage=yes
PrivilegesRequired=lowest
OutputDir=..\dist
OutputBaseFilename=VortexClient-Setup
WizardStyle=modern
UninstallFilesDir={app}\vortex-uninstall
UninstallDisplayName=Vortex Client Mod (1.21.11)
UsePreviousAppDir=yes
AppendDefaultDirName=no
[Messages]
SelectDirDesc=Select a Minecraft 1.21.11 Fabric game folder
SelectDirLabel3=Choose the instance folder containing mods, not the mods folder itself. Requires Java 21, Fabric Loader 0.18.6 and Fabric API 0.141.3 for 1.21.11. This installs only Vortex. Close Minecraft first.
[Files]
Source: "..\build\libs\VortexClient-1.21.11.jar"; DestDir: "{app}\mods"; Flags: ignoreversion
[Code]
function NextButtonClick(CurPageID: Integer): Boolean;
begin
  Result := True;
  if (CurPageID = wpSelectDir) and (CompareText(ExtractFileName(RemoveBackslashUnlessRoot(WizardDirValue)), 'mods') = 0) then
  begin
    MsgBox('Select the parent of the mods folder.', mbError, MB_OK);
    Result := False;
  end;
end;
