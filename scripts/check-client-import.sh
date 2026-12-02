#!/usr/bin/env bash
set -euo pipefail

CLIENT_DIR="client/sa-mp-mobile"
EXPECTED_COMMIT="3bb3b7636a426daba684c3fd3cde9d1faf60e7de"

test -f .gitmodules
grep -Fq "https://github.com/blazervng/gta-2.10.git" .gitmodules

test -f "$CLIENT_DIR/LICENSE"
grep -Fq "Copyright (c) 2025 kuzia15" "$CLIENT_DIR/LICENSE"

# Java entry chain and native build declarations required for a real client.
test -f "$CLIENT_DIR/app/src/main/java/com/samp/mobile/game/SAMP.java"
test -f "$CLIENT_DIR/app/src/main/java/com/samp/mobile/game/GTASA.java"
test -f "$CLIENT_DIR/app/src/main/java/com/wardrumstudios/utils/WarMedia.java"
test -f "$CLIENT_DIR/app/src/main/cpp/CMakeLists.txt"
test -f "$CLIENT_DIR/app/src/main/cpp/samp/CMakeLists.txt"

grep -Fq 'System.loadLibrary("GTASA")' "$CLIENT_DIR/app/src/main/java/com/samp/mobile/game/GTASA.java"
grep -Fq 'System.loadLibrary("bass")' "$CLIENT_DIR/app/src/main/java/com/samp/mobile/game/GTASA.java"
grep -Fq 'System.loadLibrary("samp")' "$CLIENT_DIR/app/src/main/java/com/samp/mobile/game/GTASA.java"
grep -Fq 'add_library(samp SHARED' "$CLIENT_DIR/app/src/main/cpp/samp/CMakeLists.txt"
grep -Fq 'opus shadowhook' "$CLIENT_DIR/app/src/main/cpp/samp/CMakeLists.txt"

# Verify both supported ABIs have the GTA engine and BASS native dependency.
for abi in arm64-v8a armeabi-v7a; do
  test -f "$CLIENT_DIR/app/src/main/jniLibs/$abi/libGTASA.so"
  test -f "$CLIENT_DIR/app/src/main/cpp/samp/vendor/bass/libs/$abi/libbass.so"
done

test -f samp-client/build.gradle
test -f samp-client/src/main/AndroidManifest.xml
grep -Fq "namespace 'com.samp.mobile'" samp-client/build.gradle
grep -Fq "generated/clientJava" samp-client/build.gradle
grep -Fq "prepareClientJavaSources" samp-client/build.gradle
grep -Fq "taskName.contains('extract') && taskName.contains('annotations')" samp-client/build.gradle
grep -Fq "com/samp/mobile/game/**" samp-client/build.gradle
grep -Fq "com/nvidia/devtech/**" samp-client/build.gradle
grep -Fq "com/wardrumstudios/utils/**" samp-client/build.gradle
grep -Fq "res.srcDir '../client/sa-mp-mobile/app/src/main/res'" samp-client/build.gradle
grep -Fq "com.intuit.sdp:sdp-android:1.1.1" samp-client/build.gradle
grep -Fq "com.intuit.ssp:ssp-android:1.1.1" samp-client/build.gradle
grep -Fq 'com.samp.mobile.game.SAMP' samp-client/src/main/AndroidManifest.xml
grep -Fq 'gameIntent.setClassName(this, "com.samp.mobile.game.SAMP")' app/src/main/java/com/example/liferushlauncher/MainActivity.java
grep -Fq 'gameIntent.putExtra("nickname", nick)' app/src/main/java/com/example/liferushlauncher/MainActivity.java
grep -Fq 'gameIntent.putExtra("server_address", selectedServer.getAddress())' app/src/main/java/com/example/liferushlauncher/MainActivity.java

test -f app/src/main/java/com/example/liferushlauncher/GameDataInstaller.java
test -f app/src/main/java/com/example/liferushlauncher/CC0AssetInstaller.java
test -f app/src/main/assets/CC0_ASSETS_LICENSE.txt
grep -Fq '3694c6879e487c108f55677be7dd2ca75b07cc3b' app/src/main/java/com/example/liferushlauncher/CC0AssetInstaller.java
grep -Fq 'backgroundColorForest.png' app/src/main/java/com/example/liferushlauncher/CC0AssetInstaller.java
grep -Fq 'treePalm.png' app/src/main/java/com/example/liferushlauncher/CC0AssetInstaller.java
grep -Fq 'not GTA:SA game data' app/src/main/java/com/example/liferushlauncher/CC0AssetInstaller.java
grep -Fq 'DocumentFile.fromTreeUri' app/src/main/java/com/example/liferushlauncher/GameDataInstaller.java
grep -Fq 'models/gta3.img' app/src/main/java/com/example/liferushlauncher/GameDataInstaller.java
grep -Fq 'data/handling.cfg' app/src/main/java/com/example/liferushlauncher/GameDataInstaller.java
grep -Fq 'Intent.ACTION_OPEN_DOCUMENT_TREE' app/src/main/java/com/example/liferushlauncher/MainActivity.java
grep -Fq 'launcher_logo.img' app/src/main/java/com/example/liferushlauncher/MainActivity.java
grep -Fq 'launcher_background.img' app/src/main/java/com/example/liferushlauncher/MainActivity.java
grep -Fq 'private void showDataScreen()' app/src/main/java/com/example/liferushlauncher/MainActivity.java
grep -Fq 'private void showDownloadProgressScreen()' app/src/main/java/com/example/liferushlauncher/MainActivity.java
test -f app/src/main/res/drawable/ic_launcher.xml
grep -Fq 'android:icon="@drawable/ic_launcher"' app/src/main/AndroidManifest.xml
grep -Fq ":samp-client" settings.gradle
grep -Fq "project(':samp-client')" app/build.gradle
grep -Fq "minSdk 26" app/build.gradle
grep -Fq "sa-mp-mobile/app/src/main/cpp/CMakeLists.txt" samp-client/build.gradle
test -f "$CLIENT_DIR/app/src/main/cpp/samp/voice_new/Network.h"
grep -Fq "replace('../vendor/RakNet/', '../vendor/raknet/')" samp-client/build.gradle

