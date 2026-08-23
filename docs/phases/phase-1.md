# Phase 1 — App Shell + Design System

## Goal

Deliver a credible, reusable VibeCheck UI foundation without adding quiz
content infrastructure or quiz business behavior.

## Delivered

- One application-level Material 3 scaffold and snackbar host
- Home, Explore, and Profile navigation with state-preserving bottom tabs
- Future destination contracts without placeholder navigation entries
- Light, dark, and system theme modes
- Centralized palette, semantic colors, typography, shapes, and spacing
- Accessible reusable buttons, dialog convention, loading, error, and empty states
- Featured quiz, category chip, quiz preview card, and section header components
- Responsive Home screen and polished Explore/Profile placeholders
- Presentation-only, resource-backed preview content for shell development
- Component, screen, ViewModel, theme, and navigation test foundations

## Architecture constraints

Phase 1 changes are limited to `:app`, `:core`, and `:features`. `:domain` and
`:data` retain the Phase 0 contracts and implementations. Preview content is
not a repository, database, network source, or production quiz definition.
Composables render immutable UI state and emit callbacks; they contain no quiz
or scoring rules.

## Deferred to Phase 2 and later

- Quiz catalog and content model
- JSON/database/network sources
- Generic quiz, scoring, and result engines
- Gameplay, results, search, favorites, history, sharing, authentication, and backend

Phase 2 must support many quizzes through data and generic UI rather than a
separate screen for every quiz.
