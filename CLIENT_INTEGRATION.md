# SA:MP client integration notes

## Selected upstream

Repository: https://github.com/blazervng/gta-2.10

The upstream README describes this as a modified SA:MP Mobile 2.10 client and claims compatibility with SA:MP 0.3.7 on ARM64 and ARM32. This is an upstream claim; it has not yet been verified against a CRMP server.

The repository contains an MIT license with the copyright notice `Copyright (c) 2025 kuzia15`. Preserve that notice and the license text with any copied substantial portions. The README also credits x1y2z, psychobye, and blazervng; preserve those credits when porting their work. This does not establish rights to third-party GTA:SA game assets.

## LifeRush compatibility facts

- LifeRush is a separate Android application using AGP 8.7.3, Gradle 8.9, Java 17, compileSdk 35, minSdk 23 and targetSdk 35.
- The upstream client is a separate Android project with native code and its own Gradle configuration. It cannot safely be copied over the LifeRush Gradle project as a single folder.
- The native client depends on GTA:SA engine libraries and game data. A launcher APK alone does not include those copyrighted game assets.
- The native libraries must be packaged for the device ABI. The upstream README lists ARM64 and ARM32 support; verify the actual built libraries and runtime loading before claiming both work.
- Any legacy shared-storage paths in the client must be migrated to app-specific storage or Android's Storage Access Framework for modern Android versions.

## Porting sequence

1. Preserve this upstream license and credits alongside any imported source.
2. Inventory Java/Kotlin classes, resources, manifests, native C/C++ sources, prebuilt `.so` files, and required game-data layout.
3. Isolate the client in a Gradle Android library/module or carefully merge its application components without replacing LifeRush's root Gradle setup.
4. Port native build configuration to a supported NDK and produce the required ABI libraries.
5. Replace hard-coded external-storage paths with app-scoped storage.
6. Connect the launch button to the client activity only after native libraries, engine data, and server connection have been verified.
7. Build and test on a real ARM Android device, then test protocol compatibility against the intended CRMP server.

## Current status

This file records the initial compatibility and licensing audit only. No upstream game-client source, proprietary game assets, or native libraries have been copied into LifeRush yet. The PLAY button is not yet a working game launch.
