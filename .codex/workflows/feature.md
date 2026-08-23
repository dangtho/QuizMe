# QuizeMe Feature Workflow

Use this workflow for one approved, bounded feature. A feature task must not
silently perform the physical module migration; use
`architecture-migration.md` for that work.

## 1. Inspect and analyze

Read:

- `AGENTS.md`
- `docs/product/` and the active phase document
- `docs/architecture/architecture.md`
- Gradle settings/build files, related source, and tests
- staged and unstaged Git diffs

Identify current behavior, acceptance criteria, owning layer/module, reusable
components, risks, and explicit out-of-scope items. Do not modify files yet.

If the feature requires target modules that have not been created, stop the
feature plan and propose the dedicated architecture migration first.

## 2. Product and content

Read `.codex/agents/product-content.md` when the feature affects user flow,
quiz text, results, result cards, or sharing.

Produce requirements, states, acceptance criteria, edge cases, tone/safety
constraints, and content-contract implications. This output becomes an input
to architecture and testing.

## 3. Quiz domain

Read `.codex/agents/quiz-engine.md` when the feature affects quiz definitions,
sessions, answers, scoring, or result selection.

Define pure domain contracts, invariants, deterministic behavior, tie-breaking,
invalid-input handling, and a test matrix before implementation.

## 4. Architecture

Read `.codex/agents/architect.md` and produce an architecture plan that names:

- Current phase and architecture state
- Every module/package and file to create or modify
- Compile-time dependencies and runtime call flow
- Domain contracts and data mappings
- Navigation and state ownership
- Necessary dependencies with justification
- Testing strategy, risks, and implementation order

Ordinary feature work must follow the current documented architecture. It must
not create a partial or hidden multi-module migration.

## 5. Approval gate

Before implementation, verify that the plan is already authorized by the user
request. Ask for direction when it introduces a material architecture change,
new external system, sensitive product decision, or broader scope.

## 6. Implementation

Read `.codex/agents/android-developer.md` and implement the smallest approved
change in ownership order:

1. Domain contracts and behavior
2. Data implementation, if required
3. Reusable core infrastructure, only if genuinely shared
4. Feature MVVM and Compose presentation
5. App-level composition/navigation integration

Preserve unrelated changes. Do not add Hilt, Room, Retrofit, DataStore, or a
backend unless the approved feature requires it.

## 7. Testing

Read `.codex/agents/tester.md`. Add behavior-focused tests to the owning layer
or module, including success, empty, failure, retry, and relevant edge cases.

Run targeted tests first, then:

```shell
./gradlew test
./gradlew lint
./gradlew assembleDebug
```

For Compose UI changes:

- If a device/emulator is connected, run `./gradlew connectedDebugAndroidTest`.
- Otherwise run `./gradlew assembleDebugAndroidTest` and report compile-only
  instrumentation verification.

## 8. Review

Read `.codex/agents/reviewer.md`. Review without modifying files. Confirm:

- Correctness, acceptance criteria, and phase scope
- Architecture and dependency direction
- Product/content safety and deterministic behavior when applicable
- Loading/content/empty/error/retry behavior
- Accessibility, performance, lifecycle, and Compose state handling
- Meaningful tests and absence of unrelated changes

The reviewer returns severity-ranked findings and `APPROVED` or
`CHANGES REQUIRED`.

## 9. Fix and re-verify

The Android Developer fixes confirmed findings in their owning layer/module.
Rerun affected tests and checks, then repeat review until no blocking finding
remains.

## 10. Final report

Inspect final staged and unstaged diffs. Report:

- Implemented behavior
- Architecture/modules affected
- Tests and checks run, with results
- Instrumentation tests executed or compile-only
- Files changed
- Remaining issues and deferred work

Do not create a Git commit unless explicitly requested.
