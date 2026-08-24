# Discovery architecture

## Runtime flow

```text
HomeViewModel
  ↓ GetDiscoveryHomeUseCase
QuizRepository + DiscoveryRepository + FavoriteRepository + QuizResultRepository
  ↓ validated catalog + aggregate signals + Room favorites/history
RecommendationEngine
  ↓ DiscoveryHome / DiscoverySection / Recommendation
presentation mapper + RecommendationReasonFormatter
  ↓ immutable HomeUiState
Compose sections and reusable quiz cards
```

Domain owns ranking, filtering, personalization threshold, diversity,
exploration, and section order. The ViewModel resolves stable recommendation
quiz IDs against the catalog and maps reason enums to localized UI text.
Composables only render state and emit stable IDs.

## Home sections

Sections are emitted only when useful, in this order: Continue, Recently Viewed,
For You, Because You Liked, Recently Played, Trending, New, and Favorites. Featured and
Categories remain catalog-driven anchors. A new user receives Featured,
Trending, New, Categories, and Explore without a false personalized label.

`DiscoverySection` contains a stable ID, type, recommendation items, and an
optional anchor category. “Vì bạn thích …” appears only when an actual favorite
or completion supplies an anchor. `RecommendationReasonFormatter` converts
reason enums into entertainment-focused strings and does not expose scores.

Recommendation cards use stable keys, horizontal lists, bounded text,
Material 3 design tokens, a clear click action, and existing favorite controls.
Dark mode is inherited from the app theme.

## Event flow and recomputation

```text
Quiz Detail loaded once → RecordQuizOpenedUseCase → aggregate DataStore
QuizSession completes   → RecordQuizCompletedUseCase → aggregate DataStore
Favorite Room succeeds  → favorite tracking update → aggregate DataStore
Search explicitly sent  → weak search update → aggregate DataStore
                                         ↓ Flow
                                Home recomputes once per change
```

Quiz Detail guards retries so an open is recorded once per ViewModel/navigation
instance. Quiz completion guards repeated Finish actions. The favorite
operation remains authoritative even if optional discovery tracking fails.
No calculation runs on Compose recomposition.

Quiz Detail and Result request `GetSimilarQuizzesUseCase` and render up to four
related cards after the primary content. Deep links continue to open the exact
quiz and sharing still uses the canonical link builder; neither depends on the
recommender.

## Failure and offline behavior

All inputs are local. Content is cached by the Phase 9 repository, history and
favorites use Room, and aggregate signals use DataStore. Hidden, deleted, or
unknown IDs are filtered. Optional tracking and related-content failures do not
block Quiz Detail, completion, Result, search, favorites, or deep links. The
basic catalog remains the Home fallback.
