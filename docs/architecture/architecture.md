# Architecture

## Approach

The app uses Kotlin, Jetpack Compose, Material 3, Clean Architecture, and MVVM.
Phase 0 established physical Gradle boundaries, Phase 1 added the application
shell, Phase 2 added a local-first quiz content pipeline, Phase 3 added a
generic in-memory Quiz Player, Phase 4 added pure scoring and result engines,
and Phase 5 adds Room-backed Result History and Favorites without changing
dependency direction. Phase 6 adds offline Search and Discovery, and Phase 7
adds local result-card generation and native Android sharing. Phase 8 adds
startup coordination, local onboarding preferences, quiz deep links, and
history-backed retention. Phase 9 replaces the monolithic catalog asset with a
versioned, manifest-driven, validated content package while preserving the same boundaries.
Phase 10 adds a pure local recommendation engine, bounded aggregate preference
signals, and discovery sections without changing module dependencies.
Phase 11 adds pure gamification calculators, a transactional Room repository,
deterministic daily challenges, and Progress/Achievement presentation without
changing the module dependency graph.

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

`:app` owns the manual, application-scoped composition root and supplies
data-backed use cases to feature routes. No DI framework is required.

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

Quiz Detail and Quiz Player are registered centrally. A newly generated Result
remains the completed state of the player navigation entry, keeping answers out
of route arguments. Persisted results use `result/{resultId}`. History and
Favorites are registered feature routes. Profile opens the Settings route,
where users can switch the application UI between Vietnamese and English.

The `:core` design system owns Material color schemes, typography, shapes,
spacing, semantic success/warning/info colors, buttons, dialog conventions,
and loading/error/empty states. Feature screens consume these primitives and
do not define competing themes.

## Runtime flow

The Phase 9 content runtime flow is:

```text
content/vi/manifest.json
  ↓
AssetContentReader
  ↓
ManifestContentLoader
  ↓
ContentBundleDto + structured ContentValidator
  ↓
LocalContentDataSource
  ↓
explicit DTO-to-Domain mapping
  ↓
QuizRepositoryImpl
  ↓
Domain use case
  ↓
ViewModel / immutable UiState
  ↓
Generic Compose UI
```

The loader reads categories, profile sets, and every manifest-listed quiz on
`Dispatchers.IO`. The repository caches only successfully parsed, validated,
and mapped content. Failures
remain retryable and are mapped to typed domain errors; raw parser exceptions
never reach presentation.

Quiz text, questions, options, tags, categories, status, and thumbnail keys are
source data. Home, Explore, and Quiz Detail render generic models, so a new quiz
in an existing category does not require a new Kotlin screen. Presentation maps
domain categories to Android labels and icons without putting UI types in domain.

`schemaVersion` gates parser compatibility. `contentVersion` identifies the
editorial release through the Android-free `ContentVersionProvider` contract.
Current assets are authoritative and immutable at runtime. A future remote
source may implement the same data-source/repository boundary only after a
separate phase approves networking, caching, and trust policy.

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

The newly generated result stays scoped to the Quiz Player navigation entry.
Phase 5 saves its immutable snapshot before publishing normal success. A failed
save still renders the generated result with a non-blocking warning.

Phase 11 extends only the new-result path:

```text
QuizCompleted → generate/save result → AwardQuizCompletionRewardUseCase
  → GamificationRepository transaction
  → completion ID + XP + streak + daily state + achievements
  → GamificationRewardResult → Result reward summary
```

Historical Result never invokes the reward use case. The Room completion primary
key makes retry, recreation, and repeated Result loads idempotent. Optional
gamification failures return no reward UI and never replace the generated result.

## Local persistence flow

```text
Presentation
  ↓
Focused use case
  ↓
Domain repository contract
  ↓
Data repository implementation
  ↓
LocalDataSource
  ↓
Room DAO / VibeCheckDatabase
```

`quiz_results` stores one row per completed attempt with a unique result ID,
snapshot display data, completion time, and `scoringVersion`. Historical detail
loads that snapshot by result ID and never reruns scoring or result matching.

`favorite_quizzes` stores stable quiz IDs and creation timestamps. Room is the
favorite source of truth; the offline catalog resolves quiz-card metadata.
Profile counts use database count queries instead of loading all history rows.

## Search and discovery flow

```text
SearchScreen / Home / CategoryQuizScreen
  ↓
Feature ViewModel
  ↓
Search and discovery use cases
  ↓
QuizRepository
  ↓
Cached validated JSON catalog
```

`SearchNormalizer` and `SearchQuizzesUseCase` own accent-insensitive matching,
ranking, filtering, and sorting. Home composes content-driven Featured,
Trending, Popular, New, Categories, and optional Favorites sections. Quiz cards
emit callbacks only; ViewModels update favorites through the existing Room-backed
repository. Search and category routes pass stable IDs to the shared Quiz Detail.

