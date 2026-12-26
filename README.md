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

See [the release checklist](https://github.com/diturrizagac/fairplay-api/blob/main/docs/release/RELEASE_CHECKLIST.md). Bump `versionName` and `versionCode` for each upload.

### Signing the release build

The upload keystore is never stored in the repository. `assembleRelease` signs the APK only when all four
values are set, either as Gradle properties or as environment variables:

| Gradle property | Environment variable | Value |
|---|---|---|
| `fairplay.keystore.path` | `FAIRPLAY_KEYSTORE_PATH` | Path to the `.jks` keystore file |
| `fairplay.keystore.password` | `FAIRPLAY_KEYSTORE_PASSWORD` | Keystore password |
| `fairplay.key.alias` | `FAIRPLAY_KEY_ALIAS` | Key alias inside the keystore |
| `fairplay.key.password` | `FAIRPLAY_KEY_PASSWORD` | Key password |

```bash
./gradlew bundleRelease \
  -Pfairplay.keystore.path=/secure/path/fairplay-upload.jks \
  -Pfairplay.keystore.password=... \
  -Pfairplay.key.alias=fairplay-upload \
  -Pfairplay.key.password=...
```

If any value is missing, the release build stays unsigned (`app-release-unsigned.apk`). CI runs
`assembleRelease` without these secrets, so it still succeeds. Keep the keystore and its passwords in a
password manager or the CI secret store; `*.jks` and `*.keystore` are ignored by git.

### Local checks

Run `scripts/check.sh fast` for unit and UI tests or `scripts/check.sh full` for contract comparison, unit and UI tests, and debug and release builds. Use `scripts/check.sh full --record` to fetch the API contract and record the result on the current GitHub commit. Set `FAIRPLAY_API_REPO` to override the API checkout location. Run `scripts/sync-contract.sh` to update the contract examples from the API’s `origin/develop`.
