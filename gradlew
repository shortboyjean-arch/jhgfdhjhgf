#!/bin/sh
# VOID Menu Gradle bootstrapper. Downloads Gradle once, then reuses it.
set -eu
GRADLE_VERSION="9.2.1"
GRADLE_HOME_BASE="${GRADLE_USER_HOME:-$HOME/.gradle}/voidmenu-bootstrap"
GRADLE_HOME="$GRADLE_HOME_BASE/gradle-$GRADLE_VERSION"
GRADLE_ZIP="$GRADLE_HOME_BASE/gradle-$GRADLE_VERSION-bin.zip"
if [ ! -x "$GRADLE_HOME/bin/gradle" ]; then
  mkdir -p "$GRADLE_HOME_BASE"
  if [ ! -f "$GRADLE_ZIP" ]; then
    echo "Downloading Gradle $GRADLE_VERSION (one-time setup)..."
    if command -v curl >/dev/null 2>&1; then
      curl -fL "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip" -o "$GRADLE_ZIP"
    elif command -v wget >/dev/null 2>&1; then
      wget -O "$GRADLE_ZIP" "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip"
    else
      echo "Install curl or wget to download Gradle." >&2; exit 1
    fi
  fi
  echo "Installing Gradle..."
  unzip -q -o "$GRADLE_ZIP" -d "$GRADLE_HOME_BASE"
fi
exec "$GRADLE_HOME/bin/gradle" "$@"
