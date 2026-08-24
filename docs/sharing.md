# Result sharing

## Flow

```text
Result → Share Preview → generated PNG → Android Share Sheet or MediaStore
```

Both newly completed and historical results are addressed by stable result ID.
Historical cards use the immutable Room snapshot. If saving a new result fails,
the same snapshot is retained in a bounded process-local fallback; scoring is
never rerun for sharing.

## Models and text

`ShareCardData` is an Android-free domain model containing quiz/profile IDs,
display text, the existing match percentage, every dimension score, branding,
optional CTA, and optional share URL. `ShareCardUiModel` formats percentages
and selects the five highest dimensions, preserving source order for ties.

`ShareTextGenerator` combines localized templates with snapshot values. It is
short, dynamic, Unicode-safe, and uses entertainment language rather than
medical or psychological claims.

## Image generation

`ShareCardGenerator` is an abstraction consumed by `ShareResultViewModel`.
The Android implementation renders an opaque 1080 × 1350 (4:5) PNG using a
fixed VibeCheck palette. CPU rendering runs on `Dispatchers.Default`; cache and
PNG I/O run on `Dispatchers.IO`. Long titles, names, and descriptions have
bounded lines and ellipsis. At most five dimensions appear on the card.

The generated PNG itself is displayed by the preview, preventing visual drift
between preview and shared output. A result-based cache filename avoids
unnecessary regeneration. Files older than seven days are removed
opportunistically and active files are not deleted immediately after sharing.

## Storage and delivery

Temporary images live only under `cache/share_images/`. FileProvider exposes
that directory and nothing else. External consumers receive `content://` URIs,
read permission, and matching ClipData; `file://` is never used.

Sharing uses `Intent.ACTION_SEND`, `image/png`, dynamic text, and
`Intent.createChooser()`. No social-network SDK is present. Launch failures are
reported as a friendly UI message.

Save Image writes through MediaStore to `Pictures/VibeCheck`. The app supports
API 30 and newer, so no legacy storage permission or pre-scoped-storage branch
is necessary. Pending rows are finalized after success and removed after a
failed write.

## Quiz links

`ShareLinkProvider` delegates to the single domain `DeepLinkBuilder`, so every
new and historical result message ends with:

```text
vibecheck://quiz/{quizId}
```

The URL points to the quiz rather than a remotely hosted result. Android routes
it through onboarding when needed, then opens the local Quiz Detail. The card
CTA remains short; the clickable link lives in share text.

Phase 9 validates the builder/parser round trip for every manifest quiz, so
expanded content is shareable without per-quiz Kotlin changes.
