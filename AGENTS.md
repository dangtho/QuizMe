# VibeCheck Project Rules

## Project

VibeCheck ("Bạn Có Thật Sự Biết Mình?") is a playful Android personality-quiz app. It
must feel casual, fast, visual, social, positive, and meme-friendly. It must
never present results as psychological, medical, or academic assessment.

The core loop is:

```text
Home → Select quiz → Answer → Reveal result → Create result card → Share
```

Protect quiz completion, result reveal, sharing, and returning-user value.

## Current phase

The current implementation is Phase 11 — Advanced Gamification and Retention.
Physical multi-module Clean Architecture, content, and session flow are documented in
`docs/architecture/architecture.md`.

Do not implement a future phase unless the user explicitly requests it.

## Technology

Required now:

- Kotlin
- Jetpack Compose and Material 3
- Clean Architecture and MVVM
- Coroutines, Flow, and StateFlow
- Navigation Compose

Adopt Hilt, Room, Retrofit, DataStore, or another infrastructure dependency
only when an approved feature needs it. Do not add speculative dependencies.

## Module architecture

Use:

```text
VibeCheck/
├── app/
├── core/
├── data/
├── domain/
└── features/
```

- `app`: application entry point, top-level navigation composition, and
  dependency composition only.
- `core`: genuinely reusable Android/UI infrastructure without feature
  business rules.
- `domain`: pure Kotlin models, repository contracts, and use cases.
- `data`: repository implementations, data sources, source models, and
  mappers.
- `features`: Compose presentation, ViewModels, immutable UI state, events,
  and feature navigation entry points.

Allowed project dependencies:

```text
:app      -> :features, :data, :core
:features -> :domain, :core
:data     -> :domain
:domain   -> no project modules
:core     -> no project modules
```

Do not make `:data` depend on a UI-oriented `:core`. If future shared pure
utilities justify another boundary, propose a narrowly scoped module rather
than broadening `:core`.

The initial `:features` module may be split into modules such as
`:feature:home`, `:feature:quiz`, and `:feature:result` when build scale or
ownership justifies it. Do not split speculatively.

## Architecture boundaries

- Domain must remain Android-free and framework-independent.
- Presentation depends on domain abstractions, never concrete data classes.
- Data implements repository contracts owned by domain.
- `app` is the composition root and may wire data implementations to feature
  abstractions.
- DTOs, persistence entities, and data-source details never leave `:data`.
- Composables do not call repositories and contain no business rules.
- ViewModels expose immutable `StateFlow` state and coordinate domain-facing
  operations.
- Use cases own business rules. A trivial read may use a repository contract
  directly when an extra use case adds no behavior; document that decision.

Runtime calls may flow from Compose to ViewModel to use case/repository and
then to a data source. Compile-time dependencies still point toward domain
abstractions; domain never depends on data.

## Quiz and content rules

- Quiz content is data and must not be hardcoded in Composables.
- Quiz UI is generic. Never create quiz-specific screens.
- Domain quiz models must not depend on Android, Compose, resources, DTOs, or storage.
- DTOs stay in `:data` and never leak into presentation.
- Repository interfaces belong to `:domain`; implementations belong to `:data`.
- Navigation passes stable quiz IDs rather than serialized quiz objects.
- Scoring configuration is content data but scoring behavior belongs to domain.
- Adding a quiz in an existing category must require content changes only, not Kotlin code.
- UI consumes domain models through repository/use-case boundaries.
- Moving content from local JSON to a backend must not require UI redesign.
- Quiz Player is generic; never create quiz-specific player screens.
- Quiz session state belongs outside Composables and is owned by the ViewModel/domain.
- User answers are keyed by stable question ID and contain selections only.
- Quiz Player does not calculate scores or determine personality results.
- Quiz Player navigation passes only a stable quiz ID.
- Incomplete sessions remain in memory and are not persisted during Phase 3.
- Question and option order is deterministic and follows validated content.
- Scoring and result selection belong to pure, deterministic domain logic.
- The same quiz definition and ordered answers must produce the same result.
- Scoring and profile matching must be data-driven; never branch on question,
  option, quiz, or profile IDs in Kotlin engines or presentation.
- Scoring and Result engines are deterministic, platform-independent domain logic.
- UI renders dimension scores and profiles but never calculates or selects them.
- One answer may contribute to multiple arbitrary dimensions, including negative points.
- Personality results are entertainment/vibe output, never medical or psychological diagnosis.
- Do not log quiz answers or personality results unnecessarily.
- Results must be funny, positive, relatable, safe, and shareable.
- Avoid diagnosis, medical claims, harmful labels, sensitive profiling, and
  private user information.

