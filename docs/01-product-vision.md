# 01 — Product Vision and Requirements

## 1. Problem

When a big release lands (blockbuster film, franchise sequel, major game, global event), social feeds fill with spoilers: reaction memes, clips, captions, hashtags, screenshots, ending breakdowns. Recommendation algorithms push more of the topic the more you engage with pre-release hype. Platform tools (muted words, hidden words, keyword filters) are text-only, miss images and thumbnails, and do not apply everywhere (search, notifications from followed accounts, suggested posts).

## 2. Solution in one paragraph

NoSpoilz runs on the user's Android phone. For each post visible in an allowlisted social app, it reads the on-screen text (caption, hashtags, username), optionally the on-screen image content (OCR and AI description), compares it to the user's **watchlist** of things they have not yet experienced, and decides whether the post is likely to spoil any of them. If so it draws an overlay on that post: "May spoil *<title>*". Tapping the overlay reveals the post. Everything is local, free, and under the user's control.

## 3. Users

- **Hype Watcher** (primary): follows a big release, will watch within days, scrolls Instagram/X/YouTube daily, wants zero plot exposure but wants to keep seeing non-spoiler hype (trailers, release news).
- **Late Viewer**: watches weeks or months after release, needs long-lived protection for several titles at once, wants to mark titles as "seen" later.
- (Secondary) **Parent/Friend setting it up for someone**: needs a clear, simple onboarding.

## 4. Definitions

- **Watch item:** a title/event the user wants protection for. Has name, aliases, hashtags, optional entities (characters, actors, places), optional release date, sensitivity, state (`protecting` | `seen`).
- **Post:** one feed item visible on screen (feed post, reel, short, tweet, etc.), with bounds and extracted content.
- **Spoiler:** content that reveals narrative information about a watch item that is not already public in official marketing, namely: plot events, character fates, twists, endings, post-credit/mid-credit scenes, and leaked or just-released scenes/stills/clips that show such events.
- **Not a spoiler (by default):** official trailers and teasers, release dates, ticket/booking info, cast announcements, non-specific opinions ("loved it", "10/10"), merchandise, behind-the-scenes without plot.
- **Verdict:** the detector's output for a post: `{ watchItemId, score 0..1, decision, category, tier, reasonCodes }`.
- **Sensitivity** (per watch item, default Balanced):
  - *Light:* only explicit plot reveals.
  - *Balanced:* plot reveals, strong hints, leaked media, "ending/twist/post-credit" discussions.
  - *Strict:* any post about the item after its release date, including reactions and reviews.
- **Category (shown in overlay, generic only):** `Plot detail`, `Ending or twist`, `Cast or character reveal`, `Leaked scene`, `Discussion`.
- **Tier:** detection stage, T0 (text match) to T3 (AI classifier), see 09.

## 5. Functional requirements

IDs are referenced from phase files and tests.

| ID | Requirement |
|---|---|
| FR-01 | User can create, edit, delete watch items with name, aliases, hashtags, entities, release date, sensitivity. |
| FR-02 | User can mark a watch item as seen; protection stops immediately; item remains in a "Seen" list and can be restored. |
| FR-03 | User can enable/disable protection per app (allowlist toggles) and globally pause from a Quick Settings tile and in-app. |
| FR-04 | The app reads text of visible posts in allowlisted apps and builds a structured Post snapshot (caption, hashtags, author, media bounds, post bounds). |
| FR-05 | The detector produces a verdict per post per watch item using tiered detection; unrelated posts are never sent to heavier tiers. |
| FR-06 | An overlay covers exactly the spoiler post's bounds, follows scrolling, and does not obstruct other UI. |
| FR-07 | Overlay shows the watch item's name and a generic category; offers "Reveal" (this post once) and "Not a spoiler" (feedback). |
| FR-08 | "Not a spoiler" feedback and "Reveal" events are stored locally and used to adapt the user's thresholds. |
| FR-09 | On-screen text inside images/memes/video frames is extracted (OCR) and fed into detection. |
| FR-10 | Optional AI classification via on-device Gemini Nano when available, else via the user's own Gemini API key, else disabled gracefully. |
| FR-11 | A budget manager caps AI calls (per minute/day) and degrades to non-AI tiers when exhausted. |
| FR-12 | A spoiler lexicon (generic spoiler-intent terms in English plus transliterated Hindi/Telugu terms) is bundled; users and an optional public list can extend per-title facts. |
| FR-13 | Onboarding explains the app, shows the required prominent disclosure, obtains explicit consent, and guides the user through enabling the accessibility service (including sideload restricted-settings steps). |
| FR-14 | A Diagnostics screen (debug and opt-in release) shows why a post was flagged (reason trace) without storing content beyond a short in-memory window. |
| FR-15 | Export/import of watchlist and settings as JSON; one-tap "delete all data". |

