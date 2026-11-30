# 04 — Verification, Debugging and Fixing Playbook

This file tells you how to **prove** that each segment works as intended, how to find and fix defects, and what evidence to deliver. "It compiles" is never evidence.

## 1. Test layers

| Layer | Runs on | Scope | Tools |
|---|---|---|---|
| L1 Unit (pure) | JVM | `:core:model`, `:core:detection`, parsers, scoring, caching, budget logic | JUnit4, Kotest/Truth, Turbine |
| L2 Unit (Android-aware) | JVM + Robolectric | Room DAOs, DataStore, repositories, view-models, AppPack parsing from fixtures | Robolectric, MockK |
| L3 UI | JVM (Robolectric) or device | Compose screens and components, golden screenshots | Compose test APIs, Paparazzi/Roborazzi |
| L4 Integration | Emulator/device | Service + overlay + detection against **FakeFeed** | UiAutomator, Espresso, `adb` |
| L5 Contract | JVM | Gemini REST client against MockWebServer; AI prompt/response schema; lexicon schema | MockWebServer, schema tests |
| L6 Evaluation | JVM | Detection quality on the synthetic corpus (precision/recall/FPR) | Custom harness (09) |
| L7 Real-device manual | Owner's phone | Real Instagram behaviour, OEM quirks, battery | Checklist in 12 |

Every requirement ID in 01 must map to at least one test or evidence item. Maintain the mapping in `docs/TESTING.md` (table: requirement → test names → layer → status).

## 2. Environments and commands

Document exact commands in `docs/TESTING.md`. Minimum set to provide and keep working:

- Run all JVM tests; run a single module's tests; run lint, ktlint, detekt; assemble debug and release.
- Create and boot a headless emulator for L4 (API 30 and latest stable). Provide a script in `/scripts` that installs debug APKs (NoSpoilz + FakeFeed), enables the accessibility service via `adb` secure settings (debug/emulator only), grants required runtime permissions, runs the instrumented suite, and collects logs and screenshots.
- A script to export verdict traces and logcat filtered to NoSpoilz tags for a failed run.

If the emulator cannot run in your environment, say so, run everything that can run, and mark L4/L7 items "pending-owner" with exact instructions in `docs/TESTING.md`. Do not claim L4/L7 pass without running them.

## 3. FakeFeed (deterministic end-to-end harness)

`:testing:fakefeed` is a small debug-only app that renders a scrolling list of posts shaped like a social feed (author line, media area, caption with hashtags, like/comment row), built from a JSON scenario file. Requirements:

- Posts are authored by you with **fictional** titles and content (e.g., invented franchises) so tests never use copyrighted material.
- Scenario files declare the expected outcome for each post (`expect: COVER | SAFE`, expected title, expected category, acceptable tier).
- Supports: text-only posts, image posts with text rendered into the bitmap (to test OCR), video-like posts (static frames plus timestamp text), tall/square/wide/short layouts, long captions, RTL/Devanagari/Telugu captions, emoji-heavy captions, rapid scrolling scripts, orientation changes.
- Exposes node structure close enough to the Instagram AppPack heuristics that the same segmentation logic is exercised (provide a FakeFeed AppPack variant only where structure intentionally differs; prefer reusing the generic segmentation).
- A debug-only content provider or log tag reports ground-truth bounds of each post so overlay alignment can be asserted numerically.

## 4. Fixtures

- `:testing:fixtures` holds sanitized `NodeSnapshot` JSON dumps captured through the Diagnostics tree-dump tool (07). Before committing a dump from a real app: replace all usernames, captions and content descriptions with synthetic text while preserving structure, class names, view-id shapes and bounds. Verify a script rejects fixtures that contain unsanitized-looking content (email-like strings, real handle patterns from the capture session).
- Every parsing bug gets a new fixture that reproduces it.

## 5. The defect loop (mandatory for every bug)

1. **Reproduce** with the smallest possible case. Capture logs, snapshot dump, screenshots or screen recording.
2. **Write a failing test** at the lowest layer that can express the bug.
3. **Find the root cause.** Write it down in one or two sentences in the commit message or `docs/KNOWN_ISSUES.md` (closed section). Do not patch symptoms.
4. **Fix** the cause, minimally and cleanly.
5. **Run the full affected layers** plus the layer above the failing test. Run the whole JVM suite before committing.
6. **Add regression evidence** (the test from step 2, a fixture if relevant).
7. **Search for siblings:** ask "where else could this same mistake exist?" and check.
8. Record in CHANGELOG if user-visible.

If a defect cannot be fixed within the phase, log it in `docs/KNOWN_ISSUES.md` with severity, impact, workaround and a proposed plan; critical/high severity defects block the gate.

Severity: **Critical** = crash, data loss, privacy leak, stuck overlay that blocks the user, spoiler label leak. **High** = frequent wrong cover/miss, service stops, major perf regression. **Medium** = visible but recoverable glitches. **Low** = cosmetic.

## 6. Quality gates (every phase)

- Build: `assemble` debug and release succeed from a clean checkout.
- Tests: all JVM tests green; no skipped tests without a logged reason; L4 suite green where phase touches runtime behaviour.
- Static analysis: ktlint, detekt, Android Lint report zero errors; no new warnings without suppression rationale.
- Coverage: `:core:model` and `:core:detection` ≥ 85% line coverage; other modules ≥ 60%; report generated in CI.
- Architecture rules: dependency rules in 02 §2 enforced by the build.
- Docs: PROGRESS, DECISIONS, KNOWLEDGE, TESTING, CHANGELOG updated; README accurate.
- Privacy: no network calls in default configuration (verify with a test that fails if the HTTP client is created without an explicit user opt-in); no PII in logs (grep-based test over log statements and a runtime log capture check).
- Design: identity checks in 03 §7 for any phase that adds UI.

## 7. Debuggability features you must build (they pay for themselves)

- **Reason trace:** every verdict carries reason codes and the numeric score contributions of each signal (visible in Diagnostics). In release builds traces exist only in memory for the last N posts and only if Diagnostics is enabled.
- **Tree dump tool (debug):** dumps the current screen's NodeSnapshot tree as JSON to app-private storage for fixture creation.
- **Forced verdict toggle (debug):** forces COVER/SAFE for the next post to test the overlay independent of detection.
- **Health panel:** service connected? allowlisted app seen recently? last snapshot time/duration? last screenshot error? AI backend status and remaining budget?
- **Structured logging** with tags per component, levels, and a redaction helper that strips captions/usernames.

## 8. Performance and battery verification

- Microbenchmarks (JVM) for T0/T1 evaluation on 1,000 synthetic posts: report median and p95 per post.
- On-device: measure snapshot duration, overlay reposition frame times (Perfetto/`dumpsys gfxinfo`), CPU and memory over a 10-minute scripted scroll in FakeFeed; battery via `dumpsys batterystats` comparison with the service disabled vs enabled. Record numbers in `docs/TESTING.md`; compare against NFR-03/04/05.

## 9. Evidence package per phase (attach to handoff)

- Test summary (counts by layer, pass/fail), coverage table.
- Lint/static analysis summary.
- For runtime phases: screen recordings or screenshot sequences from FakeFeed runs, logcat excerpts, benchmark numbers.
- Updated requirement-to-test mapping.
- List of ADRs added and defects found/fixed/open.

## 10. Honesty rules

- Never mark a criterion passed without evidence you can point to.
- If a test is flaky, fix the cause or quarantine it with a ticket; never loop-retry to green silently.
- If you could not verify something (no device, no emulator, no network), state it plainly and give the owner exact steps to verify.
