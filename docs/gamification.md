# Gamification architecture

## Flow and boundaries

Phase 11 is a local entertainment layer. Compose renders immutable state;
ViewModels coordinate Domain use cases; `GamificationRepository` owns the source
of truth; Room entities remain in `:data`.

```text
New Quiz Result
  → stable ResultId
  → AwardQuizCompletionRewardUseCase
  → RoomGamificationRepository transaction
  → XP / streak / daily / achievement state
  → GamificationRewardResult
  → Result, Home, Progress
```

Historical Result never awards rewards. Discovery completion tracking remains
independent and continues to receive the existing completion signal.

## XP and levels

Central rewards are 100 XP per completion, 50 XP for today's Daily Challenge,
25 XP for the first completion of a device-local day, and 50 XP per newly
unlocked achievement. Daily therefore advertises 150 XP before the optional
first-of-day bonus. All values live in `GamificationConfig`.

Level 1 begins at zero. XP required to enter level `L` is
`25 × (L - 1) × (L + 2)`, producing 0, 100, 250, 450, and 700 XP for Levels
1–5. `LevelProgression` calculates level, within-level XP, remaining XP, and
progress; UI never derives them. One reward may cross multiple levels.

## Streak and statistics

A device-local day becomes active after a completed quiz. A same-day completion
keeps the streak unchanged, the next calendar day increments it, and a later
day starts a new streak at one without shame-oriented messaging. Longest streak
is monotonic. `StreakCalculator` handles month, year, and leap boundaries with
`LocalDate`.

Progress distinguishes total completion sessions from unique quiz IDs. Category
discovery is `unique completed published quiz IDs / available published quizzes`.
Repeated play raises total completions and XP but not category progress.

## Persistence and idempotency

Room v3 uses a completion primary key equal to the stable Result ID. The reward
transaction checks that key before modifying state and atomically writes the
completion, profile, daily state, and achievement unlocks. Reopening Result,
retrying after recreation, or recomposition returns an already-processed result
with zero XP.

Achievement evaluation marks new IDs in memory before applying reward XP and
reevaluating level requirements. The loop is bounded by the finite definition
set and cannot reward one achievement twice. Daily rows older than 35 days are
cleaned when a new day is stored; full completion history is retained for
statistics and idempotency.

All persistence is offline and excluded from Android cloud backup by the
existing backup policy. No answers, personality profiles, contacts, location,
analytics identifiers, or social data are stored in gamification tables.

## Failure behavior and limitations

Gamification is fail-safe: a repository/read/reward error suppresses optional
gamification UI but does not replace Quiz, Result, History, sharing, or discovery.
Incomplete quiz sessions are still in-memory, so Continue remains a restart.
There is no paid/free streak protection, leaderboard, currency, notification,
cloud sync, or retroactive XP for results created before Phase 11.
