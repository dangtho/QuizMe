# Quiz content guide

## Source of truth

Phase 2 content lives in:

```text
data/src/main/assets/quizzes/quizzes.json
```

The file is available offline and is loaded through the data layer. Compose and
ViewModels never open or parse this file directly.

## Schema

```json
{
  "quizzes": [{
    "id": "quiz.developer.001",
    "title": "Bạn thuộc kiểu Developer nào?",
    "description": "Bạn code bằng logic, cảm xúc hay cà phê?",
    "category": "DEVELOPER",
    "thumbnailKey": "developer-type",
    "estimatedTimeSeconds": 120,
    "tags": ["developer", "coding", "funny"],
    "status": "FEATURED",
    "questions": [{
      "id": "quiz.developer.001.q01",
      "text": "Bug xuất hiện lúc 2 giờ sáng?",
      "order": 1,
      "options": [{
        "id": "quiz.developer.001.q01.a",
        "text": "Debug ngay"
      }]
    }]
  }]
}
```

No scoring or result fields belong in the Phase 2 schema.

## ID rules

- Quiz: `quiz.<category>.<three-digit-number>`
- Question: `<quiz-id>.q<two-digit-number>`
- Option: `<question-id>.<stable-letter-or-key>`
- IDs are permanent, non-blank, and never derived from list positions.
- Quiz and question IDs are globally unique. Option IDs are unique within their question.

## Categories and status

Supported categories are `PERSONALITY`, `LOVE`, `DEVELOPER`, `SURVIVAL`,
`MONEY`, and `FUNNY`. Supported statuses are `FEATURED`, `PUBLISHED`, and
`HIDDEN`. Hidden quizzes are excluded from the public catalog.

## Validation

Content loading rejects malformed JSON, missing required fields, invalid
category/status values, duplicate IDs, blank text, invalid or duplicate order,
empty quizzes, questions with fewer than two options, and non-positive duration.

## Add a quiz

1. Add one quiz object under `quizzes` using a new stable ID.
2. Use an existing category and thumbnail key/fallback category illustration.
3. Add 5–8 natural questions with at least two options each.
4. Do not add score, result, UI color, drawable ID, or navigation fields.
5. Run `./gradlew :data:testDebugUnitTest`.

No Kotlin file or quiz-specific screen is needed.

## Add a category

Adding a validated category is a schema extension: add the enum value in
`:domain`, accept it in the data validator, and add its label/icon mapping and
string resources in `:features`. Existing generic catalog/detail screens remain
unchanged.
