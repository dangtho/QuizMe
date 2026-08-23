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

## Phase 0 flow

Phase 0 provides one start destination: Home. It renders a friendly foundation
state and a content-empty state through MVVM. Destinations beyond Home are
reserved for later phases and are intentionally not implemented.

## State expectations

Future screens must explicitly model loading, content, empty, and error states.
Retry belongs to presentation state and calls a domain-facing abstraction; UI
must not access storage or network implementations directly.
