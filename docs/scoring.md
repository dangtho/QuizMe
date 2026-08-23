# Scoring and personality result guide

## Models

Each quiz references a profile set and declares a valid raw range for every
dimension. An option owns one or more score contributions. Data mapping flattens
those nested contributions into domain `ScoringRule` values.

```text
Option selection → ScoringRule → ScoreContribution(s) → DimensionScore
DimensionScore(s) → ProfileMatchRule(s) → PersonalityProfile
```

Dimension IDs are stable strings rather than an engine enum, so content may add
new dimensions without changing `ScoringEngine`.

## Normalization

```text
raw = sum(selected contributions)
clamped = raw.coerceIn(minScore, maxScore)
normalized = (clamped - minScore) / (maxScore - minScore)
percentage = round(normalized * 100)
```

Raw score is retained without clamping. Only the normalized value is clamped,
so negative contributions remain observable while the UI always receives a
0–100 percentage. Half percentages round up consistently.

## Profile matching

A regular profile is eligible when every inclusive min/max threshold matches.
For each rule, `closeness = 100 - abs(actual - target)` and the displayed match
is the weighted average closeness.

The highest match wins. Ties resolve by higher profile priority, then the
lexicographically smallest stable profile ID. No randomness is used. Exactly
one content-defined fallback is excluded from regular matching and is selected
only when no regular profile is eligible.

## Historical stability

Phase 5 persists the finished display snapshot with `scoringVersion = 1`.
Opening History never reruns scoring or profile matching, so future rules do not
change an existing result.

## Editing scoring

To change scoring, edit option `scores`, quiz dimension ranges, or profile match
rules in `quizzes.json`. Do not add question/option ID branches to Kotlin.

To add a dimension, add its definition to a profile set, add a range to every
quiz using that set, then add option contributions and profile rules. To add a
profile, add its text, strengths/weaknesses, priority, and valid weighted rules.
The generic Result Screen requires no Kotlin change.
