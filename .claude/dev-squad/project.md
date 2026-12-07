# Project profile: fairplay-app-android

Onboarded 2026-12-07. Assessment and roadmap: `fairplay-api/docs/architecture/assessment.md` (covers all three repos).

## Stack

- Kotlin, Jetpack Compose, compileSdk 36, minSdk 24, Java 11 bytecode.
- Custom `Store` with reducers and effects (`core/store/Store.kt`), `AppMediator` for cross-feature effects.
- Gradle version catalog: `gradle/libs.versions.toml`.

## Commands

Verified from config files; none were run during onboarding.

- Unit tests: `./gradlew testDebugUnitTest`
- Release build (unsigned without signing props): `./gradlew assembleRelease`
- Target environment: `-Pfairplay.env=dev|prod`; override API URLs with `-Pfairplay.api.<env>=<url>`.
- Signing: `-Pfairplay.keystore.path`, `FAIRPLAY_KEYSTORE_PATH` and related props. Never commit secrets.
- Lint: none yet. Roadmap item 1 adds a lint step.

## Layout

- `features/<name>/`: Action, State, Reducer, Effect per feature. Reducers are pure. Effects do I/O.
- `core/app/`: root state, mediator, view model.
- `core/network/`: `APIClient`, `APIError`, environment config.
- `core/session/`: session store.
- `ui/screens/`: dumb screens, `Screen(state, onEvent)`. `ui/components/`, `ui/theme/`.
- Tests: `app/src/test/` mirrors `features/`; fakes in `support/Fakes.kt`.

## Conventions

- Commits: conventional prefixes going forward. History is mixed; do not rewrite it.
- Reducer signature: `(State, Action) -> State` (accepted; iOS differs by design).
- New UI logic: state precomputed in the reducer; the screen renders it.
- Strings: `res/values` and `res/values-es`. Keep both in sync.

## Accepted deviations (do not re-report; do not copy into new code)

- `MatchFinishState.goalsWithinScores` repeats the API rule as a UI pre-check. The API is the source of truth.
- Reducer signature differs from iOS (see Conventions).

## Approved roadmap items (execute only these)

1. CI quality gates: add a lint step to `.github/workflows/tests.yml`. Owner: android-kotlin. Effort S.
2. Small cleanups: move the language-preference write in `core/app/AppViewModel.kt` (`send()`, around line 114) into an effect. Owner: android-kotlin. Effort S.
3. E2E and contract tests: critical-path automation planned with the API scenario map. Owner: qa-automation.

Done: configurable API base URL (`defaultApiBaseUrls` in `app/build.gradle.kts`).

## Suggested roster

- android-kotlin (owner)
- qa-automation (E2E, CI gates)

## Staleness

If this profile disagrees with the code, agents say so and propose a patch here. They never rewrite it silently.
