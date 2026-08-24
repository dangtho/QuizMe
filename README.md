# VibeCheck

VibeCheck is a playful Android personality-quiz app built with Kotlin, Jetpack
Compose, Material 3, Clean Architecture, and MVVM.

## Current status

Phase 11 — Advanced Gamification + Retention is implemented:

- Local XP rewards tied exactly once to stable result/completion IDs
- Predictable Level progression with visible XP progress and level-up feedback
- Deterministic offline Daily Challenge selected from playable bundled quizzes
- Completion-based current/longest streaks using device-local dates
- Centralized achievements, locked/unlocked badges, progress, and one-time XP rewards
- Home Level/XP/Streak summary and Daily Challenge entry point
- Result reward summary for XP, Daily completion, Level Up, and new achievements
- Progress and Achievements screens with total/unique completions and category discovery
- Room database version 3 with explicit 2→3 migration and transactional reward processing
- Pure Domain calculators for levels, XP, streaks, daily selection, achievements, and category progress
- Fail-safe behavior: gamification failures do not block quiz results or history
- Fully offline/local persistence with no leaderboard, notifications, backend, or sensitive tracking

- Personalized Home sections built from pure Domain `DiscoverySection` models
- Deterministic `RecommendationEngine` with centralized, documented weights
- Local category affinity from bounded opens, completions, favorites, and explicit searches
- Recency buckets, completed-item penalty, category diversity, and 20% exploration
- “✨ Dành cho bạn” after two meaningful interactions, with new-user fallbacks before that threshold
- Explainable “Vì bạn thích…”, Continue/restart, Recently Viewed/Played, local Trending, New, and Favorites sections
- Similar quiz cards on Quiz Detail and Result using category plus shared tags
- Preferences DataStore persistence for at most 50 aggregate signals; no event log or cloud sync
- Search relevance, deep links, sharing, Room favorites, and immutable history remain independent
- Fully offline operation with hidden/deleted content filtering and non-blocking recommendation failures

- Manifest-driven Vietnamese content under `data/src/main/assets/content/vi/`
- 20 quizzes across 10 categories, with 145 questions
- Separate schema and content versions (`schemaVersion = 1`, `contentVersion = 1.1.0`)
- Strict multi-file loading, structured validation errors, duplicate detection,
  score-coverage checks, DTO-to-domain mapping, and typed runtime failures
- Machine-readable authoring schema at `content/schemas/content-schema.json`
- Domain repository contracts and focused catalog/detail/filter/search use cases
- Real catalog content on Home
- Searchable and category-filterable Explore catalog
- Generic Quiz Detail reached through stable `quiz/{quizId}` navigation
- Generic Quiz Player reached through stable `quiz/{quizId}/play` navigation
- Immutable in-memory `QuizSession` with answers keyed by question ID
- Answer selection, change, Next, Previous, restored answers, and deterministic order
- Question progress, accessible selectable answer cards, and subtle transitions
- Quit confirmation for top and system back actions
- Pure, deterministic multi-dimensional scoring with negative contributions
- Content-defined ranges, rules, profiles, weighted matching, tie-breaking, and fallback
- Five reusable vibe dimensions and six positive entertainment profiles
- Accessible Result Screen with match percentage, dynamic dimension breakdown,
  strengths, weaknesses, Play Again, and Share your vibe
- Dedicated Share Preview for new and historical result snapshots
- Deterministic 1080 × 1350 PNG cards with VibeCheck branding, result identity,
  match percentage, top-five dimensions, description, and CTA
- Dynamic entertainment-focused share text
- Secure FileProvider `content://` delivery through Android's native share sheet
- MediaStore Save Image support in `Pictures/VibeCheck`
- Canonical `vibecheck://quiz/{quizId}` links in every result share message
- Validated Android-free deep-link parser and builder with future HTTPS parsing preparation
- Cold-, warm-, and background-start routing through the existing MainActivity
- One-shot, SavedState-backed pending links that survive first-launch onboarding
- Three-page accessible onboarding with Skip and DataStore-backed completion
- Deep-linked Quiz Detail social banner and offline-friendly missing-content state
- Returning-user Home with Room-backed Recently Played and existing Favorites
- Session state survives normal configuration changes through its ViewModel
- Loading, empty, error, retry, and invalid-ID handling
- Room database version 2 with exported schemas and an explicit 1→2 migration
- Immutable result snapshots with profile/dimension display data and scoring version
- Offline newest-first History with Today, Yesterday, and Earlier grouping
- Historical Result Detail without rerunning scoring
- Persistent favorite quizzes on Result and Quiz Detail
- Favorites list backed by stable quiz IDs and the offline catalog
- Individual result deletion, confirmed Clear All, and real Profile activity counts
- Accent-insensitive Vietnamese search with deterministic relevance ranking
- Combined category/duration filters and Relevance, Popular, Newest, A–Z sorts
- Dedicated Search and Category screens using stable-ID navigation
- Content-driven Featured, Trending, Popular, New, Categories, and Favorites discovery
- Room-backed recent searches with deduplication, removal, clear, and migration 1→2