Recent searches follow `ViewModel → UseCase → RecentSearchRepository →
LocalDataSource → Room`. They do not share or log user queries.

Phase 10 extends discovery as follows:

```text
Quiz open / completion / favorite / explicit search
  ↓ focused Domain use case
DiscoveryRepository
  ↓ bounded Preferences DataStore aggregate
GetDiscoveryHomeUseCase
  ↓ catalog + favorites + history + signals
RecommendationEngine
  ↓ deterministic DiscoverySection / Recommendation IDs and reasons
HomeViewModel → localized UiState → Compose
```

The engine is Android-free and contains centralized weights, recency buckets,
completion penalty, diversity, and deterministic exploration. Quiz Detail and
Result use the same engine for related content. Search ordering, deep links,
sharing, Room history, and Room favorites remain independent.

## Boundaries

- Composables contain no session mutation, scoring, result selection,
  persistence, or content.
- Presentation does not import Room, Retrofit, DataStore, or concrete data
  repositories.
- Domain contains no Android or Compose types.
- Data maps source representations into domain models.
- Exceptions become explicit error states; they are never silently swallowed.

## Result sharing flow

```text
Result / Historical Result
  ↓ stable resultId
ShareResult
  ↓ immutable QuizResultHistory snapshot
ShareCardData + ShareTextGenerator
  ↓
ShareCardGenerator abstraction
  ↓ Android 1080 × 1350 PNG renderer
cache/share_images/
  ↓ FileProvider content:// URI
  ├── Share Preview
  ├── Native Android Share Sheet
  └── MediaStore Pictures/VibeCheck
```

The domain share model contains no Bitmap, URI, Context, resource, or Compose
type. Presentation limits the card to the five highest dimension percentages
with stable source-order ties; the underlying result remains unchanged. Newly
generated snapshots that fail Room persistence are retained in a bounded
in-memory fallback so their stable result reference remains shareable during
the current process. Historical sharing always resolves the stored snapshot
and never reruns scoring.

Android generation, FileProvider URI creation, native sharing, and MediaStore
saving are behind presentation-facing abstractions. The generated card uses a
fixed VibeCheck light palette, so its appearance does not change with system
theme; Share Preview itself continues to follow Light, Dark, or System mode.

## Deep-link and startup flow

```text
ACTION_VIEW Intent
  ↓ MainActivity forwards dataString only
StartupViewModel + SavedStateHandle
  ↓ DeepLinkParser
DeepLinkDestination.Quiz
  ↓ onboarding complete?
  ├── no → Onboarding → Preferences DataStore → pending destination
  └── yes
Quiz Detail route (quizId + DEEP_LINK entry point)
  ↓ GetQuizByIdUseCase
Validated local JSON catalog
```

Domain owns the parser, builder, destination, and `QuizEntryPoint` without
Android URI or Intent types. MainActivity contains no catalog lookup or routing
business logic. The startup ViewModel gives the latest accepted link a monotonic
token, retains it in `SavedStateHandle`, and clears it only after Navigation
Compose consumes it. A deep link replaces an already-visible Quiz Detail rather
than stacking duplicate detail destinations.

Preferences DataStore stores only `has_completed_onboarding`. Pending links are
transient SavedState, not permanent tracking data. Home combines existing Room
result history and favorite flows with the local catalog to show up to three
distinct recently played quizzes and useful favorites.

## Application language flow

```text
Profile → Settings → Vietnamese / English
  ↓
AppLocaleManager
  ↓
AppCompatDelegate application locales
  ↓
Activity recreation → localized Compose resources
```

Android/AppCompat is the locale source of truth and persists the app language;
there is no duplicate language preference in DataStore. AGP generates a locale
config containing only `vi` and `en`, with Vietnamese as the unqualified
fallback. Locale-sensitive share copy is created from the current Activity
context instead of being cached in the application-scoped container. Bundled
quiz content remains Vietnamese under `content/vi`; English content requires a
future parallel `content/en` package with the same stable content IDs.

## Decisions deferred

Dependency-injection framework, HTTP client, backend/cloud sync, verified HTTPS
App Links, and authentication remain deferred. Room is the approved result/favorite
database and Preferences DataStore owns the approved onboarding flag.
Kotlinx Serialization serves catalog JSON and internal snapshot columns without
introducing another serializer.

The physical module migration was completed during Phase 0. Phase 3 reuses the
Phase 2 `QuizDetail`, `Question`, and `Option` models. Process-death restoration
remains intentionally in-memory; only successfully completed results are
persisted.
