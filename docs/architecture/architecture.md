# Architecture

## Approach

The app uses Kotlin, Jetpack Compose, Material 3, Clean Architecture, and MVVM.
Phase 0 established physical Gradle boundaries; Phase 1 adds the application
shell and reusable design system without changing those boundaries.

```text
Android composition root
  ├── presentation ──depends on──→ domain
  └── data ──────────implements──→ domain contracts

domain ──depends on──→ Kotlin and kotlinx.coroutines only
```

This realizes the product's presentation/domain/data flow without making the
domain layer depend on data implementations. Dependency inversion keeps UI
independent of whether content eventually comes from JSON or an API.

## Module dependency graph

```text
:app      -> :features, :core
:features -> :domain, :core
:data     -> :domain
:domain   -> no project modules
:core     -> no project modules
```

- `:app` owns bootstrap, top-level navigation composition, and dependency
  wiring only.
- `:core` owns reusable design-system and cross-cutting Android/UI code.
- `:domain` is pure Kotlin and owns models, repository contracts, and use cases.
- `:data` owns repository implementations, sources, source models, and mappers.
- `:features` owns Compose, ViewModels, UI state/events, and feature navigation.

`:app` will add a dependency on `:data` when an approved feature needs runtime
repository composition. Phase 1 does not retain that dependency solely for
placeholder content.

The first `:features` module may split by feature later when build scale or
ownership justifies it. `:data` does not depend on the UI-oriented `:core`.

## Module ownership

- `:app`: activity, application composition, and top-level navigation host.
- `:core`: reusable Material 3 design-system primitives.
- `:features`: Composables, UI state, interaction, and ViewModels.
- `:domain`: framework-independent models and repository contracts.
- `:data`: repository implementations and source coordination.

## UI application shell

`MainActivity` only starts `VibeCheckApp`. The root applies `VibeCheckTheme`,
creates one app-level scaffold and snackbar host, and mounts the centralized
Navigation Compose host. Home, Explore, and Profile are top-level destinations;
bottom navigation uses save/restore state and single-top behavior.

Contracts for Quiz Detail, Quiz Player, Result, History, Favorites, Search,
and Settings are reserved centrally but are not registered until their phases
provide real screens. This avoids empty destinations and quiz-specific UI.

The `:core` design system owns Material color schemes, typography, shapes,
spacing, semantic success/warning/info colors, buttons, dialog conventions,
and loading/error/empty states. Feature screens consume these primitives and
do not define competing themes.

## Runtime flow

Phase 1 Home presentation uses explicitly labeled preview content to exercise
the shell. That content is resource-backed, has no repository/network/database
access, and is not a production quiz source. In future phases, a ViewModel will
turn domain use-case output into immutable UI state while keeping the generic
quiz UI independent of the eventual JSON or API source.

## Boundaries

- Composables contain no scoring, result selection, persistence, or content.
- Presentation does not import Room, Retrofit, DataStore, or concrete data
  repositories.
- Domain contains no Android or Compose types.
- Data maps source representations into domain models.
- Exceptions become explicit error states; they are never silently swallowed.

## Decisions deferred

Dependency-injection framework, database, HTTP client, JSON parser, and scoring
abstractions will be selected only when an approved phase needs them. Hilt,
Room, Retrofit, and DataStore are not baseline requirements.

The physical module migration was completed during Phase 0. Phase 2 may add a
content model and catalog behind domain contracts; it must not create one UI
screen per quiz. Future project-wide boundary changes remain dedicated
architecture tasks.
