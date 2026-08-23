# Phase 3 — Generic Quiz Player

## Delivered scope

- Pure immutable `QuizSession`, `UserAnswer`, and `QuizCompleted` domain models
- Deterministic answer selection, revision, Next, Previous, and Finish behavior
- One generic player for all Phase 2 content
- Stable `quiz/{quizId}/play` navigation from Quiz Detail
- Progress UI, accessible answer cards, answer-required feedback, and transitions
- Loading, playing, completed, empty, error, retry, and not-found states
- Quit confirmation and in-memory session discard
- ViewModel-backed configuration-change survival
- Domain, ViewModel, Compose, navigation, completion, back, and rotation tests

## Explicitly excluded

Scoring, dimensions, personality/result selection, result cards, sharing,
history/favorite persistence, backend, authentication, cloud sync, analytics,
timers, and question/option randomization remain deferred.

## Known lifecycle boundary

Phase 3 sessions are not restored after process death. This is intentional and
documented; no database or SavedState serialization is introduced solely for
this phase.
