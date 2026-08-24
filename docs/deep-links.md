# Quiz deep links

## Supported formats

The canonical, Android-registered format is:

```text
vibecheck://quiz/{quizId}
```

`DeepLinkBuilder` is the only production source for quiz links. `DeepLinkParser`
also understands `https://vibecheck.app/quiz/{quizId}` so the domain contract is
ready for a future migration, but Android App Links are not registered because
there is no verified production website yet.

Quiz IDs accept 1–100 ASCII letters, digits, dots, underscores, or hyphens and
must start and end with a letter or digit.
Queries, fragments, credentials, ports, empty IDs, and extra path segments are
rejected. Repository lookup remains the final existence check.

## Routing

```text
ACTION_VIEW → MainActivity → StartupViewModel → DeepLinkParser
            → PendingDeepLinkAction → Navigation Compose
            → Quiz Detail(DEEP_LINK) → local QuizRepository
```

MainActivity forwards `Intent.dataString` and contains no quiz lookup. On a cold
start, navigation waits for the onboarding preference and NavHost. On a warm or
background start, `singleTop` delivers `onNewIntent`. Actions carry one-shot
tokens and are cleared after navigation. If several links arrive before UI
consumption, the latest valid target wins; an invalid link does not erase a
valid link waiting behind onboarding.

The pending type, target ID, and token use `SavedStateHandle`, allowing Activity
recreation without permanently storing link attribution. Opening a link while a
Quiz Detail is already visible replaces that detail instead of stacking another.

## Errors and offline behavior

Malformed VibeCheck links return Home and show a friendly message. A syntactically
valid but unknown quiz opens the normal local not-found state with “Quiz này chưa
có trên thiết bị” and an Explore action. Bundled quizzes load completely offline;
no network fallback or download is attempted.

Phase 9 regression tests build and parse the canonical link for every
manifest-listed quiz. A newly authored valid quiz therefore becomes deep-link
and share-link compatible without navigation changes.

Future HTTPS App Links require a real domain, HTTPS intent filter with
`android:autoVerify`, and a valid `assetlinks.json`. Those steps are deferred.
