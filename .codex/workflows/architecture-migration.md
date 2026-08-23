# Physical Module Migration Workflow

Use this workflow only for the explicitly approved migration from Phase 0's
single `:app` module to physical Clean Architecture modules. Do not combine it
with quiz gameplay or another product feature.

## Target

```text
:app      -> :features, :data, :core
:features -> :domain, :core
:data     -> :domain
:domain   -> none
:core     -> none
```

Responsibilities and exceptions are defined in `AGENTS.md` and
`.codex/agents/architect.md`.

## 1. Baseline

- Read all applicable instructions and architecture/phase docs.
- Inspect Git status and both staged and unstaged diffs.
- Run existing unit tests, lint, and debug build.
- Inventory every source/resource/test and its future owner.
- Record the existing dependency graph and Android/Kotlin requirements.

Do not migrate if the baseline cannot be understood or unrelated work would be
overwritten.

## 2. Migration plan

The Architect specifies:

- Module plugin type and namespace
- Source/resource/test moves
- Exact project dependencies
- Dependency ownership and version-catalog changes
- Composition-root wiring
- Test-task mapping
- Incremental build order and rollback-safe checkpoints

The migration must not introduce Hilt, Room, Retrofit, DataStore, gameplay,
scoring, backend behavior, or unrelated redesign.

## 3. Implement incrementally

Recommended order:

1. Create and register `:domain`; move pure Kotlin contracts/models/tests.
2. Create `:core`; move design system and shared navigation primitives.
3. Create `:data`; move repository implementations and their tests.
4. Create `:features`; move Home MVVM, Compose, and feature tests.
5. Reduce `:app` to activity, app navigation composition, and dependency wiring.
6. Remove old package copies only after each new owner compiles.

Do not leave duplicated implementations or temporary forbidden dependencies.

## 4. Verify boundaries

- Inspect Gradle dependencies for every module.
- Confirm `:domain` has no Android or project-module dependency.
- Confirm `:features` does not depend on `:data`.
- Confirm `:data` does not depend on `:core`, `:features`, or `:app`.
- Confirm `:app` contains no feature business logic.
- Search for stale packages and duplicate resources.

## 5. Test and build

Run module-targeted tests during migration, then:

```shell
./gradlew test
./gradlew lint
./gradlew assembleDebug
./gradlew assembleDebugAndroidTest
```

Run `connectedDebugAndroidTest` only when a device/emulator is available.

## 6. Review and report

The Reviewer checks correctness, physical boundaries, test ownership,
dependency graph, duplicate/stale code, and scope. Fix all blocking findings
and rerun verification.

Mark the target architecture as implemented in
`docs/architecture/architecture.md` and the active phase document only after
the code matches it. Report all moved files, module dependencies, tests, build
results, limitations, and remaining issues. Do not commit unless explicitly
requested.
