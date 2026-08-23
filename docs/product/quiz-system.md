# Quiz system

## Content boundary

Quiz content is data, not UI code. Presentation consumes domain models exposed
through repository contracts. Local JSON is the intended first source; a
remote source may replace or augment it later without changing Composables.

Phase 2 quiz definitions include metadata, questions, and answer options.
Scoring effects and result profiles are intentionally absent until their
approved phases. Content is parsed, validated, and mapped into pure domain
models before presentation receives it.

## Scoring boundary

Scoring and result selection will be deterministic, pure domain logic. The
same ordered answers and quiz definition must produce the same result. Neither
Compose nor Android framework types may participate in that calculation.

## Safety and tone

Results should be funny, positive, relatable, and safe to share. Content must
avoid diagnosis, medical claims, harmful labels, sensitive profiling, and
private user information.

## Explicitly deferred

- Quiz sessions
- Score dimensions
- Result selection
- Remote APIs and persistence
