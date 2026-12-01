# Liquid Glass Launcher v3 (robust starter)

A native Android launcher project with an iOS-inspired glass visual design.

## Build the APK
1. Extract the ZIP.
2. Open this folder in Android Studio.
3. Install Android SDK Platform 35 if Android Studio asks.
4. Sync Gradle.
5. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
6. Install `app/build/outputs/apk/debug/app-debug.apk`.
7. Press Home and select Liquid Glass Launcher.

## Implemented
- Native HOME activity.
- Liquid-glass-inspired gradients, translucent surfaces, borders and rounded dock.
- Date and clock.
- Installed-app grid and App Library search.
- Launcher-local recent-app list.
- Notification center backed by NotificationListenerService (user must grant access in Android Settings).
- Dynamic-Island-inspired visual pill on launcher home.
- Demo lock-screen activity with swipe-up-to-dismiss.
- Fade transition when launching apps.
- Defensive handling for missing apps and unavailable settings screens.

## Important limitations
- This is not a system replacement. A regular third-party launcher cannot replace Android's secure lock screen, privileged system Recents, or Apple's system-wide SpringBoard animations.
- The lock screen included here is a demo screen only; Android PIN/password/biometrics remain controlled by the OS.
- The island is currently a launcher-only visual pill, not a global overlay above other apps.
- The recent list tracks apps launched from this launcher, not all Android system tasks.
- Notification access is optional and must be explicitly enabled by the user.
- Live weather, true battery widgets, fully interactive Control Center, draggable folders, app icon editing, and full system-wide Dynamic Island behavior are not included yet.

## Build verification
The project source is arranged for Android Gradle Plugin 8.6.1, Gradle 8.x, JDK 17, compileSdk 35. The APK must still be built and tested in Android Studio on a real device. No one can honestly guarantee zero runtime errors across all OEM firmware without testing on the target phone.
