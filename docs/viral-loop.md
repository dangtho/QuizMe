# Viral loop

## User journey

```text
Complete Quiz → Result → Share Preview → result card + dynamic text + quiz link
→ another user opens VibeCheck → optional onboarding → shared Quiz Detail
→ Start Quiz → Result → Share
```

The share link identifies only the quiz. Results remain local immutable snapshots
and are never uploaded. `QuizEntryPoint.DEEP_LINK` provides transient social
context without collecting sender identity or fabricating who shared it.

## Retention

Returning Home combines the existing local catalog, Room history, and Room
favorites. Up to three distinct recently completed quizzes appear as restart
cards. Incomplete sessions remain ViewModel-owned and are not persisted, so a
cross-process Continue feature would require a separately approved session
snapshot design. No daily system, notifications, alarms, workers, or behavioral
recommendations were introduced.

## Future metrics—not collected

Potential viral events are `share_click`, `share_completed`, `deep_link_open`,
`quiz_started_from_share`, `quiz_completed`, and `result_shared`. Potential
onboarding events are `onboarding_started`, `onboarding_completed`, and
`onboarding_skipped`.

These names are documentation only. Phase 8 has no analytics SDK, event logging,
attribution backend, sender tracking, referral identifier, or personal share
history.