## 6. Non-functional requirements

| ID | Requirement |
|---|---|
| NFR-01 | Cost: zero recurring cost for developer and user (see 00 §7). |
| NFR-02 | Privacy: default configuration performs no network I/O. |
| NFR-03 | Latency: T0+T1 verdict ≤ 20 ms p95 per post on a mid-range device; overlay appears ≤ 250 ms after a post is stable on screen for text-evident spoilers. |
| NFR-04 | Overlay tracking: overlay follows its post during scroll with no perceptible lag (≤ 2 frames) and leaves no orphan overlays. |
| NFR-05 | Battery: no processing while no allowlisted app is foreground; ≤ 3% additional battery per hour of active scrolling (measured, initial target). |
| NFR-06 | Robustness: parsing failures, screenshot failures, AI failures and OEM quirks fail open and are logged to Diagnostics; never crash the service loop. |
| NFR-07 | Accessibility (of NoSpoilz's own UI and overlay): WCAG AA contrast, TalkBack labels, scalable text, reduced-motion support. |
| NFR-08 | Compatibility: minSdk 30, latest stable target; phone form factors; light/dark theme; portrait and landscape. |
| NFR-09 | Detection quality (initial targets on the evaluation set built in 09): recall ≥ 0.90 on text-evident spoilers, false-positive rate ≤ 0.05 on non-spoiler posts about watched titles' marketing, ≤ 0.02 on unrelated posts. |
| NFR-10 | Maintainability: pure-Kotlin core modules ≥ 85% line coverage; all modules lint/detekt clean. |

## 7. Non-goals (v1)

- iOS, web extension, desktop.
- Face or voice recognition of any kind.
- Blocking or hiding content outside the allowlisted apps (search results pages in a browser, notifications, lock screen).
- Modifying, deleting, or reporting posts; any automation.
- Server components, accounts, sync, cloud storage.
- Telugu/other-script OCR beyond what ML Kit offers; text read via accessibility is script-agnostic and is in scope.
- Perfect accuracy. The product promise is "dramatically fewer accidental spoilers", with a one-tap path to correct mistakes.

## 8. Allowlisted apps

v1 ships with **Instagram** only (feed, Reels, Explore, post detail). Architecture must make adding apps a matter of writing one `AppPack` (see 02, 07). Post-v1 candidates: X, Threads, YouTube (Shorts and feed), Reddit, TikTok.

## 9. Product principles

1. **Calm protector, not a censor.** The overlay is a gentle curtain, not an alarm. The user is always one tap from the content.
2. **Explainable.** The user can see why something was covered (generic reason in the overlay, detailed trace in Diagnostics).
3. **Honest about limits.** Onboarding and docs state what NoSpoilz cannot catch.
4. **Cheap by default, smart on demand.** Heavy analysis only when cheaper signals are inconclusive.
5. **Trust above all.** Minimal permissions, minimal data, visible controls, no surprises.

## 10. Success metrics (local, user-visible, no telemetry)

- Spoilers avoided (count of confirmed overlays not revealed), reveals, "not a spoiler" corrections — shown on a local Stats screen so the owner can judge quality by dogfooding.
- Owner-run real-device checklist at release (12) with ≥ 90% of known-spoiler posts covered and ≤ 1 false cover per 50 unrelated posts in a 15-minute scroll.

## 11. Top risks (carry into planning)

| Risk | Mitigation |
|---|---|
| Instagram UI changes break text extraction | AppPack abstraction, heuristic (not ID-only) segmentation, fixture-based regression tests, Diagnostics tree dump |
| Overlay lag during fast scroll | Per-post windows, event throttling, hide-then-reveal strategy (08) |
| Models don't know brand-new releases | Per-title fact sheets and lexicon; detection relies on text/entity signals first, AI second |
| Prompt injection via post text | Strict output schema, instruction isolation, no tool use, treat post as data (10) |
| Google Play accessibility policy | Prominent disclosure, narrow scope, no autonomous actions, GitHub distribution default |
| OEM battery killers stop the service | Onboarding guidance, status checks, user-facing "Service not running" banner |
