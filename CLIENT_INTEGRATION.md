# SA:MP client integration notes

## Selected upstream

Repository: https://github.com/blazervng/gta-2.10

Pinned source commit: `3bb3b7636a426daba684c3fd3cde9d1faf60e7de`.

The upstream README describes this as a modified SA:MP Mobile 2.10 client and claims compatibility with SA:MP 0.3.7 on ARM64 and ARM32. This is an upstream claim; it has not yet been verified against the intended CRMP server.

The upstream repository contains an MIT license with the copyright notice `Copyright (c) 2025 kuzia15`. Preserve the full license text and upstream credits (x1y2z, kuzia15, psychobye, blazervng) when porting substantial portions. This license does not grant rights to third-party GTA:SA game assets.

## Audit findings

- LifeRush is an Android application using AGP 8.7.3, Gradle 8.9, Java 17, compileSdk 35, minSdk 23 and targetSdk 35.
- The upstream project is a separate Android **application**, not an Android library. Its Gradle file applies the application and Google Services plugins, defines its own application ID, signing configuration and dependencies. It cannot simply be added as `implementation project(...)`. A separate LifeRush `:samp-client` Android library module has now been created for the native engine, without importing the upstream app's signing setup or broad manifest.
- The upstream app declares minSdk 26. LifeRush's minimum has been raised from 23 to 26 to match the client engine module.
- The upstream Java game entry point `com.samp.mobile.game.SAMP` extends `GTASA`, which extends `WarMedia`. Its startup path loads native libraries `GTASA`, `bass` and `samp`; it calls native `initializeSAMP()`. Copying the Java activity alone cannot create a working client.
- The `:samp-client` library points its externalNativeBuild configuration at the pinned upstream CMake project, imports ABI-specific JNI libraries, compiles the upstream game Java classes and resources, and declares the SAMP game Activity in its manifest. The app depends on this module. CMake builds `opus` and `samp`.
- The upstream repository contains a committed signing keystore and its build script configures signing from that file. **Do not copy or reuse that keystore or its signing configuration.** LifeRush must use its own signing setup.
- The upstream manifest requests broad/legacy permissions (including all-files storage access, package installation and boot reception). Do not merge these permissions wholesale. Add only permissions justified by the final launcher/client design.
- The upstream tree includes game-related assets and data. They are deliberately not copied into the LifeRush APK. A user-provided, lawfully obtained game installation/data set must remain separate from the launcher distribution.
- The native client depends on GTA:SA engine libraries and game data. A launcher APK alone cannot provide a working game.
- Legacy shared-storage paths must be migrated to app-specific storage or Android's Storage Access Framework before modern Android support can be claimed.

## Work completed in this branch

- The upstream project is linked as a pinned Git submodule at `client/sa-mp-mobile`.
- GitHub Actions checks out submodules recursively.
- The CI audit now verifies the pinned upstream revision and MIT license, the `SAMP → GTASA → WarMedia` Java entry chain, native CMake targets/link dependencies, both ABI-specific GTA engine and BASS libraries, and the separation of upstream signing material from the LifeRush app module.
- The earlier native-only build completed successfully, but did not yet compile the Java Activity. The current branch now includes the Java Activity/resources and PLAY-to-SAMP intent wiring; its Android CI build is running. Passing CI will verify compilation and packaging, not runtime game launch or server compatibility.

## Remaining integration work

1. Inventory Java classes, resources, manifests, native C/C++ sources, ABI-specific prebuilt `.so` files, and required game-data layout.
2. Extract a minimal client Android library/module from the upstream application, removing its application ID, signing setup, Google Services plugin and unrelated launcher components.
3. Reconcile dependencies and port the native CMake/NDK build without replacing LifeRush's root Gradle setup.
4. Resolve the minSdk 26 versus 23 compatibility decision.
5. Replace hard-coded external-storage paths with app-scoped storage.
6. Define a lawful game-data installation/verification flow; do not bundle third-party game assets without distribution rights.
7. Connect PLAY to the client entry activity only after native libraries, engine data and server connection have been verified.
8. Build and test on a real ARM Android device, then verify protocol compatibility against the intended CRMP server.

## Current status

The current branch compiles the upstream Java game Activity/resources as part of `:samp-client`, declares `com.samp.mobile.game.SAMP`, and changes PLAY to start that Activity while passing nickname and server address extras. This is not yet a verified playable client: game-data installation is absent, native consumption of those extras is not implemented/verified, and no real-device launch or CRMP protocol test has passed. Do not treat the current APK as a finished game launcher.
