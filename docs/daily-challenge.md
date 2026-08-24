# Daily Challenge

## Selection

`DailyChallengeSelector` receives a `LocalDate` and plain Domain quizzes. It
removes hidden or non-playable content, sorts stable quiz IDs, and selects
`floorMod(date.toEpochDay(), catalogSize)`. The same date and catalog always
produce the same quiz, adjacent days rotate through the sorted catalog, and new
published content automatically participates without quiz-specific code.

The application supplies `CurrentDateProvider` using the device's local date.
Domain code does not call Android APIs or `LocalDate.now()` directly, so edge
cases are testable. Time-zone travel follows the device-local calendar by design.

## Completion and rewards

Home creates/loads one persisted row for today. It displays Play while incomplete
and View Result when the stored Result ID exists. Completing that exact quiz
marks the row complete in the same transaction as XP and awards the 50 XP daily
bonus once. A normal completion remains 100 XP; Daily total is 150 XP, plus the
25 XP first-completion-of-day bonus when applicable.

Duplicate completion IDs and an already-completed daily row cannot award again.
Only the last 35 days of challenge selections are retained. An empty/invalid
catalog produces no challenge and never blocks Home.
