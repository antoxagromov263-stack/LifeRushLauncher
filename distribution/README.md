# LifeRush game-package distribution

This directory contains a small Node.js HTTP service for distributing a game-support ZIP that the project owner is legally allowed to redistribute. It does **not** contain GTA:SA, CRMP, Rockstar, or other proprietary game data.

## Endpoints

- `GET /health` — reports whether a package is configured.
- `GET /manifest.json` — returns version, HTTPS ZIP URL, exact byte size, and SHA-256.
- `GET /game-package.zip` — streams the configured ZIP.

The Android `GamePackageDownloader` reads this manifest, requires HTTPS, checks the exact size and SHA-256, rejects ZIP path traversal, and only then copies extracted files into the app's game-data directory.

## Configure

Use Node.js 18 or newer. Put an authorized, compatible package at a private path on the server, then set:

```sh
PACKAGE_FILE=/srv/liferush/game-package.zip
PACKAGE_VERSION=1
PUBLIC_HTTPS_BASE_URL=https://downloads.example.org
ALLOW_REDISTRIBUTION=YES
PORT=8080
node server.js
```

Put the service behind an HTTPS reverse proxy (for example, Caddy or nginx with TLS). Do not expose it over plain HTTP. Do not set `ALLOW_REDISTRIBUTION=YES` until you have confirmed the package's licence and redistribution rights.

## Package layout

The ZIP must contain the files in the exact directory structure expected by the pinned client. The current import check only looks for `models/gta3.img` and `data/handling.cfg`; that is a minimal presence test, **not** proof that a package is complete, compatible, or safe to run. The native client's full requirements still need to be verified on a device.

## Current status

No game package is included or configured. No download URL is published by this repository. The server deliberately returns HTTP 503 until a package file, HTTPS base URL, and explicit redistribution confirmation are provided. This prevents the launcher from pretending that an empty or unrelated archive is a valid game cache.

## CDN deployment

The package service can sit behind a CDN in front of an HTTPS origin. Configure the CDN to cache `/game-package.zip` briefly (the origin sends `Cache-Control: public, max-age=300`) and bypass cache for `/manifest.json` (the origin sends `Cache-Control: no-store`). Use HTTPS from client to CDN and from CDN to origin; do not replace ZIP responses with HTML error pages.

Set the Android build property to the public manifest URL:
`./gradlew assembleDebug -PLIFERUSH_GAME_MANIFEST_URL=https://cdn.your-domain.example/manifest.json`

The manifest must contain the actual ZIP byte size and SHA-256. Do not enable redistribution unless the package owner has documented rights to distribute every included file.
