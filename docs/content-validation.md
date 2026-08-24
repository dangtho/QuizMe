# Content validation

## Pipeline

```text
manifest → strict parse all referenced files → ContentBundleDto
         → ContentValidator → Valid | Invalid(structured errors)
         → DTO mapping → cached repository content
```

`ContentValidationError` contains `contentId`, `location`, `errorCode`, and a
safe message. Codes distinguish unsupported schema, malformed version/ID,
missing values, duplicate identity/order/text, invalid references/ranges/status,
question/answer count, score coverage, and manifest mismatch.

## Rules

- Schema version is supported and all versions are semantic.
- Manifest IDs/files are unique and metadata matches each loaded quiz.
- Stable IDs and explicit order values are present and unique.
- Categories contain name, semantic icon, description, and resolvable ID.
- Quiz category/profile-set references resolve.
- Question IDs are globally unique; normalized text uses trim, lowercase, and
  collapsed whitespace for deterministic likely-duplicate detection.
- Answer IDs are globally unique; answers within a question have distinct text.
- Every answer contributes to known dimensions without duplicate mappings.
- Every profile rule references a known dimension and has valid inclusive
  percentages, target, and positive weight.
- Exactly one configured fallback covers 0–100 for every dimension.
- Every quiz declares one valid range per dimension and the range contains all
  theoretically reachable answer totals.
- Draft/archived content parses and validates but maps to hidden runtime status.

## Automated gate

`ContentValidationTest` reads the real manifest and every bundled file, then
fails the data unit-test suite for any parse or validation error. It also checks
the minimum 20-quiz catalog, all 10 categories, Phase 9 question/answer quality,
search/category behavior, and canonical deep-link round trips for every quiz.

Focused tests cover loader failures, DTO mapping, structured duplicate errors,
dangling references, profiles, fallback coverage, score ranges, repository
caching, versions, and typed runtime failures.

Development and CI fail the whole package when one bundled file is corrupt.
Production also fails the catalog atomically and shows the existing friendly
catalog error; it does not silently publish a partially valid release.
