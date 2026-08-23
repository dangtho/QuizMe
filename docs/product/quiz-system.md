# Quiz system

## Content boundary

Quiz content is data, not UI code. Presentation consumes domain models exposed
through repository contracts. Local JSON is the intended first source; a
remote source may replace or augment it later without changing Composables.

Each future quiz definition is expected to include metadata, questions,
answers, scoring effects, and result profiles. Phase 0 defines only quiz-list
metadata and its repository seam so that no gameplay or scoring behavior is
introduced early.

## Scoring boundary

Scoring and result selection will be deterministic, pure domain logic. The
same ordered answers and quiz definition must produce the same result. Neither
Compose nor Android framework types may participate in that calculation.

## Safety and tone

Results should be funny, positive, relatable, and safe to share. Content must
avoid diagnosis, medical claims, harmful labels, sensitive profiling, and
private user information.

## Explicitly deferred

- Question and answer models
- Quiz sessions
- Score dimensions
- Result selection
- JSON parsing and validation
- Remote APIs and persistence
