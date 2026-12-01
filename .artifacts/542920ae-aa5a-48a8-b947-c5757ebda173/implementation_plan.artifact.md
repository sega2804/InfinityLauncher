# AOSP Box Startup & Launcher Feature Merge Plan

This plan outlines the integration of AOSP Box automated startup booter and enhanced home launcher features into `Sync2appLauncher`, based on `@AOSP_Box_Startup_and_Launcher_Guide.md`.

## User Review Required

> [!IMPORTANT]
> - **Auto-Boot Feature**: Adds `BootReceiver` to automatically launch a configured target application upon system boot/wake.
> - **System Overlay Permission**: Requests `SYSTEM_ALERT_WINDOW` permission on Android 10+ to enable background app launching from boot receivers.
> - **Home Launcher Safety**: Prevents the Back button from exiting the custom launcher home screen.
> - **Auto-Boot Configuration**: Allows users to select any installed app as the designated "Startup Auto-Boot App" directly from the launcher UI.

## Open Questions

- None. The requirements are fully detailed in the AOSP Box Startup & Launcher Guide.

## Proposed Changes

### Component: AOSP Box Startup & Launcher Integration

#### [NEW] [BootReceiver.kt](file:///C:/Users/EDEHO LAPTOP/AndroidStudioProjects/Sync2appLauncher/app/src/main/java/com/crypticsamsara/sync2applauncher/BootReceiver.kt)
- Listens for `ACTION_BOOT_COMPLETED`, `QUICKBOOT_POWERON`, and `com.htc.intent.action.QUICKBOOT_POWERON`.
- Reads configured auto-start package name and delay from `BoxLauncherPrefs` SharedPreferences.
- Launches the target app after the configured delay.

#### [MODIFY] [AndroidManifest.xml](file:///C:/Users/EDEHO LAPTOP/AndroidStudioProjects/Sync2appLauncher/app/src/main/AndroidManifest.xml)
- Add `RECEIVE_BOOT_COMPLETED` and `SYSTEM_ALERT_WINDOW` permissions.
- Register `BootReceiver` with priority `999` and exported receivers.

#### [MODIFY] [MainActivity.kt](file:///C:/Users/EDEHO LAPTOP/AndroidStudioProjects/Sync2appLauncher/app/src/main/java/com/crypticsamsara/sync2applauncher/MainActivity.kt)
- Add overlay permission check (`Settings.canDrawOverlays`).
- Handle Back button suppression on home screen (`onBackPressedDispatcher` / `onBackPressed`).

#### [MODIFY] [LauncherViewModel.kt](file:///C:/Users/EDEHO LAPTOP/AndroidStudioProjects/Sync2appLauncher/app/src/main/java/com/crypticsamsara/sync2applauncher/ui/LauncherViewModel.kt)
- Manage `BoxLauncherPrefs` for auto-start package selection and delay.
- Expose current auto-boot app state to UI.

#### [MODIFY] [LauncherScreen.kt](file:///C:/Users/EDEHO LAPTOP/AndroidStudioProjects/Sync2appLauncher/app/src/main/java/com/crypticsamsara/sync2applauncher/ui/LauncherScreen.kt)
- Add UI indicator for the current auto-boot app.
- Provide a context menu or action on app cards to set/clear an app as the Startup Auto-Boot App.

## Verification Plan

### Automated Tests
- Gradle build verification (`app:assembleDebug`).

### Manual Verification
- Deploy APK to an Android TV / AOSP box / emulator.
- Test setting an app as the Startup Auto-Boot App.
- Verify boot broadcast handling and launcher home behavior.
