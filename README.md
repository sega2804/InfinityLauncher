# Sync2app Launcher (`LauncherSync`)

A modern, high-performance Android AOSP / TV & Tablet Launcher built entirely with **Jetpack Compose**. Designed specifically for custom AOSP builds, Android TV boxes, digital signage, kiosk systems, and smart display devices that require reliable auto-boot capabilities and a clean, lightning-fast TV-friendly home screen experience.

---

## 🌟 Key Features

- **📺 TV D-pad & Remote Control Navigation**: Fully optimized for Android TV and remote controls with focus states, scale animations (`1.1x` zoom on focus), and smooth D-pad traversal.
- **🚀 Startup Auto-Boot (`BootReceiver`)**: Automatically launches a designated user or system app upon device boot (`ACTION_BOOT_COMPLETED`, `QUICKBOOT_POWERON`) with an adjustable delay.
- **⭐ Spotlight Top Shelf Banner**: Prominently highlights featured applications at the top of the screen for quick access.
- **🔍 Dynamic App Discovery (`AppRepository`)**: Automatically scans and queries all installed launcher applications (`CATEGORY_LAUNCHER`), sorting them alphabetically and retrieving high-resolution app icons.
- **👆 Interactive Configuration**: Long-press any app card to instantly set or clear it as the startup auto-boot application.
- **🏠 System Home Replacement**: Registered as the primary home launcher (`android.intent.category.HOME` & `android.intent.category.DEFAULT`), allowing it to serve as the default system launcher.
- **🎨 Modern Material UI & Dark Theme**: Crafted with Jetpack Compose, Material 3 principles, and an immersive dark gradient background.

---

## 🏗️ Project Architecture & Tech Stack

- **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose) & Material 3
- **Architecture Pattern**: MVVM (Model-View-ViewModel) with Kotlin `StateFlow` and Coroutines
- **Image Loading**: [Coil](https://coil-kt.github.io/coil/) for efficient asynchronous app icon loading
- **System Integration**:
  - `BroadcastReceiver` for handling boot completion intents (`BOOT_COMPLETED`, `QUICKBOOT_POWERON`)
  - `PackageManager` queries for fetching launchable apps
  - `SharedPreferences` for persistent auto-boot target storage

---

## 📂 Project Structure

```tree
Sync2appLauncher/
├── app/
│   ├── build.gradle.kts                # App-level Gradle build configuration
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml     # Launcher intent filters, boot receiver, overlay permissions
│           ├── java/com/crypticsamsara/sync2applauncher/
│           │   ├── MainActivity.kt     # Entry point, edge-to-edge, overlay permission handler
│           │   ├── BootReceiver.kt     # Handles BOOT_COMPLETED intent and auto-launches target app
│           │   ├── data/
│           │   │   └── AppRepository.kt# Queries installed launcher apps via PackageManager
│           │   └── ui/
│           │       ├── LauncherScreen.kt # Compose UI (Header, Spotlight banner, App Grid, Dialogs)
│           │       ├── LauncherViewModel.kt # ViewModel managing app state, search, and preferences
│           │       └── theme/          # Color, Type, and Theme definitions
│           └── res/                    # Drawables, mipmaps, strings, and backup rules
├── build.gradle.kts                    # Root Gradle build configuration
├── settings.gradle.kts                 # Project settings & repositories
└── README.md                           # Project documentation
```

---

## ⚙️ Configuration & Setup

### Prerequisites
- Android Studio Koala / Ladybug or newer
- Android SDK 34+ (compileSdk / targetSdk)
- JDK 17+

### Building and Running
1. Clone the repository:
   ```bash
   git clone https://github.com/sega2804/LauncherSync.git
   ```
2. Open the project in Android Studio.
3. Sync project with Gradle files.
4. Build and run on an Android device, tablet, or Android TV emulator/box.

---

## 📄 License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.
