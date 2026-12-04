# InfinityLauncher

A minimal, dark home-screen launcher for Android TV and Android TV boxes. It replaces the stock launcher with a black and obsidian interface, thin graphite icons, and a single bright ash focus ring that stays readable from across the room. It is built for D-pad control.

## Screens

| Screen | Purpose |
|---|---|
| Startup splash | Wordmark, ring and progress bar while the launcher loads |
| Home | Clock and date, status icons, a row of favorite apps, and Search / Inputs / Settings shortcuts |
| All apps | Filterable grid of every installed app (All, Video, Music, Games, Tools) |
| Settings | Network, Display, Sound, Apps, Theme and About, with a theme picker (Obsidian, Graphite, Ash) |

## Features

- Built for the remote: every screen is fully navigable with the D-pad, OK and Back.
- Lists installed apps that declare a leanback or standard launcher entry.
- Three themes: Obsidian (pure black), Graphite and Ash.
- Registers as a real Home app, so it can be set as the default launcher.
- No touch input required.

## Design system

**Typeface:** [Space Grotesk](https://fonts.google.com/specimen/Space+Grotesk) (SIL Open Font License), weights 400, 500 and 600. Bundle the TTFs in `res/font/`.

**Color tokens (Obsidian theme):**

| Token | Value | Used for |
|---|---|---|
| `background` | `#05060A` | Screen background |
| `surface` | `#0E1118` | Cards, panels, pills |
| `surfaceFocused` | `#151821` | Focused card fill |
| `outline` | `#232838` | Card and panel edges |
| `iconDefault` | `#6A7080` | Unfocused icons |
| `accent` | `#A9AEBB` | Secondary highlights (for example AM/PM) |
| `focusRing` | `#F5F6FA` | Focus border, glow and focused icon |
| `textPrimary` | `#F2F5FF` | Titles, clock, focused labels |
| `textSecondary` | `#8A92A8` | Labels, descriptions |

**Icons:** thin line icons, 2 dp stroke, square line ends and mitered corners to match the typeface.

**Layout:** 1920x1080 dp canvas, 82 dp left and right margins, 72 dp top margin, and a minimum text size of 22 sp.

### Focus behavior

| Screen | Rules |
|---|---|
| Home | Left and Right move along the apps row, and Live TV is focused on launch. Down goes to the nearest shortcut pill, and Up goes to the status icons, landing on Wi-Fi. |
| All apps | Down from the filter chips enters the grid. The grid moves in two dimensions and stops at the edges. Up from the top row returns to the active chip. |
| Settings | Up and Down move through the menu, and the right panel updates as focus lands. Right enters the panel, OK applies the focused theme, and Left returns to the menu. |
| Global | OK opens or selects. Back goes up one level and does nothing on Home. The Home button returns to Home. Focus never wraps or disappears, and each row remembers its last item. |

## Requirements

| Requirement | Version |
|---|---|
| Android Studio | Latest stable (Koala or newer recommended) |
| JDK | 17 |
| Android Gradle Plugin | 8.x |
| `minSdk` | 24 |
| `targetSdk` / `compileSdk` | 34 |
| Language / UI toolkit | Kotlin, Jetpack Compose |

## Getting started

```bash
git clone https://github.com/sega2804/InfinityLauncher.git
cd InfinityLauncher
./gradlew assembleDebug
```

Open the project in Android Studio and let Gradle sync, then run the `app` configuration on a TV emulator or device.

### Run on an emulator

1. In Device Manager, create a device from the **Television** category (for example Android TV 1080p).
2. Pick a system image at API 30 or higher.
3. Run the app. When Android asks which Home app to use, choose InfinityLauncher.

### Run on a real TV or box

1. On the device, open Settings, About and tap **Build** seven times to enable Developer options.
2. Turn on **USB debugging** (or **Network debugging** for Wi-Fi).
3. Connect and install:

```bash
adb connect <device-ip>:5555
./gradlew installDebug
```

### Set as the default launcher

Press the Home button and choose InfinityLauncher when prompted. On some devices you can also use:

```bash
adb shell cmd package set-home-activity com.crypticsamsara.cloudapplauncher/.MainActivity
```

To go back to the stock launcher, clear the default under Settings, Apps, Default apps (the path varies by device) or uninstall the app.

## Android manifest essentials

A launcher for TV needs these declarations. Check that your `AndroidManifest.xml` includes them.

```xml
<uses-feature android:name="android.software.leanback" android:required="false" />
<uses-feature android:name="android.hardware.touchscreen" android:required="false" />

<!-- Needed to list installed apps on Android 11+ -->
<queries>
    <intent>
        <action android:name="android.intent.action.MAIN" />
        <category android:name="android.intent.category.LAUNCHER" />
    </intent>
</queries>

<application
    android:icon="@mipmap/ic_launcher"
    android:label="@string/app_name">

    <activity
        android:name=".MainActivity"
        android:exported="true"
        android:launchMode="singleTask">
        <intent-filter>
            <action android:name="android.intent.action.MAIN" />
            <category android:name="android.intent.category.HOME" />
            <category android:name="android.intent.category.DEFAULT" />
            <category android:name="android.intent.category.LAUNCHER" />
        </intent-filter>
    </activity>
</application>
```

## Project structure

```
InfinityLauncher/
├── app/
│   ├── src/main/
│   │   ├── java/com/crypticsamsara/cloudapplauncher/
│   │   │   ├── MainActivity.kt
│   │   │   ├── BootReceiver.kt
│   │   │   ├── data/
│   │   │   │   └── AppRepository.kt
│   │   │   └── ui/
│   │   │       ├── LauncherScreen.kt
│   │   │       ├── LauncherViewModel.kt
│   │   │       └── theme/
│   │   ├── res/
│   │   │   ├── drawable/
│   │   │   └── values/
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── build.gradle.kts
└── settings.gradle.kts
```

## Testing

- Use the emulator's **Extended controls, Virtual sensors, D-pad** or a keyboard (arrow keys, Enter, Esc) to walk every focus path listed above.
- Check the layout at 1080p and 4K, and with Android's font and display size settings changed.
- Check that focus is never lost after returning from an app or from the Settings screen.

## Contributing

1. Fork the repo and create a branch: `git checkout -b feature/my-change`.
2. Keep changes focused, and test with the D-pad only.
3. Open a pull request with screenshots for any UI change.

## License

Space Grotesk is licensed under the SIL Open Font License 1.1.
