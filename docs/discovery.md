# Discovery

Home presents the 20-quiz, 10-category offline catalog through Featured,
Categories, Continue, Recently Viewed, For You, Because You Liked, Recently Played, Trending,
New, and optional Favorites sections. Empty sections are omitted. New users
receive useful editorial/local fallbacks without a misleading personalized label.

Search and Category screens use the same reusable quiz cards and always navigate
through stable IDs to the shared Quiz Detail. Favorite state is observed from
the Phase 5 Room repository, so Home, Search, Category, Detail, and Favorites
converge on one source of truth.

Phase 10 adds deterministic, explainable recommendations using only bounded
local aggregate opens, completions, current favorites, explicit searches, and
timestamps. It adds no AI/ML, backend, remote analytics, user account, or global
popularity claim. See [recommendation.md](recommendation.md) and
[discovery-architecture.md](discovery-architecture.md).

Phase 9 sources status, featured state, tags, timestamps, display order, and
editorial ranking metadata from manifest-listed JSON files. Screens and use
cases discover additions through `QuizRepository`; no quiz ID or per-category
quiz list is embedded in presentation.
