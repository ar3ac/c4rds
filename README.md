# C4rds Wallet 💳

A native, ultra-fast, and 100% offline-first Android application to manage your loyalty cards and barcodes (supermarkets, retail stores, gyms, memberships).

Built with modern Android engineering: Kotlin, Jetpack Compose, Material 3, Room Database, CameraX, and ZXing.

[![License: GPL v3+](https://img.shields.io/badge/License-GPLv3%2B-blue.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B-green.svg)](https://android.com)
[![Android CI](https://github.com/ar3ac/c4rds/actions/workflows/ci.yml/badge.svg)](https://github.com/ar3ac/c4rds/actions/workflows/ci.yml)
[![F-Droid Ready](https://img.shields.io/badge/F--Droid-Ready-brightgreen.svg)](https://f-droid.org)
[![Support on Ko-fi](https://img.shields.io/badge/Ko--fi-Support-29abe0?logo=ko-fi&logoColor=white)](https://ko-fi.com/ar3ac)

---

## 📱 Screenshots

<p align="center">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1_home.png" width="30%" alt="Home Screen" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2_detail.png" width="30%" alt="Card Detail Screen" />
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3_settings.png" width="30%" alt="Settings & Ko-fi" />
</p>

---

## 🚀 Key Features

- 🔒 **Privacy-First & Offline-First**: Your card numbers stay on your device unless you share or back them up. Internet access is used only for the public brand list and the optional online logo search. No user accounts, no analytics, no ad tracking, and no proprietary cloud SDKs.
- 📸 **100% Open-Source Barcode & QR Scanner**: Powered by **CameraX** and **ZXing Core** (`com.google.zxing:core`).
  - Sensor-rotation aware (handles 0°, 90°, 180°, and 270° orientations seamlessly).
  - Handles CameraX memory rowStride buffer alignment cleanly.
  - Multi-pass decoding: `GlobalHistogramBinarizer` for lightning-fast 1D retail barcode detection, `HybridBinarizer` for 2D/QR codes, and inverted luminance fallback.
  - Dual-orientation detection: scans barcodes held both horizontally and vertically without manual rotation.
  - Interactive camera controls: Tap-to-focus with center autofocus metering, pinch-to-zoom, 1.0x / 2.0x quick zoom toggle, animated laser scanning guide, and integrated flashlight support.
  - Preallocated zero-allocation frame buffers eliminating GC pauses and frame drops during live camera analysis.
  - Gallery scanner support: decode barcodes and QR codes directly from imported images with multi-pass decoding.
  - Automatic normalization of 12-digit UPC-A codes to standard European EAN-13.
- 📐 **High-Resolution & Zoom-Resistant Barcode Rendering**:
  - Pixel-perfect 1-bit sharp rendering with nearest-neighbor sampling (`FilterQuality.None`), eliminating bilinear blur and gray edge artifacts.
  - Aspect-ratio preservation (`ContentScale.Fit`) to prevent bar distortion or squishing.
  - Full compliance with ISO/IEC and GS1 standards with guaranteed 10-module Quiet Zone margins for 1D retail barcodes (Code 128, EAN-13, UPC).
  - Adaptive layout for system Display Zoom / Accessibility scaling: dynamically recovers horizontal margin space to ensure barcodes always occupy maximum physical screen width.
  - Interactive Fullscreen Barcode Dialog with 1-tap 90° rotation to stretch 1D barcodes across the device's longest dimension on stubborn flatbed or laser supermarket scanners.
- 💡 **Automatic Temporary Peak Brightness**: When viewing a card, screen brightness automatically boosts to 100% (`FLAG_KEEP_SCREEN_ON`) for instant readability at store self-checkouts. The original system brightness is immediately restored upon exiting.
- ⚡ **Android App Shortcuts (Dynamic & Pinned)**: Long-press the app icon on the Android launcher to access your favorite cards instantly, or pin dedicated 1-tap shortcuts with official store icons directly to your home screen.
- 🎨 **Modern Material 3 UI & Cloud Logos**: Clean, responsive layout with glassmorphic accents, brand search bar, and custom card reordering. Official store logos are cached locally and synchronized from a public static database (`brands.json`) with procedural color avatar fallbacks.
- 🌐 **Full Internationalization (i18n)**: Default English interface for international and F-Droid users, with automatic native Italian localization (`values-it`).
- 📦 **Open JSON Backup & Cross-Device Sharing**:
  - Full backup/restore via Android Storage Access Framework (SAF) using open `.c4rds` JSON format (with embedded Base64 custom logos).
  - Selective import options: "Add to existing" or "Replace all".
  - Deep Link & Web Sharing: Share individual cards with family via web links (`https://ar3ac.github.io/c4rds-share/create/#...`; the card data stays in the URL fragment, which is never sent to the server) or shared `.c4rds` files.

---

## 🛠️ Tech Stack

- **Package ID**: `io.github.ar3ac.c4rds`
- **License**: GNU General Public License v3.0 or later ([GPL-3.0-or-later](LICENSE))
- **Language**: Kotlin 1.9+
- **UI Toolkit**: Jetpack Compose + Material 3
- **Local Persistence**: Room Database + Coroutines & Flow
- **Camera & Scanning**: CameraX (`androidx.camera`) + ZXing Core (`com.google.zxing:core`)
- **Image Loading**: Coil (`io.coil-kt:coil-compose`)
- **Serialization**: Google Gson
- **Shortcuts**: AndroidX `ShortcutManagerCompat`

---

## 🏛️ Architecture & Engineering Notes

- **Unified Open-Source Scanner**: In [`BarcodeScannerEngine.kt`](app/src/main/java/io/github/ar3ac/c4rds/ui/scan/BarcodeScannerEngine.kt), CameraX YUV_420_888 luminance planes are extracted and transposed according to the hardware sensor rotation (`rotationDegrees`). Preallocated memory buffers prevent GC pauses, while dual binarization (`GlobalHistogramBinarizer` + `HybridBinarizer`) and inverted fallback deliver sub-10ms omnidirectional barcode scanning.
- **Fastlane Metadata**: Packaged in `fastlane/metadata/android/` (`en-US` and `it-IT`) compliant with F-Droid automated submission pipelines.
- **Clean & Reproducible F-Droid Release Builds**:
  - R8 code minification (`isMinifyEnabled = true`) and resource shrinking (`isShrinkResources = true`) enabled with explicit ProGuard rules for Gson backup DTOs.
  - Google Play `dependenciesInfo` metadata blocks are explicitly disabled in `app/build.gradle.kts` (`includeInApk = false`, `includeInBundle = false`), and `gradle-wrapper.properties` verifies Gradle downloads via `distributionSha256Sum`.
  - GitHub Releases publish signed release APKs built on JDK 21, verified bit-for-bit reproducible for F-Droid (`Binaries` & `AllowedAPKSigningKeys`).
- **Permissions**:
  - `android.permission.CAMERA`: Used strictly for live barcode/QR scanning via CameraX and ZXing.
  - `android.permission.INTERNET`: Used exclusively to fetch public brand logos (`https://ar3ac.github.io/c4rds-share/brands.json`) and for the optional online logo search, which sends the searched text to `seeklogo.com` and `autocomplete.clearbit.com` only when the user taps Search, and loads images from Seeklogo and Google (`gstatic.com`). Card numbers and telemetry are never sent to these services.
- **Deep Link Navigation**: Handled in `NavGraph.kt` and `AndroidManifest.xml` supporting `c4rds://`, `mycards://`, and `https://ar3ac.github.io/c4rds-share/create` URI schemes.
- **Brand Fallback System**: Implemented in `BrandIcon.kt`, providing three tiers of visual representation: local custom asset -> cloud cache -> deterministic colored monogram badge.

---

## 💻 Building and Development

### Prerequisites
- Android SDK (API 34 compileSdk, minSdk 26)
- JDK 21 (matches CI & F-Droid build environment for reproducible builds)
- Gradle 8.5+

### Build Commands

```bash
# Build Debug APK
gradle assembleDebug

# Build Release APK
gradle assembleRelease
```

### Automation Script

The included `build_and_deploy.sh` script automates compilation, copies the output APK to Dropbox for immediate phone testing, and commits/pushes changes to GitHub:

```bash
./build_and_deploy.sh "commit message"
```

---

## ☕ Support the Project

If you find C4rds helpful, consider supporting its development:

<a href="https://ko-fi.com/ar3ac" target="_blank"><img src="https://ko-fi.com/img/githubbutton_sm.svg" alt="Support on Ko-fi" style="height: 40px !important;"></a>

## ⚖️ Trademarks & Legal Disclaimer

All brand names, logos, and trademarks displayed in this application and repository are the property of their respective owners. Their inclusion is purely nominative and descriptive, intended solely to help individual users identify their personal loyalty cards.

C4rds is an independent, non-commercial, open-source project and is not affiliated with, authorized, sponsored, or endorsed by any of the respective brand owners.

If you are a trademark owner and wish to request the removal of a brand icon from the default preset database, please contact [luca.marrazzo@gmail.com](mailto:luca.marrazzo@gmail.com) and it will be removed promptly.

---

## 📄 License

Copyright (C) 2026 ar3ac

This program is free software: you can redistribute it and/or modify it under the terms of the **GNU General Public License** as published by the Free Software Foundation, **either version 3 of the License, or (at your option) any later version** (`GPL-3.0-or-later`).

This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the [LICENSE](LICENSE) file for the full GNU General Public License v3.0 text.
