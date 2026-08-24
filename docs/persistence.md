# Local persistence

## Scope

Phase 5 persists completed result snapshots and favorite quiz IDs completely
offline. It does not persist incomplete sessions and introduces no backend,
account, cloud-sync, analytics, or sharing behavior.

Phase 8 additionally stores one non-sensitive `has_completed_onboarding` Boolean
in Preferences DataStore. It is separate from Room because it is simple app
configuration, and it is never accessed directly from a Composable.

Phase 10 stores at most 50 aggregated discovery signals in a separate
Preferences DataStore snapshot. Each stable quiz ID has bounded open,
completion, and search counts; current favorite state; and interaction
timestamps. It is not an event log and contains no answers, result profiles,
queries, contacts, location, or device fingerprint.

Phase 11 stores transactional gamification state in Room. The state is relational
because stable completion IDs, achievement unlocks, and daily rewards require
uniqueness constraints and atomic updates; it is not an analytics event log.

## Runtime boundary

```text
Compose → ViewModel → UseCase → Repository → LocalDataSource → Room DAO
```

Room types stay in `:data`. Domain owns framework-independent persistence models,
repository contracts, and use cases. The application module creates one
process-scoped database through the manual composition root.

## Database

`VibeCheckDatabase` is version 3 and exports its schema to `data/schemas`.
Production does not use `fallbackToDestructiveMigration`; future versions must
provide explicit migrations and migration tests.

- `quiz_results` stores unique completed attempts.
- `favorite_quizzes` stores stable quiz IDs selected by the user.
- `recent_searches` stores normalized/display queries and timestamps, newest first.
- `gamification_profile` stores the single XP/streak profile row.
- `gamification_completions` stores stable processed completion IDs and the minimum quiz/category/date fields needed for idempotency and category progress.
- `gamification_achievements` stores each stable achievement ID once.
- `daily_challenges` stores a bounded recent set of date-to-quiz selections and completion state.

Migration 1→2 adds only `recent_searches`; existing results and favorites remain
unchanged. Production still has no destructive fallback.

Migration 2→3 creates only the four gamification tables and their narrow indexes.
Existing result, favorite, and search rows are preserved. A migration test validates
the exported v2 schema through v3.

Result indexes cover `quizId`, `profileId`, and completion time. The favorite
primary key already indexes `quizId`.

## Snapshot and serialization strategy

Each result row stores scalar result, quiz and profile IDs, quiz title, match
percentage, completion epoch milliseconds, and scoring version. Kotlinx
Serialization JSON columns store profile display data and dimension scores.

JSON is appropriate because Phase 5 does not query individual dimensions. It
avoids premature normalization while keeping encoding explicit and testable.
Mappers validate JSON, stable IDs, percentages, non-empty unique dimensions,
normalized values, and scoring version. Invalid persisted data produces a load
error; it is never silently recalculated.

The immutable snapshot includes quiz title; profile name, emoji, descriptions,
strengths, weaknesses and tags; and dimension ID, name, emoji, raw score,
normalized score and percentage. Old results therefore remain readable when
catalog content changes.

## Scoring version

Phase 5 writes `scoringVersion = 1`. Future scoring revisions may increment the
value for new attempts, but stored results never pass through `ScoringEngine` or
`ResultEngine` again.

## Favorites

Favorite rows contain only `quizId` and `createdAt`. Room is their single source
of truth. The offline quiz repository resolves title, category, and icon for UI;
missing catalog IDs are not silently deleted from the database.

Phase 9 preserves all existing quiz IDs while moving bundled content into the
manifest package. Favorite rows therefore keep resolving, and historical
results remain immutable snapshots even if a later content version edits or
archives a quiz.

## Errors, threading, and privacy

DAO writes are suspend functions and observable reads use Flow. Repository writes
map storage exceptions to domain operation failures while preserving coroutine
cancellation. A failed result save keeps scoring success visible and emits a
non-blocking warning.

The database contains no credentials, tokens, quiz answers, or sensitive personal
information and is never logged. Android cloud backup excludes database files,
keeping Phase 5 data local to the installation.
