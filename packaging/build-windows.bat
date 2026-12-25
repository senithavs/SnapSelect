@echo off
REM Builds SnapSelect-<version>.exe. Run on Windows with JDK 26 and the WiX Toolset (v3) on PATH.
cd /d "%~dp0.."

set VERSION=1.0
set JAR=snapselect-1.0-SNAPSHOT.jar

call mvn -q clean package dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target/libs || exit /b 1
copy /y target\%JAR% target\libs\ || exit /b 1

if exist target\installer rmdir /s /q target\installer
jpackage --type exe --name SnapSelect --app-version %VERSION% --vendor "SnapSelect" ^
  --input target\libs --main-jar %JAR% ^
  --main-class com.snapselect.Launcher ^
  --icon packaging\SnapSelect.ico ^
  --java-options "--enable-native-access=ALL-UNNAMED" ^
  --win-menu --win-shortcut --win-dir-chooser ^
  --dest target\installer

echo Done. See target\installer
