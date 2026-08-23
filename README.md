# VibeCheck

VibeCheck is a playful Android personality-quiz app built with Kotlin, Jetpack
Compose, Material 3, Clean Architecture, and MVVM.

## Current status

Phase 1 — App Shell + Design System is implemented:

- Thin `MainActivity` and a single `VibeCheckApp` composition root
- Home, Explore, and Profile top-level destinations
- State-preserving Material 3 bottom navigation
- Reusable light/dark/system theme, colors, typography, shapes, and spacing
- Reusable buttons, dialog convention, and loading/error/empty states
- Polished Home UI backed only by presentation preview content
- Navigation contracts prepared for later quiz and account-adjacent screens

Explore and Profile intentionally contain polished placeholders. Quiz catalog
data, gameplay, scoring, results, persistence, search, history, favorites,
authentication, backend services, and sharing are deferred to later phases.

## Modules

```text
:app      application entry point, scaffold, and navigation
:core     reusable design system and UI infrastructure
:features presentation screens, UI state, and ViewModels
:domain   framework-independent models and repository contracts
:data     repository implementations and data sources
```

Dependency direction is enforced by Gradle module dependencies. Domain remains
free of Android and Compose.

## Validation

```shell
./gradlew test
./gradlew lint
./gradlew assembleDebug
./gradlew assembleDebugAndroidTest
```

Run `./gradlew connectedDebugAndroidTest` when an emulator or device is
available.
