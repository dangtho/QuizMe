# Content authoring guide

## Add a quiz

1. Choose an existing category ID from `content/vi/categories.json`.
2. Create `content/vi/quizzes/<category>/quiz.<category>.<number>.json`.
3. Give every quiz, question, and answer a permanent stable ID.
4. Add the file, ID, semantic version, and publication status to the manifest.
5. Run `./gradlew :data:testDebugUnitTest`; the bundled-content test loads and
   validates every referenced file.

No Composable, ViewModel, navigation branch, scorer branch, deep-link rule, or
favorite/history implementation changes when adding a quiz to a supported
category.

## IDs and ordering

- Quiz: `quiz.<category>.<three digits>`.
- Question: `<quiz-id>.q<two digits>`.
- Answer: `<question-id>.a<number>` or another permanent suffix.
- Profile: `profile.<stable-name>`.
- IDs may contain letters, numbers, dots, underscores, and hyphens.
- Array positions are never identity. Questions, answers, categories, and
  quizzes carry explicit positive, unique order values.

Never rename an ID merely to improve display wording. Titles and descriptions
may change without breaking history, favorites, or deep links.

## Quiz and question quality

New quizzes should contain 10–15 short, understandable everyday situations and
exactly four meaningfully distinct answers. Avoid obvious right answers,
duplicate normalized text, offensive stereotypes, political persuasion,
copyrighted character dialogue, and quiz-specific implementation assumptions.

Optional `imageKey` and `explanation` fields are stable asset/content IDs. Do
not embed base64 images or Android drawable names. `thumbnailKey`, `themeId`,
and category `icon` are semantic identifiers resolved by presentation.

## Scoring

Every answer contains one or more `{dimension, points}` entries. Dimensions
must exist in the referenced profile set. A quiz declares one range per
dimension; each range must contain every theoretically reachable score. Do not
branch on quiz IDs in Kotlin.

Profiles contain stable IDs, entertainment-focused descriptions, deterministic
match rules, priority, and one fallback. The fallback must cover 0–100 for every
dimension so every completed answer set resolves to a result.

## Categories and metadata

Category IDs, names, semantic icons, descriptions, and unique order values live
in `categories.json`. Quiz metadata supports tags, semantic theme and thumbnail
IDs, display order, editorial popularity/trending scores, creation timestamp,
version, `featured`, and publication status.

Tags are searchable authoring strings. Editorial ranking values configure local
discovery only; they are not live analytics.

## Versioning

- Increment PATCH for wording, typo, or harmless metadata corrections.
- Increment MINOR when adding quizzes, categories, profiles, or dimensions.
- Increment MAJOR when consumers cannot safely interpret the content package.
- Change `schemaVersion` only when JSON structure/parser compatibility changes.

Quiz metadata and its manifest entry must contain the same quiz version and
status.

## Safety checklist

- Frame outcomes as a vibe or fun result, never scientific, psychological,
  medical, mental-health, or clinical assessment.
- Do not request medical history, exact finances, passwords, identity numbers,
  private messages, or other sensitive information.
- Keep every result positive, relatable, meme-friendly, and shareable.
- Do not fabricate sender identity or claim that entertainment results are facts.
- Review spelling, distinct answers, reference integrity, score coverage, and
  normalized duplicates before release.