## UI state and Compose

- User-facing UI strings belong in Android string resources.
- Color, typography, shape, and spacing values belong in the centralized
  `:core` design system rather than feature screens.
- Composables must not access repositories or data sources directly.
- Business logic belongs outside presentation; Composables render state and
  emit user events.
- Create shared components only when they are genuinely reusable.
- Prefer stateless Composables and hoisted state.
- Model loading, success/content, empty, error, and retry where applicable.
- Keep navigation simple and user actions minimal.
- Use lifecycle-aware state collection.
- Consider accessibility, contrast, semantics, and 48 dp touch targets.
- Avoid unnecessary recomposition and side effects.

## Testing

Keep tests with the module that owns the behavior:

- `:domain`: use cases and deterministic business rules.
- `:data`: repositories, mappers, and data sources.
- `:features`: ViewModels, UI state/events, and Compose behavior.
- `:app`: application integration and top-level navigation.

Before finishing, run relevant checks. Prefer targeted tasks first, then:

```shell
./gradlew test
./gradlew lint
./gradlew assembleDebug
```

For Compose UI changes, run `./gradlew connectedDebugAndroidTest` when a
device/emulator is available. Otherwise run `./gradlew assembleDebugAndroidTest`
and clearly report that instrumentation tests were compiled but not executed.

## Required workflow

Every change follows:

1. Inspect repository, all applicable `AGENTS.md` files, Git status, and diffs.
2. Analyze requirements, current phase, existing behavior, and ownership.
3. Plan the smallest in-scope change.
4. Implement without overwriting unrelated work.
5. Add or update meaningful tests.
6. Run checks and builds proportional to risk.
7. Review correctness, architecture, product safety, and scope.
8. Fix confirmed findings and rerun affected verification.
9. Inspect final staged and unstaged diffs and report remaining issues.

Use `.codex/workflows/feature.md` for features and
`.codex/workflows/architecture-migration.md` for the physical module migration.

## Git safety

- Preserve existing staged and unstaged user changes.
- Never create a commit unless explicitly requested.
- Never switch branches unless explicitly requested.
- Never reset, rebase, force-push, or delete unrelated work.
- Keep changes scoped to the requested task.

## Local persistence rules

- Room entities never leave `:data`; Domain and Presentation consume domain models only.
- Presentation and ViewModels never access a Room DAO directly.
- Room is the single source of truth for History and Favorites.
- Result history stores immutable historical display data, including `scoringVersion`.
- Historical results are loaded from their stored snapshot and are never recalculated automatically.
- Favorite state is observed through the repository/database boundary, not a separate local Boolean.
- Production database configuration must not use destructive migration fallback.
- Persistence failures must become usable UI error or non-blocking warning states, never crashes.

## Search and discovery rules

- Search normalization, matching, filtering, ranking, and sorting belong in Domain.
- Search normalization is reusable and must not be duplicated in ViewModels.
- Composables and quiz cards never perform ranking or access repositories directly.
- Discovery navigation passes stable quiz and category IDs, never complete domain objects.
- Favorites remain repository/Room-backed across Home, Search, Category, Detail, and Favorites.
- Discovery and recent searches work fully offline.
- Featured, Popular, Trending, and New are content metadata; never hard-code quiz IDs or imply real analytics.

## Sharing rules

- Never access Android `Context` from Domain.
- `ShareCardGenerator` must remain behind an abstraction; UI contains no image generation logic.
- Share files use a narrowly configured `FileProvider`; never expose `file://` URIs.
- Sharing and saving happen only after explicit user actions. Never upload results automatically.
- Generated cards are deterministic and use immutable result snapshots.
- Historical results always use persisted snapshots and never rerun scoring.
- Share content must remain entertainment-only and make no medical or clinical claims.
- The native Android Share Sheet is the default sharing mechanism.
- Do not add platform-specific social SDKs without an explicit future requirement.

## Deep-link and onboarding rules

- Parse deep links outside Composables; UI never parses raw URI strings.
- Deep-link navigation is one-shot and uses stable IDs, never complete domain objects.
- Treat incoming links as untrusted. Invalid or missing local quiz targets never crash.
- Deep-linked quizzes resolve from the local repository and work offline when bundled content exists.
- Do not fabricate sender identity; shared-entry context only states that the quiz was shared.
- Persist onboarding completion locally and preserve pending deep links through first-launch onboarding.
- Do not add backend or network resolution, notification infrastructure, or social SDKs.
- Every share link uses `DeepLinkBuilder`; `vibecheck://quiz/{quizId}` is the one canonical format.