# The upstream ShadowHook binary must be filtered into a generated JNI folder;
# the Maven AAR remains the single packaged provider of libshadowhook.so.
grep -Fq "prepareClientJniLibs" samp-client/build.gradle
grep -Fq "exclude '**/libshadowhook.so'" samp-client/build.gradle
grep -Fq "generated/filteredJniLibs" samp-client/build.gradle
grep -Fq "excludes += ['**/libshadowhook.so']" samp-client/build.gradle
if grep -Fq "jniLibs.srcDirs = ['../client/sa-mp-mobile/app/src/main/jniLibs']" samp-client/build.gradle; then
  echo "Do not feed the unfiltered upstream JNI directory directly to Android packaging."
  exit 1
fi

ACTUAL_COMMIT="$(git -C "$CLIENT_DIR" rev-parse HEAD)"
if [[ "$ACTUAL_COMMIT" != "$EXPECTED_COMMIT" ]]; then
  echo "Unexpected upstream client revision: $ACTUAL_COMMIT"
  exit 1
fi

# Never import the upstream private signing material/config into LifeRush.
test ! -e app/src/main/key.jks
if grep -Eq 'storePassword|keyPassword|storeFile' app/build.gradle; then
  echo "LifeRush app module must not contain embedded signing credentials."
  exit 1
fi

echo "Client pin, license, Java game sources/resources, PLAY entry point, ABI native dependencies and signing boundary: OK"

# Launcher home is intentionally clean: Play opens the dedicated setup/game screen.
grep -Fq 'play.setOnClickListener(v -> showDataScreen())' app/src/main/java/com/example/liferushlauncher/MainActivity.java
grep -Fq 'private void showDataScreen()' app/src/main/java/com/example/liferushlauncher/MainActivity.java
grep -Fq 'НЕТ, ЗАКРЫТЬ' app/src/main/java/com/example/liferushlauncher/MainActivity.java
grep -Fq 'ДА, ЗАГРУЗИТЬ' app/src/main/java/com/example/liferushlauncher/MainActivity.java
grep -Fq 'private void showDownloadFinishedScreen' app/src/main/java/com/example/liferushlauncher/MainActivity.java
if grep -Fq 'customize.setOnClickListener' app/src/main/java/com/example/liferushlauncher/MainActivity.java; then
  echo "Launcher home must not expose the appearance/customization button."
  exit 1
fi
if grep -Fq 'installButton.setOnClickListener' app/src/main/java/com/example/liferushlauncher/MainActivity.java; then
  echo "Game installation must only be available from the Play second screen."
  exit 1
fi

# The Play/update screens intentionally use a plain dark background without wallpaper.
grep -Fq 'screen.setBackgroundColor(0xFF101416)' app/src/main/java/com/example/liferushlauncher/MainActivity.java
if grep -Fq 'bg.setImageDrawable(backgroundImage.getDrawable())' app/src/main/java/com/example/liferushlauncher/MainActivity.java; then
  echo "The Play/update screen must not reuse a wallpaper image."
  exit 1
fi
if grep -Fq 'CC0AssetInstaller.ensureInstalled(this' app/src/main/java/com/example/liferushlauncher/MainActivity.java; then
  echo "The Play screen must not replace the launcher background with CC0 preview art."
  exit 1
fi
if grep -Fq 'assetGallery' app/src/main/java/com/example/liferushlauncher/MainActivity.java; then
  echo "The Play screen must not show the Kenney asset gallery."
  exit 1
fi

# CDN download is wired into the Play setup screen and configured per build.
grep -Fq 'GamePackageDownloader.download(this, manifestUrl' app/src/main/java/com/example/liferushlauncher/MainActivity.java
grep -Fq 'ДА, ЗАГРУЗИТЬ' app/src/main/java/com/example/liferushlauncher/MainActivity.java
grep -Fq 'Скачано: ' app/src/main/java/com/example/liferushlauncher/GamePackageDownloader.java
grep -Fq 'BuildConfig.GAME_MANIFEST_URL' app/src/main/java/com/example/liferushlauncher/MainActivity.java
grep -Fq "buildConfigField 'String', 'GAME_MANIFEST_URL'" app/build.gradle
grep -Fq 'buildConfig true' app/build.gradle
grep -Fq 'CDN перенаправил запрос на небезопасный HTTP-адрес' app/src/main/java/com/example/liferushlauncher/GamePackageDownloader.java
