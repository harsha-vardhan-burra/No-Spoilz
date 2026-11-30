# 07 — Phase 3: Screen Reading (Accessibility Service, Post Extraction, FakeFeed)

**Prerequisites:** Phases 1–2 complete.
**Goal:** when an allowlisted app is on screen, NoSpoilz produces a reliable, structured list of visible posts (`PostSnapshot`) with stable keys and bounds. No detection and no overlay yet; verify by logs, Diagnostics and tests.

## 1. Inputs
- 01 (FR-03, FR-04, NFR-03/05/06), 02 §3, §5, §6, 04 §3–4.

## 2. Tasks

1. **Research** (KNOWLEDGE.md): AccessibilityService lifecycle and event semantics; `AccessibilityNodeInfo` fields available (text, contentDescription, className, viewIdResourceName, bounds in screen, `isVisibleToUser`, children); cost of traversal; `windowChanges`; behaviour of `AccessibilityNodeInfo.refresh`; how Instagram exposes feed items to accessibility on a real device (observe by tree dump, do not assume).
2. **Service skeleton in `:core:screen`:** `NoSpoilzAccessibilityService` with config XML per 02 §6, lifecycle handling, foreground package tracking, global pause, per-app enable check. On disconnect/unbind, release everything. Debug config overlay for FakeFeed package.
3. **Event pipeline:** coalesce and debounce events (scroll and content change) into "screen settled" and "scrolling" signals using conflated flows; guarantee at most one traversal in flight; time-budget traversal (abort and fail open when exceeded; log to Diagnostics). No processing when the foreground package is not allowlisted or when paused.
4. **NodeSnapshot:** immutable pure-Kotlin tree (`class`, `text`, `contentDesc`, `viewId`, `bounds`, `visible`, `clickable`, `scrollable`, `children`) built from `AccessibilityNodeInfo` with safe recycling/closing, depth and node-count caps, and exclusion of password/sensitive-flagged nodes. The NodeSnapshot type lives where the pure parser can use it (decide placement in an ADR; the AppPack parsing logic must be testable on the JVM without Android).
5. **AppPack abstraction:** `AppPack { packageNames; segmentPosts(root) }` plus a registry. Provide a **generic segmentation toolkit** (find the main scrollable list region, identify repeating item containers by geometry and structure, collect texts and content descriptions inside, detect media region by large image-like nodes, extract hashtags (#…) and @mentions with Unicode support, derive author and caption heuristics).
6. **InstagramPack v1:** uses the toolkit and a small set of Instagram-specific heuristics. Rules: never rely on a single view ID; prefer structural and geometric signals; ids are optional hints. Cover surfaces: Home feed posts, Reels (one full-screen item), Explore grid (posts as thumbnails with content descriptions), post detail, Stories (best-effort; mark as limited if not feasible), comments (ignore). Document in `docs/APPPACK_INSTAGRAM.md` what is covered and what is not, plus how it was determined.
7. **PostKey:** stable across scroll events for the same post; computed from normalized author and caption prefix, media signature hints, and a position-independent hash; collision handling for visually identical consecutive posts (include ordinal among duplicates).
8. **Tree dump tool (debug) in Diagnostics:** button/QS tile to dump the current foreground app's NodeSnapshot as JSON into app-private storage with a share action; includes a **sanitizer** (replace texts with synthetic placeholders deterministically while preserving structure) so dumps are safe to commit as fixtures. Dumps never leave the device without an explicit share action by the owner.
9. **FakeFeed app** per 04 §3: scenario-driven feed with posts of varied shapes, text-in-image posts, multilingual captions, and ground-truth bounds output. Add 3 scenarios now: `basic_text`, `shapes_and_scripts`, `fast_scroll`.
10. **Fixtures:** produce at least 8 sanitized fixtures. For real Instagram captures (owner-assisted: provide steps in `docs/TESTING.md` for the owner to run the tree dump on their phone and send sanitized JSON); until then, create synthetic fixtures modelled on documented structures and mark them "synthetic". Parser tests must pass on both.
11. **Diagnostics wiring (debug first):** a live "Last snapshot" view: time taken, number of posts, per-post key, bounds, short truncated captions (in debug only), warnings.
12. **Resilience:** handle null/stale nodes, windows that change mid-traversal, multi-window/split-screen, system dialogs overlapping, orientation change, font scale, RTL layouts, and apps that expose zero text (return empty list, not an error).

## 3. Deliverables
- Working service that logs and exposes `PostSnapshot` lists for FakeFeed and (with owner assistance) Instagram.
- AppPack framework with generic toolkit and InstagramPack v1, documented.
- Tree dump + sanitizer, fixtures, parser test suite.
- FakeFeed with three scenarios and ground-truth bounds.
- L4 test: with FakeFeed running, service reports posts matching ground truth.
- Tag `phase3-complete`.

## 4. Acceptance criteria
- [ ] With FakeFeed: for all three scenarios, 100% of fully visible posts are detected with bounds within ±4 px of ground truth; partially visible posts are reported with clipped bounds and a `partial=true` flag (L4 numeric assertions).
- [ ] PostKey stability: the same post gets the same key across ≥ 20 consecutive scroll events; no two simultaneously visible posts share a key (tests, including duplicates).
- [ ] Snapshot time budget: median ≤ 30 ms, p95 ≤ 80 ms for FakeFeed on emulator (record device and numbers); traversal abort path tested.
- [ ] Zero work when another app is foreground or when paused: asserted by test counters and by a measured idle CPU check.
- [ ] Service ignores non-allowlisted packages even if events arrive (unit test with simulated events).
- [ ] Hashtag/mention extraction handles Unicode scripts, trailing punctuation, emoji, and repeated tags (tests).
- [ ] Sanitizer preserves structure and removes all original text (test using a canary string approach).
- [ ] Parser passes on ≥ 8 fixtures with defined expectations; at least 4 are for distinct Instagram surfaces or marked synthetic with the reason in `docs/TESTING.md`.
- [ ] No crash across a 10-minute scripted FakeFeed scroll with orientation changes and app switching (L4 soak).
- [ ] Accessibility service never performs actions (a test or code audit asserts no `performAction`/gesture dispatch usage; document in TESTING.md).

## 5. Tests required
L1/L2 parser tests from fixtures; L2 event pipeline tests with simulated event streams (virtual time); L4 FakeFeed integration; soak test.

## 6. Pitfalls
- Obfuscated or changing view IDs: do not depend on them. Prefer geometry, class names and text presence patterns.
- Traversal cost grows with deep trees: cap depth and node count; skip invisible subtrees early.
- Event storms during scroll: conflate; only the latest settled state matters.
- `contentDescription` of media nodes can hold useful descriptive text (include it, keep it distinguishable from visible text).
- Do not log captions in release builds; use the redaction helper.

## 7. Out of scope
Detection, overlay, screenshots/OCR, onboarding, AI.

## 8. Handoff
Report per 00 §8, with the APPPACK doc, the fixture list (real vs synthetic), L4 evidence, performance numbers, and exact owner steps to capture real Instagram dumps if still pending.
