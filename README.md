# VibeCheck

VibeCheck is a playful Android personality-quiz app built with Kotlin, Jetpack
Compose, Material 3, Clean Architecture, and MVVM.

## Current status

Phase 2 — Quiz Catalog + Quiz Content Model is implemented:

- Offline JSON content in `data/src/main/assets/quizzes/quizzes.json`
- 12 quizzes, 6 categories, and 60 questions
- Strict parsing, content validation, DTO-to-domain mapping, and typed errors
- Domain repository contracts and focused catalog/detail/filter/search use cases
- Real catalog content on Home
- Searchable and category-filterable Explore catalog
- Generic Quiz Detail reached through stable `quiz/{quizId}` navigation
- Loading, empty, error, retry, and invalid-ID handling

Quiz Player, answer selection, scoring, personality/results, persistence,
sharing, backend, and authentication are intentionally deferred.

## Architecture

```text
JSON asset → LocalDataSource → Repository → UseCase → ViewModel → UiState → Compose
```

```text
:app      -> :features, :data, :core
:features -> :domain, :core
:data     -> :domain
:domain   -> no project modules
:core     -> no project modules
```

Domain has no Android, Compose, resource, JSON DTO, or persistence dependency.
See `docs/architecture/architecture.md` and `docs/content.md` for details.

## Local catalog

Categories: Personality, Love, Developer, Survival, Money, and Funny. Search is
local, trimmed, case-insensitive, and matches title, description, and tags.
Adding a quiz in an existing category requires a JSON change only.

## Validation

```shell
./gradlew :domain:test
./gradlew :data:testDebugUnitTest
./gradlew :features:testDebugUnitTest
./gradlew test
./gradlew lint
./gradlew assembleDebug
./gradlew assembleDebugAndroidTest
```

Run `./gradlew connectedDebugAndroidTest` when an emulator or device is attached.
