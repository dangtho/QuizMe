# Achievements and badges

## Definitions

`AchievementDefinitions` is the stable, centralized catalog. Initial rules cover
the first quiz; 5, 10, 25, and 50 completions; Levels 5 and 10; the first Daily;
3, 7, and 30-day streaks; five explored categories; five favorites; and five
unique Developer quizzes. Definitions use stable string IDs, semantic emoji
icons, target values, and a 50 XP reward.

Requirements are evaluated from aggregate local statistics. Content and UI do
not branch on quiz IDs. The Developer badge uses the category enum, so any new
published Developer quiz participates automatically.

## Unlocking and duplicate prevention

`AchievementEvaluator` is pure and returns only satisfied IDs absent from the
already-unlocked set. The Room completion transaction inserts unlock rows by
primary key, adds reward XP once, recalculates level requirements, and stops when
no new definition can unlock. This supports Level Up plus multiple achievements
in one compact Result summary without blocking dialogs.

Achievements shows both locked and unlocked badges with accessible progress.
Progress uses bounded `current / target` values; unlocked timestamps stay local.
Favorite-based unlocks are evaluated at the next quiz completion, when all
gamification updates are coordinated transactionally.
