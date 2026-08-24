# Quiz playback flow

## Runtime sequence

```text
Quiz Detail
  ↓ Start Quiz with quizId
Load QuizDetail
  ├── not found → NotFound
  ├── source failure → Error / Retry
  ├── no questions → EmptyQuiz / Back
  └── valid content
        ↓
Initialize immutable QuizSession
        ↓
Show ordered current question
        ↓
Select or change answer
        ↓
Next ↔ Previous
        ↓
Finish last answered question
        ↓
QuizCompleted
        ↓
ScoringEngine
        ↓
ResultEngine
  ↓
Save immutable result snapshot
  ├── success → Room History
  └── failure → non-blocking warning
  ↓
ResultScreen
```

## State transitions

```text
Loading → Playing → Completed
   ├────→ NotFound
   ├────→ EmptyQuiz
   └────→ Error → Retry → Loading

Playing → Request quit → Keep Playing → Playing
                       └→ Confirm Quit → Quiz Detail
```

The Quiz Detail screen is the start gate, so the player does not add a separate
Ready step after loading. A valid quiz immediately displays its first question.

## Session rules

- Exactly one generic player renders every quiz.
- Questions follow ascending validated `order`; options retain content order.
- Answers are keyed by `QuestionId`, not list position.
- Selecting again replaces the answer for that question.
- Next without an answer is rejected and displays friendly feedback.
- Previous restores the saved selection.
- Finish is valid only on the last question after all questions are answered.
- Invalid current questions or options are rejected without changing state.
- Completion orders answers by the original question order.

## Lifecycle and persistence

`QuizPlayerViewModel` owns the active session, preserving it through normal
configuration changes. Phase 3 does not persist attempts across process death
and does not store incomplete or completed sessions in a database. Stable IDs
and immutable models permit a later SavedState or persistence adapter without
putting storage concerns in Compose.

## Scoring boundary

The player records what was selected and emits:

```text
QuizCompleted(quizId, ordered answers, completedAt)
```

The player does not assign dimension values or choose a profile. The completed
payload is consumed by pure domain engines. Result presentation receives a
finished `PersonalityResult` or stored historical snapshot and never calculates
scores.

## Result lifecycle

```text
Completed → Result Loading → Result Success
                         └→ Result Error → Retry

Result → Play Again → Quiz Detail → Start Quiz → new QuizSession
```

The new-result ViewModel shares the player navigation entry, avoiding serialized
answers. It stores one unique immutable attempt before normal success. History
and `result/{resultId}` load Room snapshots directly and do not rerun scoring.
