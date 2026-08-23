# Phase 0 — Project Foundation

## Objective

Create a buildable Android foundation for "Bạn Có Thật Sự Biết Mình?" without
implementing future product behavior.

## Included

- Kotlin Android application and Gradle wrapper
- Jetpack Compose and Material 3
- Physical Clean Architecture module boundaries and MVVM state
- Single-destination Navigation Compose host
- Branded light/dark theme
- Content-driven repository seam with an empty implementation
- Local unit and instrumentation-test foundations
- Product, architecture, workflow, and agent documentation

The implementation uses `:app`, `:core`, `:data`, `:domain`, and `:features`
with compile-time dependency boundaries.

## Excluded

- Gameplay, scoring, and result selection
- Quiz content and JSON parsing
- Backend, authentication, analytics, and gamification
- Result-card generation and sharing

## Acceptance criteria

- The app compiles and opens at Home.
- Home is hosted by Navigation Compose.
- The screen supports loading, content, empty, and error state models.
- Domain source files do not import Android or Compose.
- Quiz metadata reaches UI through a repository contract and ViewModel.
- Material 3 light and dark schemes are present.
- Unit tests, lint, and the debug build pass.
- Required root docs, agent descriptions, and workflows exist.
- The implemented module graph is documented and matches Gradle configuration.

## Verification commands

```shell
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew assembleDebug
```

Instrumentation tests require a connected emulator or device and are compiled
during the debug Android-test build.
