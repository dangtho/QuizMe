# Content architecture

## Source of truth

Bundled Vietnamese content lives only under
`data/src/main/assets/content/vi/`. The former monolithic catalog was removed.

```text
content/
├── schemas/content-schema.json
└── vi/
    ├── manifest.json
    ├── categories.json
    ├── profile_sets.json
    └── quizzes/<category>/<stable-quiz-id>.json
```

`manifest.json` is the package index. It declares `schemaVersion`,
`contentVersion`, locale, shared-document paths, and every quiz file. Quiz,
question, answer, category, dimension, profile, and profile-set IDs remain
stable across editorial updates.

## Runtime pipeline

```text
Asset ContentReader
  → ManifestContentLoader
  → ContentBundleDto
  → ContentValidator
  → explicit DTO-to-Domain mapping
  → cached QuizRepository
  → use cases and presentation
```

The loader performs file IO and strict Kotlinx Serialization parsing on an IO
dispatcher. The validator returns `Valid` or structured errors containing a
content ID, location, error code, and safe message. Only a completely valid
bundle reaches runtime mapping and cache. Production maps failures to typed
catalog errors instead of exposing parser exceptions.

## Versions and publication

- `schemaVersion = 1` defines JSON compatibility.
- `contentVersion = 1.1.0` identifies this editorial package.
- MAJOR means incompatible content/schema expectations, MINOR adds content,
  and PATCH fixes wording or metadata without changing stable identity.
- Quiz files have their own semantic version, repeated in the manifest so
  mismatched imports fail validation.
- `PUBLISHED` content is visible. `DRAFT` and `ARCHIVED` map to hidden runtime
  status and are not shown to normal users.

`ContentVersionProvider` prepares local-versus-future-source comparison without
adding networking or a migration engine.

## Catalog

The package contains 20 quizzes and 145 questions across Personality,
Relationship, Lifestyle, Food, Developer, Anime, Survival, Money, Social, and
Fun. The original 12 quiz IDs and all scoring inputs are preserved. Eight new
quizzes follow the current 10-question/four-answer authoring standard.

Legacy bundled quizzes retain their existing five-question/three-answer format
to preserve scoring behavior. Runtime validation therefore accepts at least
five questions and three to four answers, while the release gate explicitly
requires new Phase 9 content to contain 10–15 questions with four answers.

See [content-authoring.md](content-authoring.md),
[content-schema.md](content-schema.md), and
[content-validation.md](content-validation.md).

## Future sources and localization

The Domain repository mentions neither JSON nor Android assets. A later phase
can add `RemoteContentDataSource → parse → validate → cache → repository`
without changing feature screens or scoring. No remote source or cache exists
in Phase 9.

Vietnamese uses `content/vi`. Future locales can add parallel `content/en`,
`content/ja`, or other directories with their own manifest and content release.
Locale selection and translated content are intentionally deferred.
