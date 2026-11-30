# 08 — Phase 4: Overlay Engine

**Prerequisites:** Phases 1–3 complete.
**Goal:** given verdicts (initially forced/mocked), draw an opaque cover exactly over the spoiler post, keep it aligned during scrolling, let the user reveal it or mark it "not a spoiler", and never leave stuck or orphaned overlays.

## 1. Inputs
- 01 (FR-06, FR-07, NFR-03/04/06/07), 02 (ADR-06, ADR-07), 03 §4 (overlay design is authoritative for visuals).

## 2. Tasks

1. **Research** (KNOWLEDGE.md): accessibility overlay window type and flags; hosting Compose inside a service-owned window (lifecycle/saved-state owners); touch handling and pass-through rules for non-focusable windows; window insets and cutouts; `WindowManager.updateViewLayout` performance; cross-window blur support and caveats; behaviour on multi-window, foldables, and orientation change.
2. **OverlayManager in `:core:screen`:**
   - Input: a stream of `OverlayCommand`s (cover post key at bounds with content; update bounds; remove; clear all).
   - One lightweight window per covered post (pooling and reuse), sized exactly to the post bounds (clipped to visible screen), not focusable, positioned with layout params updates.
   - Compose cover content from `:core:designsystem` (cover, compact pill, checking) selected by size rules in 03 §4.
3. **Touch model:** the cover consumes taps on its own buttons; **scroll and swipe gestures must still reach the underlying app** in the areas outside the covered post and, as far as the platform allows, inside the cover. Investigate on emulator and a real device which flag combination achieves "buttons clickable, everything else passes through"; if the platform cannot do both inside one window, use a split design (small clickable button windows above a non-touchable cover window) and record the ADR. Verify that a user can scroll the feed by dragging on a covered post (acceptance below).
4. **Tracking during scroll:** on scroll events, reposition overlays using the latest snapshots or refreshed node bounds, throttled to display refresh rate; if a post's node disappears, remove its cover immediately; if bounds cannot be trusted (stale), hide the cover rather than leave it misaligned (fail open with a quick fade-out) and re-show when fresh bounds arrive. Prevent cover flicker with hysteresis.
5. **State machine per post key:** `UNKNOWN → CHECKING → COVERED → REVEALED` (and `SAFE`). Transitions are pure and unit-tested in a pure-Kotlin reducer (put in `:core:detection` or a small pure module, decide via ADR). Revealed state persists for the session for that key; "Not a spoiler" records feedback and marks SAFE for that key.
6. **Actions:** Reveal (this post), Not a spoiler (feedback event to repository), optional "Cover again" after reveal (if designed in 03), long-press or secondary action to open NoSpoilz settings for that watch item (optional).
7. **Lifecycle safety:** remove all overlays when: leaving the allowlisted app, screen off, global pause, service disconnect, orientation change (rebuild), low-memory trim, any uncaught error in the overlay layer (wrap with a supervisor; fail open). Add a watchdog that clears overlays if no valid snapshot has been received for a threshold while an overlay exists.
8. **Accessibility of the overlay:** TalkBack announcements per 03 §4; do not steal accessibility focus aggressively; ensure the reveal action is reachable with TalkBack and switch access; announce "revealed".
9. **Debug tools:** "Force COVER on next post" toggle and "Cover all posts" mode in Diagnostics (debug); overlay bounds outlines toggle for alignment debugging.
10. **Visual verification:** golden screenshot tests for all overlay states and sizes (tall, square, wide, short pill), light/dark, 1.0× and 1.5× font scale, long and multilingual titles, reduced motion.
11. **Checking cover policy:** implement the optional "Checking…" cover for undecided suspect posts (setting from Phase 2), with a maximum display time (default 800 ms) after which the post is shown if still undecided (fail open); later phases will feed real decisions.

## 3. Deliverables
- OverlayManager, state reducer, composable covers integrated with the design system.
- Debug forcing tools.
- L4 tests with FakeFeed and forced verdicts.
- Golden screenshots and a short screen recording (or frame sequences) of cover alignment during scroll.
- ADRs for window strategy and touch model.
- Tag `phase4-complete`.

## 4. Acceptance criteria
- [ ] FakeFeed with forced verdicts on selected posts: each cover matches its post's ground-truth bounds within ±4 px at rest (L4 numeric assertions).
- [ ] During scripted scrolling at three speeds, cover position error ≤ 8 px steady-state and ≤ 2 frames of lag at peak (measured from frame timing and bounds logs); no cover remains after its post leaves the screen (assert overlay window count equals expected at 10 checkpoints).
- [ ] No orphan overlay after: app switch, back to home, screen off/on, rotation, split-screen, force-stop of FakeFeed, service restart (L4 matrix).
- [ ] The user can scroll the feed by dragging over a covered post (or the ADR documents the platform limitation and the implemented alternative with evidence).
- [ ] Reveal and Not-a-spoiler work, persist for the session, record feedback events, and update state without flicker (tests).
- [ ] Reducer unit tests cover every transition including invalid sequences; ≥ 95% branch coverage for the reducer.
- [ ] The overlay text never includes post content (test that feeds hostile post text and asserts the label contains only the watch item name and category).
- [ ] Overlay legibility verified over flat and busy backgrounds; contrast numbers recorded.
- [ ] Failure injection: simulate exceptions in overlay rendering and bounds updates; all overlays are cleared and the feed stays usable (tests).
- [ ] Checking cover times out and fails open in ≤ configured max (test with virtual time).
- [ ] Idle cost: no overlay-layer work when no overlays exist.

## 5. Tests required
L1 reducer; L3 goldens; L4 FakeFeed alignment, lifecycle matrix, gesture pass-through; failure-injection tests; performance sampling.

## 6. Pitfalls
- Compose in a non-activity window needs correct lifecycle owners or it will crash or not recompose.
- A full-screen overlay captures touches and breaks the host app: avoid it.
- Bounds from nodes may lag behind actual rendering during fast flings: prefer fast hide over wrong placement.
- Notch/cutout and system bars: use screen-absolute bounds consistently and test on emulator profiles with cutouts.
- Memory leaks from retained window views: verify with leak checks after repeated cover/uncover cycles (500 cycles test).

## 7. Out of scope
Real detection, screenshots/OCR, AI, onboarding.

## 8. Handoff
Report per 00 §8, with the recording or frame sequence, alignment/lag numbers, lifecycle matrix results, and the touch-model ADR.
