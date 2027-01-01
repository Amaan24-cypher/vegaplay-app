# VegaPlay Android Wrapper & OTA Updater

Production-ready GitHub-hosted wrapper for **https://vegaplay.im**, featuring:
- **Android WebView Wrapper** (`android/`) with no URL bar, pull-to-refresh, offline fallback, and native OTA update dialog.
- **TWA / Bubblewrap Alternative** (`twa/`) if you control `vegaplay.im` and can host `/.well-known/assetlinks.json`.
- **GitHub Pages Companion Shell** (`web/`) with `manifest.json`, Service Worker `updatefound` reload banner, `offline.html`, and `version.json`.
- **Automated Signed APK Builds** via GitHub Actions (`.github/workflows/build-apk.yml`).

> **Note on Android OTA Security:** Android does not allow silent background installation of sideloaded APKs. When `version.json` reports a newer `versionCode`, the app opens the GitHub Release download URL and Android prompts the user to approve the installation.
