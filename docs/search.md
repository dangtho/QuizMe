# Offline search

Search runs entirely on the validated local quiz catalog. `SearchNormalizer`
trims input, lowercases it, collapses whitespace, decomposes Unicode diacritics,
removes combining marks, and maps Vietnamese `đ` to `d`. Thus `an uong` matches
`ăn uống` without maintaining language-specific copies in content.

Default relevance order is exact title, title prefix, title contains, tag,
category, then description. Popularity and stable quiz ID provide deterministic
ties. Popular, Newest, and Alphabetical sorts operate on the matched set.
Category and maximum-duration filters are Domain models and can be combined with
query and sort; difficulty is omitted because the catalog has no such field.

The UI debounces reactive local filtering by 300 ms. Only explicit submissions
become recent searches. Room stores at most eight unique normalized queries,
newest first, with remove and clear operations. Empty input is ignored.

A future server search may implement the repository boundary, but must preserve
normalization semantics, stable IDs, explicit states, and offline fallback.
