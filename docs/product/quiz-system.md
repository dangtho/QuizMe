# Quiz system

## Content boundary

Quiz content is data, not UI code. Presentation consumes domain models exposed
through repository contracts. Local JSON is the intended first source; a
remote source may replace or augment it later without changing Composables.

Quiz definitions include metadata, questions, and answer options. Phase 3 uses
those same models in one generic player. Content is parsed, validated, and
mapped into pure domain models before presentation receives it.

## Session boundary

One `QuizSession` represents one in-memory attempt. It retains the ordered
question IDs, current position, timestamps, and `UserAnswer` values keyed by
stable question ID. Selection, Next, Previous, and Finish are deterministic.
Quit discards an incomplete attempt; process-death persistence is deferred.

Completion produces only `QuizCompleted(quizId, answers, completedAt)`.

## Scoring boundary

Scoring and result selection will be deterministic, pure domain logic. The
same ordered answers and quiz definition must produce the same result. Neither
Compose nor Android framework types may participate in that calculation.

## Safety and tone

Results should be funny, positive, relatable, and safe to share. Content must
avoid diagnosis, medical claims, harmful labels, sensitive profiling, and
private user information.

## Explicitly deferred

- Score dimensions
- Result selection
- Session persistence and history
- Remote APIs and persistence
