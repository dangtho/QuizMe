# Content schema v1

The machine-readable contract is
`data/src/main/assets/content/schemas/content-schema.json`. Runtime parsing uses
strict Kotlinx Serialization DTOs and does not expose them outside `:data`.

## Manifest

```json
{
  "schemaVersion": 1,
  "contentVersion": "1.1.0",
  "locale": "vi",
  "categoriesFile": "categories.json",
  "profileSetsFile": "profile_sets.json",
  "quizzes": [{
    "id": "quiz.developer.001",
    "file": "quizzes/developer/quiz.developer.001.json",
    "version": "1.0.0",
    "status": "PUBLISHED"
  }]
}
```

Manifest paths are relative to the locale root. Absolute paths and parent
segments are invalid.

## Category

```json
{"id":"developer","name":"Developer","icon":"developer","description":"Code và bug vui vẻ.","order":5}
```

## Quiz, questions, and answers

```json
{
  "id": "quiz.developer.003",
  "title": "Team meeting nói gì về bạn?",
  "description": "Một quiz vui về teamwork.",
  "categoryId": "developer",
  "thumbnailKey": "developer_meeting",
  "estimatedTimeSeconds": 180,
  "tags": ["developer", "teamwork"],
  "status": "PUBLISHED",
  "contentVersion": "1.0.0",
  "displayOrder": 21,
  "featured": false,
  "themeId": "energetic",
  "scoring": {
    "profileSetId": "vibe.core",
    "dimensionRanges": [{"dimension":"SOCIAL","minScore":-20,"maxScore":20}]
  },
  "questions": [{
    "id": "quiz.developer.003.q01",
    "text": "Cuộc họp im lặng, bạn làm gì?",
    "order": 1,
    "options": [{
      "id": "quiz.developer.003.q01.a1",
      "text": "Tóm tắt vấn đề",
      "order": 1,
      "scores": [{"dimension":"PRACTICAL","points":6}]
    }]
  }]
}
```

Questions also support optional `imageKey` and `explanation`. Answers use
stable IDs and explicit order; A/B/C/D are presentation labels, not identity.

## Dimensions and profiles

A profile set owns dimensions, profiles, and `fallbackProfileId`. Dimensions
define stable ID, display name, emoji, and optional description. Per-quiz
dimension ranges define reachable raw score bounds.

Profiles define stable ID, name, optional-display emoji, short and long
descriptions, strengths, weaknesses, tags, priority, fallback status, and match
rules. A rule identifies a dimension and inclusive percentage range, target,
and positive weight.

## Localization

Schema v1 stores localized display text in locale-specific documents. Future
English content mirrors the same structure under `content/en`; IDs remain
stable across locales while titles and descriptions differ.
