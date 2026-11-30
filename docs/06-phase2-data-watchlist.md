# 06 — Phase 2: Domain Model, Storage, Watchlist and Lexicon

**Prerequisites:** Phase 1 complete.
**Goal:** the user can manage what they want protected, and the app stores everything locally with a validated, extensible lexicon format ready for detection (Phase 5).

## 1. Inputs
- 01 (FR-01, FR-02, FR-12, FR-15, definitions), 02 (modules, contracts), 03 (UI identity).

## 2. Tasks

1. **Research** (KNOWLEDGE.md): Room schema design and migrations, DataStore, kotlinx.serialization polymorphism and schema versioning, Unicode normalization on Android/JVM, text input best practices in Compose.
2. **Domain model in `:core:model` (pure Kotlin):** `WatchItem`, `Alias`, `Hashtag`, `Entity` (name, type: `CHARACTER|ACTOR|PLACE|OTHER`, `riskLevel: NEUTRAL|SPOILER_RISK`), `Sensitivity`, `WatchState`, `Lexicon`, `LexiconTitleEntry`, `SpoilerTermSet`, `Category`, `Decision`, `ReasonCode`, `PostKey`, `PostSnapshot`, `Verdict`, `AppId`. All immutable, validated at construction (non-blank, length caps, normalization applied).
3. **Lexicon format spec** (write `docs/LEXICON_FORMAT.md` and implement parser/validator):
   - JSON with `schemaVersion`, `lexiconVersion`, `generatedAt`, `languages`, `genericTerms` (spoiler-intent terms and phrases by language and by weight and category), `titles[]` (id, names, aliases, hashtags, entities with risk level, optional `factSheet` bullets that the AI tier may use, optional `releaseDate`).
   - Strict validation with helpful error messages; unknown fields ignored; incompatible `schemaVersion` rejected with a clear error.
   - Size caps (file size, term counts) to prevent abuse.
4. **Bundled starter lexicon:** generic spoiler-intent vocabulary in English plus transliterated Hindi and Telugu (as used in Roman script in social posts) covering concepts such as ending, twist, climax, interval/post-credit scene, "dies", "turns out", "leak", "reveal", "spoiler"; reaction-heavy phrases for Strict mode; negative/neutral terms (trailer, teaser, release date, tickets, booking, review without detail). Include **only fictional sample titles** for tests and demo. Document how terms were chosen; mark the lexicon as extensible.
5. **Room database** in `:core:data`: entities and DAOs for watch items (with aliases/hashtags/entities), feedback events (`REVEAL`, `NOT_A_SPOILER`, timestamp, watchItemId, score, tier, no content), verdict cache (key, verdict, expiry), stats counters. Exported schema JSON checked in; migration tests set up from v1.
6. **DataStore:** global settings (global pause, per-app enabled, default sensitivity, deep-scan toggle placeholder, AI backend choice placeholder, "checking" cover toggle, reduced motion override, diagnostics opt-in).
7. **Repositories** exposing `Flow`s: `WatchlistRepository`, `SettingsRepository`, `FeedbackRepository`, `LexiconRepository` (loads bundled lexicon, merges user-defined titles, exposes a compiled, versioned `WatchlistSnapshot` for detection with a monotonically increasing `watchlistVersion`).
8. **Import/export:** JSON export/import of watchlist and settings with versioning, preview-before-import, conflict handling (merge vs replace), and validation. Never export feedback content (there is none) or secrets.
9. **Delete all data:** one action clears Room, DataStore and caches, with confirmation.
10. **Optional lexicon updater (built, default OFF):** fetch a lexicon JSON from a user-configured static HTTPS URL using ETag/If-None-Match, validate before applying, atomic swap, keep last-known-good, never on mobile data unless allowed. The updater class exists and is tested with MockWebServer but is not reachable from the UI until Phase 7 adds the opt-in switch. No network client may be instantiated unless the opt-in is on (assert in tests).
11. **UI (`:feature:watchlist`, `:feature:settings`):**
    - Watchlist screen with empty state, list, search, add/edit sheet (name, aliases, hashtags, entities, release date, sensitivity), swipe or menu to mark seen/delete with undo, "Seen" tab with restore.
    - Smart assists that do not need network: suggest hashtag variants from the name (spacing/underscore/case), validate duplicates, warn about very short or very common aliases that would cause false positives.
    - Settings screen basics: per-app toggles (Instagram only for now), default sensitivity, data section (export/import/delete).
    - All UI follows the identity from Phase 1; screenshots for each state.
12. **View-models** with unit tests using Turbine; UI state modelled as sealed types; no business logic in composables.

## 3. Deliverables
- `:core:model` complete and fully unit-tested.
- Lexicon format doc, validator, bundled starter lexicon, tests with valid and invalid samples.
- Room schemas, migrations setup, repositories, DataStore settings.
- Watchlist and settings UI wired to real storage.
- Export/import and delete-all working.
- Tag `phase2-complete`.

## 4. Acceptance criteria
- [ ] FR-01, FR-02, FR-15 verified by tests (unit + UI) and a recorded manual walkthrough on emulator.
- [ ] Creating, editing, marking seen, restoring and deleting a watch item updates `watchlistVersion` and the compiled `WatchlistSnapshot` correctly (tests).
- [ ] Lexicon validator rejects: wrong schemaVersion, oversize files, empty titles, duplicate ids, malformed JSON; accepts valid files; error messages are user-readable (tests).
- [ ] Import round-trip: export then import yields an equal watchlist; merge and replace modes behave as specified (tests).
- [ ] Delete-all leaves no residual rows or settings (test).
- [ ] The updater never touches the network unless opted in and keeps last-known-good on any failure (tests with MockWebServer).
- [ ] Unicode handling: names/aliases with diacritics, Devanagari, Telugu, emoji and mixed scripts store and round-trip correctly (tests).
- [ ] Coverage thresholds from 04 §6 enforced and met.
- [ ] UI states (empty, populated, error, undo) screenshot-tested in light/dark and 1.5× font scale.

## 5. Tests required
L1 for models and validators; L2 for DAOs, migrations, repositories, view-models; L3 for screens; L5 for updater.

## 6. Pitfalls
- Over-broad aliases (e.g., a one-word common name) cause false positives: implement the warning and cap alias length minimums; document.
- Keep the compiled `WatchlistSnapshot` immutable and cheap to swap atomically; the detector will read it on a hot path.
- Do not store user's watch titles in logs.

## 7. Out of scope
Detection logic, accessibility, overlay, AI, onboarding consent screens.

## 8. Handoff
Report per 00 §8 with screenshots, coverage numbers, the lexicon doc, and sample export JSON (fictional data).
