#!/bin/sh
# Prepares the Android build toolchain inside the Base44 dev container.
# Idempotent: the SDK lives on a named volume, so later runs skip the download.
set -e

SDK_DIR=/opt/android-sdk
SDKMANAGER="$SDK_DIR/cmdline-tools/latest/bin/sdkmanager"

if [ ! -x "$SDKMANAGER" ]; then
  apt-get update -qq
  apt-get install -y -qq unzip curl >/dev/null
  mkdir -p "$SDK_DIR/cmdline-tools"
  cd /tmp
  curl -fsSL -o cmdline-tools.zip \
    https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip
  unzip -q -o cmdline-tools.zip -d "$SDK_DIR/cmdline-tools"
  rm -f cmdline-tools.zip
  mv "$SDK_DIR/cmdline-tools/cmdline-tools" "$SDK_DIR/cmdline-tools/latest"
fi

yes | "$SDKMANAGER" --licenses >/dev/null 2>&1 || true
# compileSdk is 37. The platform ships under its minor-version id (37.0) while
# AGP looks for the directory "android-37", so ask for the id and let the
# manager place it. The canary channel is the fallback for a platform that has
# not reached the stable index yet.
"$SDKMANAGER" --install "platform-tools" "build-tools;37.0.0" "platforms;android-37.0" ||
  "$SDKMANAGER" --channel=3 --install "platform-tools" "build-tools;37.0.0" "platforms;android-37.0" ||
  "$SDKMANAGER" --channel=3 --install "platform-tools" "build-tools;37.0.0" "platforms;android-37.1"

touch "$SDK_DIR/.ready"
echo "Android SDK ready at $SDK_DIR"
