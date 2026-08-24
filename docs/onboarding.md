# Onboarding

First launch shows three short pages: discover fun quizzes, receive a playful
result, and share it. Every page has an explicit Next action, an accessible page
indicator, and Skip. The last page uses “Let’s go.” The UI follows the existing
Material 3 design system and supports light, dark, and system themes.

Both Skip and completion call the same domain use case. The data implementation
writes `has_completed_onboarding = true` to Preferences DataStore. Only completion
is persisted; the current page remains local `rememberSaveable` state. Returning
users proceed directly to Home.

If launch includes a quiz deep link, `StartupViewModel` stores its validated
destination in `SavedStateHandle`. Onboarding appears first, and completion or
Skip then opens the target Quiz Detail rather than Home. A failed preference
write keeps onboarding visible with a retryable friendly error.
