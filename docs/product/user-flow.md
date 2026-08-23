# User flow

## Target product flow

```text
Launch
  ↓
Home ── empty/error ──→ retry or return later
  ↓
Quiz details
  ↓
Questions
  ↓
Result reveal
  ↓
Result card
  ↓
Android share sheet
```

The happy path should minimize taps and keep progress visible. A user should
never need an account to understand or complete the core experience.

## Phase 3 flow

Home and Explore load the offline catalog through use cases. Selecting any quiz
passes its stable ID to the same generic Quiz Detail screen. Start Quiz passes
that ID to the generic player, where users select, revise, navigate, and finish
answers before reaching a completion state. Result reveal remains a controlled
Phase 4 placeholder.

Back while playing asks for confirmation. Keep Playing retains the attempt;
Quit discards it and returns to Quiz Detail.

## State expectations

Screens explicitly model loading, playing/content, completed, empty, not-found,
and error states.
Retry belongs to presentation state and calls a domain-facing abstraction; UI
must not access storage or network implementations directly.
