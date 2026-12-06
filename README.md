# FairPlay — Android

Kotlin and Jetpack Compose app for the FairPlay API. Reducers are pure functions; effects perform
the I/O and return actions (see `core/store` and `features/`).

- Application id: `com.iturrizaga.fairplay`
- `minSdk` 24, `compileSdk` 36, `targetSdk` 35
- Requires JDK 17 for Gradle. JDK 25 does not work with the Gradle wrapper version here.
- Android SDK at `ANDROID_HOME` (or `sdk.dir` in `local.properties`, which is not committed)

## Run

Open the project in Android Studio and run the `app` configuration. Debug builds call the local API
(`http://10.0.2.2:8000/api/v1`, the host machine from the emulator).

To target another environment from the command line:

```bash
./gradlew installDebug -Pfairplay.env=dev      # dev API
./gradlew installDebug -Pfairplay.env=prod     # production API
```

## API URLs

The base URL for each environment is a `BuildConfig` field set in `app/build.gradle.kts`
(`API_BASE_URL_LOCAL`, `API_BASE_URL_DEV`, `API_BASE_URL_PROD`). Override one per build:

```bash
./gradlew assembleDebug -Pfairplay.api.dev=https://example.test/api/v1
```

Release builds always use `FAIRPLAY_ENV=prod`.

## Test and build

```bash
./gradlew testDebugUnitTest     # unit tests (reducers, effects, configuration)
./gradlew assembleRelease       # release build, as CI runs it
```

The instrumentation test is still the Android Studio template.

## Release

See [../docs/RELEASE_CHECKLIST.md](../docs/RELEASE_CHECKLIST.md). Signing is not configured in the
repository yet (blocker B5). Bump `versionName` and `versionCode` for each upload.
