iOS 26 Style Launcher (Android)

This is an iOS-inspired Android HOME launcher, not Apple iOS. It does not replace Android,
change the operating system, or reproduce Apple's proprietary Control Centre/lock screen.
It provides a glass-style home screen, clock/date, app grid using installed apps, dock,
and quick links to Android system settings.

Compatibility:
- Android 6.0 (API 23) and newer.
- Intended for the M-HORSE 16 Pro Max if it runs Android 6.0+.
- Actual compatibility depends on the exact Android version and device firmware.

Build APK:
1. Upload this whole project folder to a new GitHub repository.
2. Open the Actions tab and run the workflow "Build Android APK".
3. Download app-debug.apk from the workflow's Artifacts section.
4. Transfer the APK to your phone and install it. Android may ask you to allow
   installation from that file manager/browser.
5. Press Home and choose "iOS 26 Style" as the Home app.

To build locally, use Android Studio with JDK 17 and Android SDK 35, then run:
    gradle assembleDebug

The launcher asks for no special permissions and does not collect data.
