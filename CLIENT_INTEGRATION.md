# SA:MP client integration notes

## Selected upstream

Repository: https://github.com/blazervng/gta-2.10

Pinned source commit: `3bb3b7636a426daba684c3fd3cde9d1faf60e7de`.

The upstream README describes this as a modified SA:MP Mobile 2.10 client and claims compatibility with SA:MP 0.3.7 on ARM64 and ARM32. This is an upstream claim; it has not yet been verified against the intended CRMP server.

The upstream repository contains an MIT license with the copyright notice `Copyright (c) 2025 kuzia15`. Preserve the full license text and upstream credits (x1y2z, kuzia15, psychobye, blazervng) when porting substantial portions. This license does not grant rights to third-party GTA:SA game assets.

## Audit findings

- LifeRush is an Android application using AGP 8.7.3, Gradle 8.9, Java 17, compileSdk 35, minSdk 26 and targetSdk 35.
- The upstream project is a separate Android **application**, not an Android library. Its Gradle file applies the application and Google Services plugins, defines its own application ID, signing configuration and dependencies. It cannot simply be added as `implementation project(...)`. A separate LifeRush `:samp-client` Android library module has now been created for the native engine, without importing the upstream app's signing setup or broad manifest.
- The upstream app declares minSdk 26. LifeRush's minimum has been raised from 23 to 26 to match the client engine module.
- The upstream Java game entry point `com.samp.mobile.game.SAMP` extends `GTASA`, which extends `WarMedia`. Its startup path loads native libraries `GTASA`, `bass` and `samp`; it calls native `initializeSAMP()`. Copying the Java activity alone cannot create a working client.
- The `:samp-client` library points its externalNativeBuild configuration at the pinned upstream CMake project, imports ABI-specific JNI libraries, compiles the upstream game Java classes and resources, and declares the SAMP game Activity in its manifest. The app depends on this module. CMake builds `opus` and `samp`.
- The upstream repository contains a committed signing keystore and its build script configures signing from that file. **Do not copy or reuse that keystore or its signing configuration.** LifeRush must use its own signing setup.
- The upstream manifest requests broad/legacy permissions (including all-files storage access, package installation and boot reception). Do not merge these permissions wholesale. Add only permissions justified by the final launcher/client design.
- The upstream tree includes game-related assets and data. They are deliberately not copied into the LifeRush APK. `GameDataInstaller` imports a user-selected folder into the `WarMedia` app-specific game directory and checks for `models/gta3.img` plus `data/handling.cfg`. This is a basic presence check, not a complete integrity/version check; the user must provide files they are entitled to use.
- The native client depends on GTA:SA engine libraries and game data. A launcher APK alone cannot provide a working game.
- The ported `WarMedia` resolves its game root through `getExternalFilesDir(null)`. The launcher imports a user-selected folder through Android's Storage Access Framework into that same app-specific directory, without requesting broad storage permissions. Android 11+ restricts selection of `Android/data` and `Android/obb` through this picker.

## Work completed in this branch

- The upstream project is linked as a pinned Git submodule at `client/sa-mp-mobile`.
- GitHub Actions checks out submodules recursively.
- The CI audit now verifies the pinned upstream revision and MIT license, the `SAMP → GTASA → WarMedia` Java entry chain, native CMake targets/link dependencies, both ABI-specific GTA engine and BASS libraries, and the separation of upstream signing material from the LifeRush app module.
- The Java game Activity/resources are included. The launcher home screen no longer shows appearance customization or game installation controls. Tapping PLAY opens a dedicated second screen using the same saved launcher background; game-data import and the launch action are located there. The second-screen launch action becomes enabled after the importer's basic file checks pass. The app icon is branded.
- Added `CC0AssetInstaller`, which downloads four pinned Kenney CC0 visual assets (forest background, house, palm tree, cloud) into app-private storage and displays them on the setup screen. Their source revision and license are recorded in `app/src/main/assets/CC0_ASSETS_LICENSE.txt`. These assets are art/prototype resources only; they are not GTA:SA data and cannot make the SA-MP client launchable by themselves. CI compilation/packaging still does not verify runtime game launch or server compatibility.

## Remaining integration work

1. Verify the actual game-data directory structure expected by the native engine; current checks only test two sentinel files.
2. Define a lawful, stable download source for redistributable client support files. No automatic GTA:SA data download is configured because the proprietary game package cannot be copied from an arbitrary project or redistributed without permission.
3. Connect launcher nickname/server settings to the native settings layer; passing Activity extras alone does not prove that native networking consumes them.
4. Diagnose the reported Play-time crash with device logs and test on a real ARM Android device.
5. Verify protocol compatibility against the intended CRMP server.

## Current status

The current branch compiles the upstream Java game Activity/resources as part of `:samp-client` and declares `com.samp.mobile.game.SAMP`. The launcher home screen contains no appearance-customization or game-install buttons. PLAY opens a second screen with the same saved background; that screen contains game-data import and the game launch control. Import copies user-selected game files into the app-specific directory used by `WarMedia` and performs a basic file-presence check. The app icon is a new built-in Life Rush mark. The setup screen automatically downloads four CC0 Kenney visual assets for its background and preview gallery. This is separate from the GTA:SA game-data requirement; the proprietary game package is not downloaded or bundled. This is not yet a verified playable client: the required data layout and integrity have not been tested with the native engine, the upstream `SAMP` Activity does not visibly consume the launcher extras, and no real-device launch or CRMP protocol test has passed. Do not treat the APK as a finished game launcher.


## Game-package download infrastructure (prepared, not yet live)

- Added `GamePackageDownloader`: HTTPS-only manifest and archive download, exact-size and SHA-256 verification, bounded ZIP extraction, and ZIP path-traversal protection.
- Added `distribution/server.js`: a minimal Node.js package endpoint exposing `/health`, `/manifest.json`, and `/game-package.zip`. It computes SHA-256 as a stream and refuses to serve a package unless the operator explicitly sets `ALLOW_REDISTRIBUTION=YES`.
- Added `distribution/README.md` and a manifest example describing deployment and package layout.
- **No GTA:SA/CRMP package or live download URL is included.** The server intentionally returns HTTP 503 until the owner supplies a package they have the right to redistribute and configures HTTPS hosting. The Android downloader is infrastructure code; the current setup screen still uses the local-folder import flow until a real manifest endpoint and compatible package are available.

## CDN download flow

- The second screen offers a CDN download action before the optional folder-import fallback.
- The APK reads the HTTPS manifest endpoint from the Gradle project property `LIFERUSH_GAME_MANIFEST_URL`, exposed as `BuildConfig.GAME_MANIFEST_URL`.
- Build with `./gradlew assembleDebug -PLIFERUSH_GAME_MANIFEST_URL=https://your-cdn.example/manifest.json`.
- The downloader validates manifest size and SHA-256, rejects non-HTTPS redirects, limits ZIP expansion, blocks ZIP path traversal, and only enables the game launch action after the existing basic file checks pass.
- No live CDN endpoint or proprietary GTA:SA package is included. Until a build points to a live manifest for a package the distributor is authorized to serve, the screen explicitly reports that CDN is not configured.
