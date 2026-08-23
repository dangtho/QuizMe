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

## Phase 2 flow

Home and Explore load the offline catalog through use cases. Selecting any quiz
passes its stable ID to the same generic Quiz Detail screen. Start Quiz remains
a controlled placeholder until Phase 3.

## State expectations

Future screens must explicitly model loading, content, empty, and error states.
Retry belongs to presentation state and calls a domain-facing abstraction; UI
must not access storage or network implementations directly.
