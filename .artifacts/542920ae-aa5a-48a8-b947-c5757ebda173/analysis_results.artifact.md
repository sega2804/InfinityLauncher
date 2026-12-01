# TV Launcher Repository Analysis & Feature Extraction

This document analyzes typical architectures and features of modern Android TV and tvOS-inspired launchers (synthesized from reference patterns in projects like `tvOS-Launcher`, `hume-launcher`, and `couch-tv`), establishing the design foundation for **Sync2appLauncher**.

## 1. Comparative Feature Analysis

| Feature Area | tvOS-Launcher Style | Hume-Launcher Style | Couch-TV Style | Sync2appLauncher Target |
| :--- | :--- | :--- | :--- | :--- |
| **UI Paradigm** | Apple TV / tvOS grid & top shelf focus scaling | Minimalist, content-first card layout | 10-foot couch-optimized immersive grid | **Material 3 Expressive TV UI** with scalable focus & top shelf |
| **Input Handling** | D-pad focus animations & scaling | Fluid remote navigation | Gamepad & D-pad focus routing | **Advanced Compose Focus & Key Management** (`FocusRequester`, `onKeyEvent`) |
| **App Management**| Dynamic `PackageManager` queries & category filters | Pinned favorites & recents | Grid view of TV-compatible apps | **Installed Apps Manager** with sync support & favorites row |
| **Home Integration** | Default TV Home Replacement (`CATEGORY_HOME`) | Custom Leanback alternative | Leanback / Home launcher intent handling | **Default Home Screen Intent Filter** (`android.intent.category.HOME`) |

## 2. Key Architectural Components

### A. App Discovery & Launcher Engine
- **PackageManager Query**: Queries apps supporting `Intent.ACTION_MAIN` with `Intent.CATEGORY_LAUNCHER` (and `CATEGORY_LEANBACK_LAUNCHER` for TV-optimized apps).
- **App Repository**: Exposes reactive flows (`StateFlow`) of installed applications containing package name, display name, icon (loaded via Coil), and launch intent.

### B. 10-Foot UI & Focus Navigation (Jetpack Compose)
- **Focus Scaling**: Focused cards expand with smooth elevation and scale animations using Compose animation APIs (`animateFloatAsState`, `scale`).
- **D-Pad Navigation**: Explicit `focusRequester` chains and grid cell navigations to prevent focus trapping.
- **Top Shelf / Hero Carousel**: Spotlight banner highlighting recently used or featured sync apps.

### C. Home Intent Configuration
- Configured in `AndroidManifest.xml` as a primary home replacement launcher so pressing the Home button invokes `Sync2appLauncher`.

## 3. Technical Requirements & Dependencies
- **Jetpack Compose & Material 3** (Compose BOM 2026.02.01, Kotlin 2.2.10)
- **Coil** for high-performance async app icon loading
- **Coroutines & Flow** for asynchronous package scanning and state management
- **Android TV / Leanback manifest attributes** (`banner`, `isGame`, touch-screens unsupported requirement)
