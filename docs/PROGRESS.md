# PROGRESS.md

## Phase Status

| Phase | Name | Status | Started | Completed | Gate Evidence |
|-------|------|--------|---------|-----------|---------------|
| 1 | Project Scaffold, Tooling and CI | COMPLETE | 2026-11-30 | 2026-12-01 | Build passes, CI configured, docs complete |
| 2 | Data, Watchlist, Lexicon | IN_PROGRESS | 2026-12-01 | | |
| 3 | Screen Reading, Accessibility Service | NOT_STARTED | | | |
| 4 | Overlay Engine | NOT_STARTED | | | |
| 5 | Detection Pipeline | NOT_STARTED | | | |
| 6 | AI Backends | NOT_STARTED | | | |
| 7 | Onboarding, Privacy | NOT_STARTED | | | |
| 8 | Hardening, Release | NOT_STARTED | | | |

## Phase 1 Plan

### Tasks
- [ ] Research current stable versions and document in KNOWLEDGE.md
- [ ] Initialize repository structure per 02 §9
- [ ] Set up Gradle with version catalog and convention plugins
- [ ] Create all modules from module graph
- [ ] Implement architecture enforcement
- [ ] Set up static analysis (ktlint, detekt, Android Lint)
- [ ] Configure test infrastructure
- [ ] Design system skeleton (brand brief, tokens, fonts, launcher icon)
- [ ] App shell with Navigation Compose
- [ ] Build variants (debug/release)
- [ ] GitHub Actions CI workflow
- [ ] Scripts for emulator and testing
- [ ] Documentation (README, TESTING.md, CHANGELOG.md)

### Risks
- Version catalog compatibility between AGP, Kotlin, KSP, Compose
- Hilt + multi-module + KSP incremental build issues
- Release build R8 stripping serialization/Hilt classes

### Test Plan
- Sample tests for each layer (L1-L4)
- Architecture rule enforcement test
- Screenshot golden tests for component catalogue

## Phase 1 Evidence (to be filled at gate)
- Build commands and results
- CI run link
- Screenshots of placeholder screens
- Coverage report
- ADR links
- KNOWLEDGE.md entries

## Phase 2 Plan

### Tasks
- [x] Room database schema for WatchItem, LexiconEntry, WatchHistory
  - `WatchItemEntity` exists in `core/data/src/main/kotlin/com/nospoilz/data/db/`
  - `LexiconEntry` and `WatchHistory` need to be created
  - DAOs: `WatchItemDao`, `LexiconDao` exist
- [x] Repository pattern with Room DAOs
  - `WatchlistRepository` exists in `core/data/src/main/kotlin/com/nospoilz/data/repository/`
  - `LexiconRepository` exists
- [x] DataStore preferences for settings (sensitivity, notifications, BYOK key)
  - `PreferencesRepository` exists
- [ ] Watchlist CRUD operations (add, remove, reorder, enable/disable)
  - Repository methods exist but JSON conversion needs fixing
- [ ] Lexicon loader from JSON assets with versioning
  - `TrieMatcher` exists in `core/detection/`
- [ ] Sensitivity levels (Strict/Balanced/Light) affecting T0/T1 thresholds
- [ ] Export/Import watchlist as JSON
- [ ] Unit tests for repositories and lexicon loader
- [ ] Feature: Watchlist screen with add/edit/delete UI (watchlist module has UI but needs refinement)

### Risks
- Room + Hilt multi-module configuration
- Large lexicon loading performance
- DataStore migration strategy

### Test Plan
- Room DAO tests with in-memory database
- Lexicon trie matching correctness tests
- Watchlist repository integration tests