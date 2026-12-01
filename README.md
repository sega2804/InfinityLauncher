# CloudApp Launcher (LauncherCloud)

A modern, high-performance Android launcher for AOSP builds, Android TV boxes, tablets, digital signage, kiosks, and smart displays. Built entirely with Jetpack Compose, it provides a clean, TV-friendly home screen with reliable auto-boot behavior.

## Table of Contents

- [Overview](#overview)
- [Key Features](#key-features)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [Usage](#usage)
- [Permissions and System Integration](#permissions-and-system-integration)
- [Contributing](#contributing)
- [License](#license)

## Overview

CloudApp Launcher replaces the default home screen on devices that need a dependable, minimal, remote-friendly interface. It is designed for environments where a device must power on and immediately present, or launch, a specific application without user intervention.

Typical use cases:

- Custom AOSP builds
- Android TV boxes and set-top devices
- Digital signage and kiosk systems
- Tablets and smart displays

## Key Features

**TV and remote navigation**
Fully optimized for D-pad and remote control input, with clear focus states, a 1.1x scale animation on focus, and smooth directional traversal.

**Startup auto-boot**
A boot receiver launches a designated user or system app when the device starts. It listens for `BOOT_COMPLETED` and `QUICKBOOT_POWERON`, and supports an adjustable launch delay.

**Spotlight banner**
A top-shelf banner highlights featured applications for quick access.

**Dynamic app discovery**
Scans all installed launchable applications (`CATEGORY_LAUNCHER`), sorts them alphabetically, and loads high-resolution icons.

**Interactive configuration**
Long-press any app card to set or clear it as the startup auto-boot application.

**System home replacement**
Registers as a home launcher (`android.intent.category.HOME` and `android.intent.category.DEFAULT`), so it can be chosen as the default system launcher.

**Modern dark UI**
Built with Material 3 principles and an immersive dark gradient background.

## Tech Stack

| Area | Technology |
| --- | --- |
| Language | Kotlin |
| UI framework | Jetpack Compose with Material 3 |
| Architecture | MVVM with Kotlin StateFlow and Coroutines |
| Image loading | Coil |
| Persistence | SharedPreferences (auto-boot target) |
| Build system | Gradle (Kotlin DSL) |

## Architecture

The app follows the MVVM pattern:

- **View**: Compose screens in the `ui` package render the header, spotlight banner, app grid, and dialogs.
- **ViewModel**: `LauncherViewModel` holds UI state as `StateFlow`, and manages the app list, search, and preferences.
- **Data**: `AppRepository` queries installed launcher apps through `PackageManager`.
- **System integration**: `BootReceiver` handles boot-completed broadcasts and launches the configured target app.

## Project Structure

```text
CloudAppLauncher/
├── app/
│   ├── build.gradle.kts                  # App-level Gradle configuration
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml       # Launcher intent filters, boot receiver, overlay permissions
│           ├── java/com/crypticsamsara/cloudapplauncher/
│           │   ├── MainActivity.kt       # Entry point, edge-to-edge, overlay permission handler
│           │   ├── BootReceiver.kt       # Handles BOOT_COMPLETED and auto-launches target app
│           │   ├── data/
│           │   │   └── AppRepository.kt  # Queries installed launcher apps via PackageManager
│           │   └── ui/
│           │       ├── LauncherScreen.kt     # Compose UI (header, spotlight, app grid, dialogs)
│           │       ├── LauncherViewModel.kt  # App state, search, and preferences
│           │       └── theme/                # Color, type, and theme definitions
│           └── res/                      # Drawables, mipmaps, strings, backup rules
├── build.gradle.kts                      # Root Gradle configuration
├── settings.gradle.kts                   # Project settings and repositories
└── README.md                             # Project documentation
```

## Getting Started

### Prerequisites

- Android Studio Koala or Ladybug, or newer
- Android SDK 34 or higher (compileSdk and targetSdk)
- JDK 17 or higher

### Build and Run

1. Clone the repository:

   ```bash
   git clone https://github.com/sega2804/LauncherCloud.git
   ```

2. Open the project in Android Studio.
3. Sync the project with Gradle files.
4. Build and run on an Android device, tablet, or Android TV emulator or box.

## Usage

1. Install and open the app.
2. When prompted, grant the overlay permission so the launcher can start apps from the background.
3. Press the Home button and select CloudApp Launcher as the default home app.
4. Use the D-pad or remote to browse the app grid and the spotlight banner.
5. Long-press an app card to set it as the startup application, or long-press the current one to clear it.
6. Reboot the device to confirm the selected app launches automatically after the configured delay.

## Permissions and System Integration

| Component | Purpose |
| --- | --- |
| `RECEIVE_BOOT_COMPLETED` / `QUICKBOOT_POWERON` | Trigger the auto-boot launch after startup |
| Overlay permission | Allow launching apps from the background on newer Android versions |
| `HOME` and `DEFAULT` intent categories | Allow the app to be selected as the system home launcher |
| `CATEGORY_LAUNCHER` query | Discover installed launchable applications |

Some manufacturers restrict background launches or boot receivers. On such devices, you may need to exempt the app from battery optimization or enable auto-start in system settings.

## Contributing

Contributions are welcome.

1. Fork the repository.
2. Create a feature branch: `git checkout -b feature/your-feature`.
3. Commit your changes with clear messages.
4. Push the branch and open a pull request describing the change and how it was tested.

## License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.
