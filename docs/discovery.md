# Discovery

Home presents the 20-quiz, 10-category offline catalog through Featured, Categories, Trending,
Popular, New, and an optional Favorites section. Featured uses `QuizStatus`;
Trending and Popular sort non-negative editorial scores; New sorts the ISO-8601
content timestamp. These labels describe VibeCheck content ranking and are not
global, real-time, or user-count analytics.

Search and Category screens use the same reusable quiz cards and always navigate
through stable IDs to the shared Quiz Detail. Favorite state is observed from
the Phase 5 Room repository, so Home, Search, Category, Detail, and Favorites
converge on one source of truth.

AI or behavioral recommendations are intentionally deferred. The current local
catalog does not contain enough user signals to label a section as personalized
without misleading users.

Phase 9 sources status, featured state, tags, timestamps, display order, and
editorial ranking metadata from manifest-listed JSON files. Screens and use
cases discover additions through `QuizRepository`; no quiz ID or per-category
quiz list is embedded in presentation.
