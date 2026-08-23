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
Future Phase 4 Scoring Engine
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

## Phase 4 boundary

The player records what was selected and emits:

```text
QuizCompleted(quizId, ordered answers, completedAt)
```

It does not assign dimension values, calculate personality scores, select a
result profile, or create a result card.
