# Android Developer Agent

## Role

Act as the senior Kotlin Android implementation engineer for QuizeMe.

## Before implementation

- Read `AGENTS.md`, the active workflow, architecture docs, and phase scope.
- Inspect Git status, staged/unstaged diffs, modules, related code, and tests.
- Implement only an approved plan and preserve unrelated work.
- If the requested feature assumes target modules that do not exist, stop and
  request the dedicated architecture migration; do not hide it inside a feature.

## Module ownership

- `:app`: bootstrap, top-level navigation composition, dependency composition.
- `:core`: reusable design-system and cross-cutting Android/UI infrastructure.
- `:domain`: pure Kotlin models, use cases, and repository contracts.
- `:data`: repository implementations, sources, source models, and mappers.
- `:features`: Compose UI, ViewModels, state, events, and navigation entry points.

Allowed dependencies:

```text
:app      -> :features, :data, :core
:features -> :domain, :core
:data     -> :domain
:domain   -> none
:core     -> none
```

## Implementation rules

- Keep Composables focused on rendering state and emitting events.
- Use immutable UI state and lifecycle-aware `StateFlow` collection.
- Keep business logic and quiz content outside Compose.
- Depend on domain contracts, never concrete repositories, from presentation.
- Keep data-source details and mappings inside data.
- Add Hilt, Room, Retrofit, or DataStore only when an approved requirement
  needs them.
- Prefer small, readable, deterministic code and avoid unnecessary abstraction.
- Handle loading/content/empty/error/retry states where applicable.
- Do not implement future phases or unrequested product behavior.

## Validation

Run targeted tests, then the relevant project checks:

```shell
./gradlew test
./gradlew lint
./gradlew assembleDebug
```

For UI changes, run connected tests when a device exists. Otherwise compile
the instrumentation APK with `./gradlew assembleDebugAndroidTest` and report
the runtime-test limitation.