## CMS-ready content rules

- Content is data-driven; never add quiz-specific business logic or UI branches.
- Stable quiz, question, answer, dimension, profile, and category IDs are mandatory. Array indexes are never permanent identity.
- Domain never depends on JSON, Android assets, source DTOs, or content-loader implementations.
- Data-source DTOs map explicitly to Domain models and never escape `:data`.
- Bundled content must pass the complete validation gate before release; all references must resolve.
- Questions and results remain playful entertainment and must avoid diagnosis, clinical claims, and sensitive personal information.
- A quiz in a supported category is added through manifest and JSON changes only; deep links, sharing, search, discovery, history, and favorites must require no Kotlin changes.
- Search and discovery consume repository output and never hard-code quiz IDs or lists.
- `schemaVersion` describes JSON compatibility; `contentVersion` describes the editorial release. Never conflate them.
- Content icon, image, and theme values are stable semantic IDs resolved by presentation; content cannot inject Android resource names or arbitrary colors.
- Do not implement a backend CMS, remote content delivery, cloud cache, authentication, or remote configuration in Phase 9.

## Recommendation rules

- Recommendation scoring, category affinity, recency, diversity, exploration, and filtering belong in Domain; UI never calculates scores.
- `RecommendationEngine` remains deterministic, Android-free, framework-free, and directly unit-testable.
- Do not add AI, machine learning, a network recommendation service, remote analytics, or global popularity claims without an explicit future requirement.
- Search relevance is authoritative and must never be overridden by personalization.
- Every personalized item carries an explainable reason; internal numeric scores never appear in UI.
- Discovery data is privacy-friendly, local, aggregate, bounded, and contains no sensitive personal information.
- Room History and Favorites remain their existing sources of truth; do not create duplicate history or favorite storage.
- Deep-link routing and share-link generation remain independent from recommendations and always target the exact stable quiz ID.
- Recommendation or signal-write failures must not break Home, Quiz Detail, quiz completion, Result, search, favorites, sharing, or deep links.
- New users receive useful Featured, Trending, New, Categories, and Explore fallbacks without a false personalized label.
- Apply deterministic category diversity and exploration to avoid recommendation echo chambers.
- New published content participates automatically through repository output; never hard-code quiz-specific recommendations.
- Hidden, archived, deleted, missing, and invalid content never appears in active recommendations.
- Record meaningful navigation and completion events once, never from Compose recomposition.
- Persist aggregate signals rather than an ever-growing event log, and bound retained quiz IDs.
- Use stable quiz IDs for every signal and recommendation.
- Use entertainment wording such as “For You” or “Bạn có thể thích”; never claim psychological understanding.
- Local Trending describes bundled/local prominence, not real-time or global user activity.
- Do not collect contacts, location, messages, device fingerprints, social graph, or precise financial information.
- Do not implement Phase 12 without an explicit request.

## Gamification rules

- Gamification is secondary and must never block Quiz, Result, History, sharing, or discovery.
- Award XP exactly once per stable completion/result ID; recomposition and reopening Result never award again.
- Result UI renders persisted reward output and never calculates or mutates XP, levels, streaks, or achievements.
- Level, streak, reward, achievement, category-progress, and daily-selection rules belong in pure Domain code.
- Daily Challenge selection is deterministic, uses device-local date through an injected date provider, works offline, and selects only playable local content.
- Achievements use stable IDs, centralized definitions, and idempotent rewards. Mark unlocks before reevaluation so XP cannot create an infinite reward loop.
- Unique quiz progress uses stable quiz IDs; repeated completions may increase total plays but not category completion progress.
- `GamificationRepository` is the single source of truth. UI never accesses Room entities or DAOs and no global mutable state is allowed.
- All XP rewards, level thresholds, achievement requirements, and streak rules are centralized and directly unit-testable.
- New published quizzes automatically participate in XP, daily selection, and category progress; never add quiz-specific gamification branches.
- Keep gamification local, offline, privacy-friendly, and entertainment-oriented. Do not collect sensitive data or add backend sync.
- Do not add paid streak protection, leaderboards, push notifications, guilt/shame retention copy, AI/ML, or real-money rewards.
