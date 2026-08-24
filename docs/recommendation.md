# Local recommendation system

## Architecture and inputs

Phase 10 recommendations are pure, deterministic Domain calculations. The
engine receives the validated local catalog, bounded aggregate signals, a
clock value, count, and discovery context. It never accesses Android,
DataStore, Room, Compose, navigation, or a network.

Signals are intentionally small and non-sensitive:

- Quiz Detail open: weak, capped interaction.
- Quiz completion: medium/strong interaction recorded at session completion.
- Current favorite state: strongest category signal; toggling does not create
  an unlimited counter.
- Explicit search submission: temporary weak boost for the top matching
  quiz/category, capped at two.
- Last open, completion, favorite change, and search timestamps provide recency.

Room remains the source of truth for Favorites and History. Discovery DataStore
does not duplicate result snapshots or favorite lists; its favorite Boolean is
only an aggregate recommendation input updated after the Room operation succeeds.

## Scoring and weights

`RecommendationWeights` is the single source for all coefficients:

| Signal | Weight |
|---|---:|
| Current favorite | 5.0 |
| Completion, up to 3 | 3.0 each |
| Open, up to 3 for scoring | 0.75 each |
| Search, up to 2 | 0.35 each |
| Same category in similarity | 5.0 |
| Shared tag in similarity | 2.0 each |
| Normalized editorial trending | 1.5 |
| Normalized editorial popularity | 1.0 |
| Fresh content bonus | 1.25 |
| Already-completed candidate penalty | 4.0 |
| Repeated-category selection penalty | 3.0 |

Category affinity is the sum of each category's decayed favorite, completion,
open, and search contributions. Candidate score adds category affinity, a
small tag-affinity contribution, normalized content metadata, and freshness,
then subtracts the completion penalty. Numeric scores never leave Domain or
appear in UI.

Recency uses deterministic buckets: 0–7 days = 1.0, 8–30 = 0.6, 31–90 =
0.35, and older = 0.15. Future timestamps are treated as current. This keeps
the formula explainable without a fragile continuous model.

## Personalization, diversity, and exploration

Personalized Home appears after two meaningful interactions. A completion and
favorite each count; an interacted quiz contributes one open signal. Searches
influence ranking but do not by themselves unlock personalization.

Ranking uses a greedy deterministic diversity pass. Each selected category
receives a 3.0 penalty for the next selection, preventing a long same-category
run while still allowing a genuinely strong affinity to win. A five-item Home
list reserves one slot (20%) for deterministic exploration, preferring a less
represented category and fresh content. There is no uncontrolled randomness.

New users do not see a misleading personalized label. Home falls back to
content-configured Featured, local Trending, New, Categories, and Explore.
Missing and hidden quiz IDs are filtered before scoring.

## Similar, Trending, and New

Similar quizzes require the same category or at least one shared tag. Same
category adds 5.0, each tag adds 2.0, and editorial popularity only breaks
relevant ties. The current quiz and hidden content are excluded.

Trending means local/editorial prominence, not global popularity. It combines
normalized bundled trending metadata with decayed opens, completions, and the
current favorite signal on this installation. UI says “Đang được yêu thích” or
“Nổi bật trên thiết bị này” and never claims a global user count.

New uses the content `createdAt` field, never file timestamps. Result and Quiz
Detail use same-category/tag similarity; Home uses broader personalization.
Search relevance is unchanged and remains the primary ranking for search.

## Persistence, privacy, and limitations

Preferences DataStore stores one versioned JSON snapshot of at most 50
aggregated quiz signals, ordered by last interaction. Open count is capped at
10, completion at 20, and search at 2. Deleted content needs no migration; its
signal is ignored and eventually falls out of the bounded set. Clearing app
data clears personalization. Nothing is uploaded or logged.

Incomplete question/answer sessions remain ViewModel-owned. The Home Continue
card therefore restarts the latest opened quiz whose open is newer than its
completion; it does not restore individual answers. Global popularity, user
accounts, social graph, AI/ML, remote analytics, and cloud sync are deferred.
