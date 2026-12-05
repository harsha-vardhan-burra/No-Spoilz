# Architecture Decision Records (ADRs)

## ADR-01: Pure-Kotlin Detection Core
**Date**: 2026-11-30
**Status**: Accepted

### Context
The detection logic (text normalization, matching, scoring, tier orchestration) needs to be fast to test and reusable across platforms.

### Decision
Place all detection logic in `:core:detection` and `:core:model` modules with **zero Android dependencies**. Android-specific work (OCR, screenshot capture, AI backends) enters via interfaces implemented in Android modules.

### Consequences
- Fast JVM unit tests without Robolectric
- Clear separation of concerns
- Reusable for future platforms (iOS, desktop, server)
- Requires interface definitions for Android-specific capabilities

---

## ADR-02: Hilt with KSP for Dependency Injection
**Date**: 2026-11-30
**Status**: Accepted

### Context
Need a DI solution that works well with multi-module Android projects, supports Hilt entry points for the accessibility service, and integrates with KSP for fast annotation processing.

### Decision
Use Hilt (Dagger) with KSP annotation processor. Convention plugin `hilt.gradle.kts` applies Hilt to modules that need it.

### Consequences
- Standard Android DI, well-supported
- KSP faster than KAPT
- Test modules can use `@InstallIn(TestComponent::class)` for test doubles
- Multi-module support via component hierarchy
- Build complexity: KSP incremental issues possible

---

## ADR-03: Accessibility Service for Reading and Overlay
**Date**: 2026-11-30
**Status**: Accepted

### Context
Need to read other apps' on-screen content and draw overlays on top of them without root.

### Decision
Use `AccessibilityService` with:
- `packageNames` restricted to allowlist (Instagram v1)
- Event types: `TYPE_WINDOW_CONTENT_CHANGED`, `TYPE_WINDOW_STATE_CHANGED`, `TYPE_VIEW_SCROLLED`
- `FLAG_RETRIEVE_WINDOW_CONTENT`, `FLAG_REPORT_VIEW_IDS`
- `takeScreenshot()` for media analysis (minSdk 30)
- **NOT** declaring `android:accessibility-tool="true"` flag

### Consequences
- Only non-root mechanism for cross-app content reading + overlay
- Google Play policy obligations: prominent disclosure, explicit consent, narrow scope
- Restricted settings friction for sideloaded installs (Android 13+)
- OEM battery optimizations may kill service
- Must fail open on any crash

---

## ADR-04: Tiered Detection, AI Last
**Date**: 2026-11-30
**Status**: Accepted

### Context
Detection must be fast, battery-efficient, privacy-preserving, and low-cost.

### Decision
Four-tier pipeline:
- **T0**: Text match (exact/fuzzy titles, aliases, hashtags, entities) - synchronous, <5ms
- **T1**: Spoiler lexicon scoring - synchronous, <10ms
- **T2**: Media analysis (OCR + perceptual hash) - async, budgeted
- **T3**: AI classification (Gemini Nano or BYOK) - async, strictly budgeted

Early exit when confident. "Checking…" cover for suspect posts awaiting heavier tiers.

### Consequences
- Low latency for common cases
- AI costs controlled by budget
- Privacy: most posts never leave device
- Complexity: tier orchestration, cache invalidation

---

## ADR-05: Local-First, BYOK for Cloud AI
**Date**: 2026-11-30
**Status**: Accepted

### Context
Zero recurring cost requirement (Hard Constraint #1).

### Decision
- Default: on-device only (T0-T2, Gemini Nano when available)
- Optional: User supplies own Gemini API key for cloud classification
- No developer backend, no managed keys, no telemetry
- Free tier limits are user's responsibility

### Consequences
- Zero cost for developer
- User setup friction for cloud AI
- Free tier limits vary, not guaranteed
- Must gracefully degrade when budget exhausted or key invalid

---

## ADR-06: Per-Post Overlay Windows
**Date**: 2026-11-30
**Status**: Accepted

### Context
Overlay must cover spoiler posts without blocking interaction with other content.

### Decision
Create one `WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY` window per covered post, positioned at post bounds, following scroll.

### Consequences
- Touches outside covered posts pass through naturally
- More windows to manage (pooling needed)
- Complexity: window lifecycle, bounds tracking, Z-order
- Alternative (single full-screen window) would block all touches

---

## ADR-07: Opaque Scrim as Default Cover
**Date**: 2026-11-30
**Status**: Accepted

### Context
Overlay must be a true cover that doesn't leak content shapes/colors.

### Decision
Default cover: fully opaque (≥96%) scrim in brand primary color. Backdrop blur as optional enhancement where supported (Android 12+ `RenderEffect`).

### Consequences
- Guaranteed content hiding on all devices/versions
- Blur is progressive enhancement
- Design must work with solid scrim first
- Brand color visible on every cover

---

## ADR-08: No Face/Person Identification
**Date**: 2026-11-30
**Status**: Accepted

### Context
Hard Constraint #3: No facial recognition or identification of real people.

### Decision
Never use face detection, recognition, or person identification. "People shown" inferred only from captions, hashtags, usernames, on-screen text. Image-only posts with no text signal rely on optional deep-scan AI mode with strict prompt guards.

### Consequences
- Ethical compliance
- Play policy compliance
- Reduced detection capability for pure image posts without text
- AI prompts must explicitly forbid person identification

---

## ADR-09: FakeFeed Test App for E2E
**Date**: 2026-11-30
**Status**: Accepted

### Context
Need deterministic automated tests without logging into real social apps.

### Decision
Build `:testing:fakefeed` - a debug-only app that renders a scrolling list of posts shaped like a social feed, built from JSON scenario files with fictional content. Declares expected outcomes per post.

### Consequences
- Deterministic CI-testable e2e scenarios
- No real account credentials needed
- Exercises same AppPack segmentation logic
- Ground-truth bounds for overlay alignment assertions
- Must maintain fidelity to real app structure

---

## TODO-01: Balanced Sensitivity Scoring Overlap (deferred tuning)
**Date**: 2026-12-05
**Status**: Open — deliberate deferral

### Finding
Unit testing Step 5 surfaced a scoring overlap at `Balanced` sensitivity: with
`hasTitleMatch = true`, `SpoilerScorer.decide()` maps scores in `[0.49, 0.7)` to
`Checking` while the plain threshold is `0.5`, so a band of scores overlaps the
`Safe`/`Checking` boundary in a way that may surprise (e.g. a 0.5 post flips
between `Safe` and `Checking` depending solely on whether a title matched).
Current weights (TITLE=1.0, ALIAS=0.7, HASHTAG=0.6, ENTITY=0.5, term boost ×0.5,
cap 1.0) and the `Checking`-window bounds were left **untouched**.

### Decision
Keep the current weights until we have real sample posts to evaluate against.
Tune thresholds/weights deliberately in a dedicated pass, guided by precision/
recall on captured samples rather than intuition.

### Follow-up
- Collect representative sample posts (with ground-truth labels) during live
  capture work (Phase 3+).
- Revisit `decide()` boundaries + weights in one scoring-tuning change with
  before/after test fixtures.