Verified HTTPS App Links, backend/CMS delivery, cloud sync, analytics,
authentication, notifications, AI/ML, global popularity, leaderboards, paid
streak protection, and cloud gamification sync remain intentionally deferred.

## Architecture

```text
Manifest → ContentLoader → ContentValidator → LocalContentDataSource → Repository
→ UseCase → ViewModel → UiState → Compose
```

```text
QuizDetail → QuizPlayerViewModel → QuizSession → UserAnswer → QuizCompleted
```

```text
QuizCompleted → ScoringEngine → ScoringResult → ResultEngine → PersonalityResult
```

```text
PersonalityResult → SaveQuizResultUseCase → Repository → LocalDataSource → Room
```

```text
ResultId → ShareCardData → ShareCardGenerator → PNG → FileProvider → Share Sheet
```

```text
Share Link → MainActivity → DeepLinkParser → StartupState → Quiz Detail → Start Quiz
```

```text
Room → History/Favorites Repository → UseCase → ViewModel → Compose
```

```text
Local signals + Catalog + History/Favorites → RecommendationEngine
→ DiscoverySection → Home/Detail/Result
```

```text
Stable ResultId → GamificationRepository transaction
→ XP + Level + Streak + Daily + Achievements → Home/Result/Progress
```

```text
:app      -> :features, :data, :core
:features -> :domain, :core
:data     -> :domain
:domain   -> no project modules
:core     -> no project modules
```

Domain has no Android, Compose, resource, JSON DTO, or persistence dependency.
See `docs/architecture/architecture.md`, `docs/content.md`, `docs/content-authoring.md`,
`docs/content-schema.md`, `docs/content-validation.md`, `docs/quiz-flow.md`,
`docs/sharing.md`, `docs/deep-links.md`, `docs/onboarding.md`, and
`docs/viral-loop.md`, `docs/recommendation.md`, and
`docs/discovery-architecture.md` for details.

## Local catalog

Categories: Personality, Relationship, Lifestyle, Food, Developer, Anime,
Survival, Money, Social, and Fun. Search is
local, accent-insensitive, whitespace-normalized, ranked, and matches title,
description, category, and tags.
Adding a quiz in a supported category requires one quiz JSON file plus one
manifest entry—no Kotlin business logic or UI changes.

## Quiz playback

Start Quiz passes only the quiz ID. The player loads the existing `QuizDetail`,
starts one in-memory session, and preserves selections by stable question ID.
Next requires an answer, Previous restores the prior selection, and Finish emits
`QuizCompleted`. A domain use case loads the quiz scoring configuration, scores
the stable selections, and matches a content-defined profile. Incomplete attempts
are discarded after quit and are not restored after process death. Completed
results are saved before normal Result success; a storage failure keeps the
generated result visible and shows a non-blocking warning.

## Local persistence

`VibeCheckDatabase` stores immutable quiz-result snapshots, stable favorite
quiz IDs, and transactional gamification state. Historical results include `scoringVersion = 1` and render stored
data, so later content or scoring changes do not alter old results. Kotlinx
Serialization stores profile and dimension snapshots in JSON columns because
Phase 5 does not query individual dimensions. No destructive migration fallback
or network dependency is configured. See `docs/persistence.md`,
`docs/gamification.md`, `docs/daily-challenge.md`, and `docs/achievements.md`.

## Validation

```shell
./gradlew :domain:test
./gradlew :data:testDebugUnitTest
./gradlew :features:testDebugUnitTest
./gradlew :data:connectedDebugAndroidTest
./gradlew test
./gradlew lint
./gradlew assembleDebug
./gradlew assembleDebugAndroidTest
```

Run `./gradlew connectedDebugAndroidTest` when an emulator or device is attached.
