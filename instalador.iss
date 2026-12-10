; Script de Inno Setup para HeroForge.
; Requisito: haber generado antes la app-image con jpackage en instalador\imagen\HeroForge
; Compilar con:  ISCC instalador.iss   ->  instalador\salida\HeroForge-1.0.0-setup.exe

#define MiApp      "HeroForge"
#define MiVersion  "1.0.0"
#define MiAutor    "Luis Parra y Guillermo Martinez"
#define MiExe      "HeroForge.exe"

[Setup]
AppId={{291E986B-3F9D-4A00-8CDB-0F39A9E31832}
AppName={#MiApp}
AppVersion={#MiVersion}
AppVerName={#MiApp} {#MiVersion}
AppPublisher={#MiAutor}
VersionInfoVersion={#MiVersion}
VersionInfoProductName={#MiApp}
VersionInfoCompany={#MiAutor}
DefaultDirName={autopf}\{#MiApp}
DefaultGroupName={#MiApp}
ArchitecturesAllowed=x64compatible
ArchitecturesInstallIn64BitMode=x64compatible
SetupIconFile=recursos\heroforge.ico
UninstallDisplayIcon={app}\{#MiExe}
UninstallDisplayName={#MiApp}
OutputDir=instalador\salida
OutputBaseFilename={#MiApp}-{#MiVersion}-setup
Compression=lzma2
SolidCompression=yes
WizardStyle=modern
PrivilegesRequired=admin

[Languages]
Name: "spanish"; MessagesFile: "compiler:Languages\Spanish.isl"

[Tasks]
Name: "desktopicon"; Description: "{cm:CreateDesktopIcon}"; GroupDescription: "{cm:AdditionalIcons}"; Flags: unchecked

[Files]
Source: "instalador\imagen\HeroForge\*"; DestDir: "{app}"; Flags: ignoreversion recursesubdirs createallsubdirs

[Icons]
Name: "{group}\{#MiApp}"; Filename: "{app}\{#MiExe}"
Name: "{group}\Desinstalar {#MiApp}"; Filename: "{uninstallexe}"
Name: "{autodesktop}\{#MiApp}"; Filename: "{app}\{#MiExe}"; Tasks: desktopicon

[Run]
Filename: "{app}\{#MiExe}"; Description: "{cm:LaunchProgram,{#MiApp}}"; Flags: nowait postinstall skipifsilent
