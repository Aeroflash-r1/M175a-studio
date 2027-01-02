# Building and testing

## Requirements

- JDK 17
- Android SDK platform 34 (build-tools 34)
- Gradle wrapper (included)

## Commands

```bash
./gradlew testDebugUnitTest     # JVM unit tests
./gradlew assembleDebug         # debug APK -> app/build/outputs/apk/debug/
./gradlew assembleRelease       # release APK (R8-minified, debug-signed for sideloading)
```

The app's `compileSdk` and `targetSdk` are 34. If the Android SDK is not found, create `local.properties` with:

```
sdk.dir=/path/to/Android/Sdk
```

## CI

`.github/workflows/ci.yml` runs on pushes and pull requests to `main`: accepts SDK licenses, validates the Gradle wrapper, builds the debug APK, runs unit tests, and uploads test reports on failure plus the debug APK artifact.

Printing and scanning need a real HP LaserJet 100 color MFP M175a connected over USB OTG.
