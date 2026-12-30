# 🏎️ Auto Analytics
**The Ultimate Android Companion for Vehicle Management with AI Integration & Automated DevOps**

[![Develop CI](https://img.shields.io/badge/CI-GitHub%20Actions-2088FF?logo=github-actions&logoColor=white)](.github/workflows/develop.yml)
[![Release CD](https://img.shields.io/badge/CD-Fastlane%20%7C%20Play%20Store-34A853?logo=google-play&logoColor=white)](.github/workflows/release.yml)
[![Firebase App Distribution](https://img.shields.io/badge/Beta-Firebase%20App%20Distribution-FFCA28?logo=firebase&logoColor=black)](.github/workflows/develop.yml)
[![Car Catalog](https://img.shields.io/badge/Catalog-Brands%20%26%20Models-blueviolet)](CATALOG.md)
[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)

---

## 🌟 Key Features

### 🤖 AI-Powered Intelligence
- **Smart Diagnosis (Virtual Mechanic)**: Persistent chat with an expert AI car mechanic powered by **Gemini AI** with local response caching.
  - **History Persistence**: Conversations are saved per car and synced to the cloud.
  - **Context-Aware**: The AI knows your car's technical specs and history to provide precise advice.
  - **In-Memory & Local Response Cache**: Fast AI responses for identical diagnostic prompts.
- **AI Document Scanning**: Extract technical data from vehicle documents (registration certificates, etc.).
  - **Flexible Input**: Import documents via **Gallery** or **PDF** files.
  - **Manual Data Confirmation**: Review and select which scanned details (VIN, Make, Model, Year, etc.) to apply to your car profile.

### 🚘 Vehicle Catalog, Specs & Dataset
- **Comprehensive Car Catalog**: Browse the full list of supported car manufacturers, official brand logos, and models in [CATALOG.md](CATALOG.md) — covering everyday drivers, classics, performance cars, and EVs.
- **Structured Vehicle Specs Dataset**: Integrated technical vehicle data (`data`, `logos`, `manifest.json`, `index.json`) synced locally into `app/src/main/assets` via [`sync_assets.py`](sync_assets.py) from the external [`car-specs-dataset`](https://github.com/dariusepure/car-specs-dataset) repository.
- **Exhaustive Technical Profiles**: Track everything from **Vehicle Generation**, engine position/layout, and power output to tire dimensions, safety equipment, and **VIN** (with a clean monospace surface container).

### 🛠️ Comprehensive Vehicle Management
- **Advanced Search & Management**: Instantly find vehicles by **Make**, **Model**, **License Plate**, or **VIN**.
- **Bento-Style History Screens**: History logs for **Service**, **Tires**, **Inspections**, **Insurance**, and **Vignettes** featuring real-time statistics cards and a modern list layout.
- **Smart Mileage History**: Central place to track vehicle odometer progress with interactive **Vico Charts** and intelligent log imports.
- **Maintenance, Fuel & Legal Tracking**: Keep detailed technical logs, track fuel efficiency (L/100km or MPG), and monitor deadlines for **Technical Inspections**, **Insurance**, and **Vignettes**.

### 🔐 Secure Access, Room Database & Cloud Sync
- **Room Database & Offline-First Caching**: Local SQLite persistence via **Room Database** (`AppDatabase`, `CarDao`) combined with `LocalStorageHelper` and automated synchronization to **Firebase Firestore**.
- **Modern Authentication**: Sign in with Email/Password or **Google One Tap** (Credential Manager).
- **Cloud Backup**: Securely store your vehicle data, history, and AI logs in the cloud.

### 🚀 DevOps, CI/CD & Release Automation
Auto Analytics uses a complete automated delivery pipeline built with **GitHub Actions**, **Fastlane**, and **Python**:

| Workflow / Branch | Trigger | Pipeline Actions |
| :--- | :--- | :--- |
| **[`develop.yml`](.github/workflows/develop.yml)** (`develop`) | Push / PR / Manual | Runs unit tests (`testDebugUnitTest`) & builds debug APK (`assembleDebug`). On pushes mentioning `patch`, `minor`, or `major`, automatically bumps version, commits `Firebase App Distribution vX.Y.Z (N)`, builds a signed release APK, and deploys to **Firebase App Distribution** (`internal-testers`). |
| **[`release.yml`](.github/workflows/release.yml)** (`main`) | Push / PR / Manual | Runs unit tests (`testDebugUnitTest`). On pushes to `main`, automatically bumps version, commits `Google Play Store vX.Y.Z (N)`, builds `.aab` & `.apk`, deploys to **Google Play Store Production**, and publishes a **GitHub Release** with attached artifacts. |

- **Automated Semantic Versioning ([`release.py`](release.py))**: Increments `versionName` and `versionCode` in `app/build.gradle.kts` (`patch`, `minor`, or `major`) and creates target-specific release commits:
  - `Firebase App Distribution v{version} ({code})` on `develop`
  - `Google Play Store v{version} ({code})` on `main`
- **Fastlane Orchestration ([`fastlane/Fastfile`](fastlane/Fastfile))**: Ready-to-use lanes for `test`, `staging`, `beta`, `build_release`, `deploy_internal`, `production`, and `firebase`.
- **Secure Credentials Management**: Signing keystores and service account keys (`RELEASE_KEYSTORE_BASE64`, `PLAY_STORE_JSON_KEY`, `FIREBASE_SERVICE_ACCOUNT_KEY`) are injected exclusively through **GitHub Secrets** at build time and cleaned up afterward (`if: always()`).

### ⚡ Performance & Automated Testing
- **Optimized Build & Sync**: Configured with Gradle Build Cache, Configuration Cache (`org.gradle.configuration-cache=true`), parallel execution (`org.gradle.parallel=true`), **Ktor OkHttp** client engine, and Kotlin Daemon tuning.
- **Branded Startup Experience**: Custom Jetpack SplashScreen API with a smooth branded loading state eliminating cold-start flickering.
- **Automated Test Suite**: Unit tests (`CarFormattersTest`) and instrumented Compose UI tests (`AppFlowTest`).

### 🌗 Premium UI/UX
- **Material Design 3 (M3)**: Adaptive interface with refined card layouts (top-right action buttons, sleek license plate badges, and styled VIN containers).
- **Global Unit System**: Full support for **Metric** (km, L) and **Imperial** (mi, gal) units.
- **Multi-Language Support**: Full localization for **English** (default) and **Romanian** with persistent user preference storage independent of device system language.

---

## 📁 Project Highlights & Scripts

```text
Auto Analytics/
├── .github/workflows/
│   ├── develop.yml          # CI + Auto-bump + Firebase App Distribution
│   └── release.yml          # CI + Auto-bump + Google Play Store & GitHub Release
├── fastlane/
│   ├── Fastfile             # Build, test, Firebase & Play Store lanes
│   └── Appfile              # App package & key configuration
├── app/                     # Android application module (Kotlin / Compose)
├── CATALOG.md               # Supported car brands, logos & models catalog
├── release.py               # Semantic version bumper (patch / minor / major)
└── sync_assets.py           # Syncs car specs & logos from car-specs-dataset
```

### Useful Commands
```bash
# Sync latest vehicle specs and brand logos into app assets
python sync_assets.py

# Bump version manually (optional target: firebase | play)
python release.py patch
python release.py minor firebase
python release.py major play

# Run tests & builds via Fastlane
fastlane test
fastlane staging
fastlane firebase
fastlane production
```

---

## 🛠️ Tech Stack

| Category | Technology |
| :--- | :--- |
| **Language** | **Kotlin 2.1+** |
| **Compatibility** | **Android 10 (API 29) and up** |
| **UI Framework** | **Jetpack Compose** with **Material 3** |
| **AI Integration** | **Gemini REST API via Ktor** + **Firebase Remote Config** + **Local AI Cache** |
| **Vehicle Data** | **[`car-specs-dataset`](https://github.com/dariusepure/car-specs-dataset)** + [CATALOG.md](CATALOG.md) + `sync_assets.py` |
| **Local Storage** | **Room Database** (`AppDatabase`, `CarDao`) + **Offline-First Caching** (`LocalStorageHelper`) |
| **Cloud Backend** | **Firebase** (Firestore, Auth, Storage, Cloud Messaging, Remote Config, Crashlytics) |
| **Networking** | **Ktor Client (OkHttp)** |
| **Architecture** | **MVVM** + Clean Architecture + Hilt DI |
| **Charts** | **Vico Charts** |
| **Identity** | **Android Credential Manager** |
| **DevOps & CI/CD** | **GitHub Actions**, **Fastlane**, **Firebase App Distribution**, **Google Play Publishing**, **Python** |
| **Testing** | **JUnit** & **Jetpack Compose UI Tests** |

---

## ⚖️ License

Copyright © 2026 **Darius Epure (Darius DevWorks)**

This project is licensed under the **GNU General Public License v3**.  
You are free to use, modify, and distribute this software under the terms of the GPL v3, ensuring that all derivative works remain open source under the same license.

---
*Developed by Darius DevWorks - Empowering drivers with data-driven vehicle maintenance.*
