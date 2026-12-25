#!/usr/bin/env bash
# Builds SnapSelect-<version>.dmg (run on a Mac; the DMG matches this Mac's CPU).
set -euo pipefail
cd "$(dirname "$0")/.."

VERSION="1.0"
JAR="snapselect-1.0-SNAPSHOT.jar"

mvn -q clean package dependency:copy-dependencies \
    -DincludeScope=runtime -DoutputDirectory=target/libs
cp "target/$JAR" target/libs/

rm -rf target/installer
jpackage --type dmg --name SnapSelect --app-version "$VERSION" \
  --vendor "SnapSelect" \
  --input target/libs --main-jar "$JAR" \
  --main-class com.snapselect.Launcher \
  --icon packaging/SnapSelect.icns \
  --java-options "--enable-native-access=ALL-UNNAMED" \
  --dest target/installer

echo "Done: $(ls target/installer/*.dmg)"
