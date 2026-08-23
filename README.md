# VibeCheck

VibeCheck is a playful Android personality-quiz app built with Kotlin, Jetpack
Compose, Material 3, Clean Architecture, and MVVM.

## Current status

Phase 3 — Generic Quiz Player is implemented:

- Offline JSON content in `data/src/main/assets/quizzes/quizzes.json`
- 12 quizzes, 6 categories, and 60 questions
- Strict parsing, content validation, DTO-to-domain mapping, and typed errors
- Domain repository contracts and focused catalog/detail/filter/search use cases
- Real catalog content on Home
- Searchable and category-filterable Explore catalog
- Generic Quiz Detail reached through stable `quiz/{quizId}` navigation
- Generic Quiz Player reached through stable `quiz/{quizId}/play` navigation
- Immutable in-memory `QuizSession` with answers keyed by question ID
- Answer selection, change, Next, Previous, restored answers, and deterministic order
- Question progress, accessible selectable answer cards, and subtle transitions
- Quit confirmation for top and system back actions
- Completion payload containing ordered selections only, ready for Phase 4
- Session state survives normal configuration changes through its ViewModel
- Loading, empty, error, retry, and invalid-ID handling

Scoring, personality/results, session persistence, sharing, backend, and
authentication are intentionally deferred.

## Architecture

```text
JSON asset → LocalDataSource → Repository → UseCase → ViewModel → UiState → Compose
```

```text
QuizDetail → QuizPlayerViewModel → QuizSession → UserAnswer → QuizCompleted
```

```text
:app      -> :features, :data, :core
:features -> :domain, :core
:data     -> :domain
:domain   -> no project modules
:core     -> no project modules
```

Domain has no Android, Compose, resource, JSON DTO, or persistence dependency.
See `docs/architecture/architecture.md`, `docs/content.md`, and
`docs/quiz-flow.md` for details.

## Local catalog

Categories: Personality, Love, Developer, Survival, Money, and Funny. Search is
local, trimmed, case-insensitive, and matches title, description, and tags.
Adding a quiz in an existing category requires a JSON change only.

## Quiz playback

Start Quiz passes only the quiz ID. The player loads the existing `QuizDetail`,
starts one in-memory session, and preserves selections by stable question ID.
Next requires an answer, Previous restores the prior selection, and Finish emits
`QuizCompleted` without calculating a score or result. Incomplete attempts are
discarded after quit and are not restored after process death in Phase 3.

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
