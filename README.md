# Bat Shooter (Android)
Native Java 2D offline game. 100 levels, touch controls, sound effects, coins, aim upgrade, saved progress and high score. Landscape layout. Android 6.0+.

## Build on GitHub
1. Create a new repository named bat-shooter.
2. Extract this ZIP and upload all contents to the repository root, including the hidden .github directory. Use GitHub Desktop or git if browser upload omits hidden files.
3. Open Actions > Build Android APK > Run workflow (or use the run triggered by your push).
4. Open the successful run and download Bat-Shooter-APK under Artifacts.
5. Extract the artifact ZIP, transfer app-debug.apk to your Android device and install it. Allow installation from the selected source if prompted.

Local build: Android SDK 35, JDK 17, Gradle 8.9; run `gradle assembleDebug`.
This is a debug APK build project, not a Play Store release. Compilation and device testing were not performed in the authoring environment.
