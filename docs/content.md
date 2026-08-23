# Quiz content guide

## Source of truth

Offline content lives at `data/src/main/assets/quizzes/quizzes.json` and is
loaded only through the data layer.

## Catalog schema

```json
{
  "profileSets": [{
    "id": "vibe.core",
    "dimensions": [{"id": "SOCIAL", "name": "Kết nối", "emoji": "📱"}],
    "profiles": [{
      "id": "profile.national-friend",
      "name": "Người Bạn Quốc Dân",
      "matchRules": [{
        "dimension": "SOCIAL",
        "minPercentage": 55,
        "maxPercentage": 100,
        "targetPercentage": 82,
        "weight": 3
      }]
    }],
    "fallbackProfileId": "profile.interesting-mystery"
  }],
  "quizzes": [{
    "id": "quiz.personality.001",
    "popularityScore": 92,
    "trendingScore": 88,
    "createdAt": "2026-08-01T00:00:00Z",
    "scoring": {
      "profileSetId": "vibe.core",
      "dimensionRanges": [
        {"dimension": "SOCIAL", "minScore": -20, "maxScore": 20}
      ]
    },
    "questions": [{
      "id": "quiz.personality.001.q01",
      "options": [{
        "id": "quiz.personality.001.q01.a",
        "text": "Đi luôn",
        "scores": [
          {"dimension": "SOCIAL", "points": 2},
          {"dimension": "ADVENTUROUS", "points": 6}
        ]
      }]
    }]
  }]
}
```

Authoring keeps scores beside options, while the mapper produces separate
domain `ScoringRule` models. DTOs never reach presentation.

## Stable IDs and categories

- Quiz: `quiz.<category>.<three-digit-number>`
- Question: `<quiz-id>.q<two-digit-number>`
- Option: `<question-id>.<stable-key>`
- Dimension, profile, and profile-set IDs are permanent non-blank keys.
- Categories remain `PERSONALITY`, `LOVE`, `DEVELOPER`, `SURVIVAL`, `MONEY`, and `FUNNY`.

## Validation

Validation rejects malformed JSON, duplicate/blank IDs, invalid category or
status, invalid order, fewer than two options, missing score contributions,
unknown dimension/profile-set references, duplicate dimensions, invalid score
ranges, invalid threshold/target/weight values, and missing or multiple fallback
profiles.
Phase 6 additionally rejects negative popularity/trending scores and malformed
ISO-8601 creation timestamps. These values are deterministic editorial metadata,
not live usage analytics.

## Add a quiz

1. Add a quiz with stable IDs and natural questions/options.
2. Reference a profile set and provide a range for each dimension.
3. Add one or more valid `scores` to every option.
4. Run data/domain tests.

No Kotlin screen, ViewModel, scoring branch, or result component is required.

Profiles are added entirely inside a profile set and render through the generic
Result Screen. A new category still requires the Domain category value plus its
presentation label/icon mapping because categories are catalog UI taxonomy,
not arbitrary scoring dimensions.
