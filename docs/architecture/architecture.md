# Architecture

## Approach

The app uses Kotlin, Jetpack Compose, Material 3, Clean Architecture, and MVVM.
Phase 0 established physical Gradle boundaries, Phase 1 added the application
shell, Phase 2 added a local-first quiz content pipeline, Phase 3 added a
generic in-memory Quiz Player, and Phase 4 adds pure scoring and result engines
without changing dependency direction.

```text
Android composition root
  ├── presentation ──depends on──→ domain
  └── data ──────────implements──→ domain contracts

domain ──depends on──→ Kotlin and kotlinx.coroutines only
```

This realizes the product's presentation/domain/data flow without making the
domain layer depend on data implementations. Dependency inversion keeps UI
independent of whether content eventually comes from JSON or an API.

## Module dependency graph

```text
:app      -> :features, :data, :core
:features -> :domain, :core
:data     -> :domain
:domain   -> no project modules
:core     -> no project modules
```

- `:app` owns bootstrap, top-level navigation composition, and dependency
  wiring only.
- `:core` owns reusable design-system and cross-cutting Android/UI code.
- `:domain` is pure Kotlin and owns models, repository contracts, and use cases.
- `:data` owns repository implementations, sources, source models, and mappers.
- `:features` owns Compose, ViewModels, UI state/events, and feature navigation.

`:app` owns the manual composition root and supplies data-backed use
cases to feature routes. No DI framework is required for this scope.

The first `:features` module may split by feature later when build scale or
ownership justifies it. `:data` does not depend on the UI-oriented `:core`.

## Module ownership

- `:app`: activity, application composition, and top-level navigation host.
- `:core`: reusable Material 3 design-system primitives.
- `:features`: Composables, UI state, interaction, and ViewModels.
- `:domain`: framework-independent models and repository contracts.
- `:data`: repository implementations and source coordination.

## UI application shell

`MainActivity` only starts `VibeCheckApp`. The root applies `VibeCheckTheme`,
creates one app-level scaffold and snackbar host, and mounts the centralized
Navigation Compose host. Home, Explore, and Profile are top-level destinations;
bottom navigation uses save/restore state and single-top behavior.

Quiz Detail and Quiz Player are registered centrally. Phase 4 renders Result as
the completed state of the player navigation entry, using a separate Result
ViewModel and screen. This keeps the in-memory completion payload out of route
arguments. History, Favorites, Search, and Settings remain reserved.

The `:core` design system owns Material color schemes, typography, shapes,
spacing, semantic success/warning/info colors, buttons, dialog conventions,
and loading/error/empty states. Feature screens consume these primitives and
do not define competing themes.

## Runtime flow

Phase 2 runtime flow is:

```text
JSON asset
  ↓
AssetQuizContentReader
  ↓
JsonQuizLocalDataSource
  ↓
DTO validation and mapping
  ↓
QuizRepositoryImpl
  ↓
Domain use case
  ↓
ViewModel / immutable UiState
  ↓
Generic Compose UI
```

The repository caches only successfully parsed and validated content. Failures
remain retryable and are mapped to typed domain errors; raw parser exceptions
never reach presentation.

Quiz text, questions, options, tags, categories, status, and thumbnail keys are
source data. Home, Explore, and Quiz Detail render generic models, so a new quiz
in an existing category does not require a new Kotlin screen. Presentation maps
domain categories to Android labels and icons without putting UI types in domain.

## Quiz Player flow

Phase 3 reuses the Phase 2 models and repository boundary:

```text
QuizDetail
  ↓ stable quizId navigation
QuizPlayerViewModel
  ↓ GetQuizByIdUseCase
QuizDetail with ordered questions
  ↓
QuizSession
  ↓ select / next / previous / finish
UserAnswer keyed by QuestionId
  ↓
QuizCompleted
```

`QuizSession` is immutable, Android-free, and records only selected option IDs.
It validates the active question and option, blocks unanswered advancement,
preserves prior answers, and emits completion answers in question order. The
ViewModel owns the active session, so normal configuration changes do not lose
progress. A confirmed quit discards the in-memory attempt.

The player deliberately stops at `QuizCompleted`; it never assigns meaning to
answers. Phase 4 consumes that stable payload through the pipeline below.

## Scoring and result flow

```text
QuizCompleted
  ↓ GeneratePersonalityResultUseCase
QuizDetail + QuizScoringConfiguration
  ↓
ScoringEngine
  ↓
ScoringResult / DimensionScore
  ↓
ResultEngine
  ↓
PersonalityResult
  ↓
ResultViewModel / immutable ResultUiState
  ↓
Generic ResultScreen
```

`ScoringEngine` validates questions/options, sums all configured contributions,
and normalizes each arbitrary dimension against its content-defined range.
`ResultEngine` applies profile thresholds and weighted target matching, then
uses priority and stable profile ID for deterministic ties. Neither engine
depends on Android, Compose, JSON, or ViewModel.

The result stays scoped to the Quiz Player navigation back-stack entry in Phase
4. This survives normal configuration changes without serializing a large
result into navigation. Process-death restoration and stable stored result IDs
belong to Phase 5 persistence.

## Boundaries

- Composables contain no session mutation, scoring, result selection,
  persistence, or content.
- Presentation does not import Room, Retrofit, DataStore, or concrete data
  repositories.
- Domain contains no Android or Compose types.
- Data maps source representations into domain models.
- Exceptions become explicit error states; they are never silently swallowed.

## Decisions deferred

Dependency-injection framework, database, HTTP client, result/history
persistence, and sharing remain deferred. Kotlinx Serialization still serves one local JSON
source; Hilt, Room, Retrofit, and DataStore are not requirements.

The physical module migration was completed during Phase 0. Phase 3 reuses the
Phase 2 `QuizDetail`, `Question`, and `Option` models. Process-death restoration
is intentionally deferred; stable IDs and immutable session models leave room
for future SavedState or persistence without changing the player UI.
