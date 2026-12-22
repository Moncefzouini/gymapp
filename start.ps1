# Démarre GymApp sur http://localhost:8085 (Ctrl+C pour arrêter).
Set-Location $PSScriptRoot
if (!(Test-Path 'target/gymapp-1.0.0.jar')) { ./build.ps1 }
# Le dossier .runtime contient Java et la DLL de connexion Windows à SQL Server.
& '.runtime/jdk-17.0.21.1+2/bin/java.exe' '-Djava.library.path=.runtime' '-jar' 'target/gymapp-1.0.0.jar'
