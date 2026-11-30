# 12 — Phase 8: Hardening, Performance, Real-World Validation and Release

**Prerequisites:** Phases 1–7 complete.
**Goal:** prove the whole system is fast, robust, private and correct enough to ship v1.0.0 as a signed APK on GitHub Releases, with documentation, a repeatable release process and a clear backlog.

## 1. Inputs
- Everything. Especially NFR-01…NFR-10 in 01, quality gates in 04 §6, privacy rules in 00 §7.

## 2. Tasks

1. **Research** (KNOWLEDGE.md): Android app signing and key management, R8/ProGuard rules for Hilt/Room/serialization/ML Kit, GitHub Actions secrets and release workflows, `apksigner` verification, Play policy items previously drafted, Perfetto/gfxinfo/batterystats usage, ANR and strict-mode tooling.
2. **Performance and battery pass (04 §8):**
   - Microbenchmarks: T0/T1 on a 5,000-post corpus; report median/p95/p99.
   - On-device (emulator and, where available, owner device): 30-minute scripted FakeFeed soak with overlays, OCR and fake-AI traffic; record CPU, memory (heap growth, no leaks), frame stats for the overlay path, snapshot durations, battery delta enabled vs disabled via `batterystats` (owner-run on real hardware if emulator cannot give a battery signal).
   - Fix hotspots found. Targets: NFR-03, NFR-04, NFR-05. Record before/after.
3. **Robustness pass:**
   - **Chaos/fuzz tests:** random node trees, missing nodes, huge captions (1 MB), emoji floods, malformed Unicode, RTL mixtures, zero-size bounds, negative coordinates, thousands of hashtags, stale snapshots, concurrent watchlist edits during evaluation.
   - **Lifecycle matrix:** process death, service restart, low memory, rapid app switching, split-screen, rotation, font/display scale changes, dark/light switching, locale change, battery saver, Doze, multi-user.
   - **Failure injection:** screenshot failures/secure windows, OCR exceptions, DB errors, full storage, disabled network, AI backend flapping.
   - Ensure no crash loops; all failures fail open and surface in Diagnostics.
4. **Layout-drift resilience (Instagram):** build a canary process: Diagnostics "parser self-check" that flags when segmentation yields suspicious results (zero posts on a scrollable screen with many text nodes, absurd sizes), shows a clear in-app notice, and offers "Export sanitized dump" for the owner to report. Document how to add a new fixture and adjust InstagramPack in `docs/MAINTENANCE.md`. Keep a regression suite for all captured fixtures.
5. **Security and privacy audit:** re-run manifest audit, log scan, network test, backup rules, dependency license audit (generate `THIRD_PARTY_NOTICES.md`), vulnerability check of dependencies (use free tooling such as Gradle dependency checks or GitHub dependency review), verify no analytics/crash SDKs; verify secrets are absent from the repo (secret-scanning step in CI).
6. **Release engineering:**
   - Version scheme (SemVer), `versionCode` strategy, CHANGELOG discipline.
   - R8 enabled with verified keep rules; the release APK passes the full L4 suite (not just debug).
   - Signing: document key generation and safe storage for the owner; **never commit keys**; CI signs only when secrets exist (otherwise produces unsigned artifacts with a clear note). Provide a manual local signing script and verification step.
   - GitHub Actions release workflow on tag: build, test, sign (if secrets), attach APK + checksums + notes extracted from CHANGELOG.
   - README download/install instructions including sideload and restricted-settings steps and the first-run checklist.
   - Optional (only if the owner opts for Play): store listing drafts and declaration answers from POLICY_CHECKLIST.md.
7. **Real-device validation script (owner-run, L7)** in `docs/REAL_DEVICE_CHECKLIST.md`, designed for ~30 minutes:
   - Setup: install, onboard, add 2 watch items the owner genuinely wants protected (or fictional ones), set Balanced.
   - Scenarios: scroll Home feed 15 minutes, open Reels 5 minutes, visit Explore, search a protected title's hashtag, open a profile with many posts, background/foreground repeatedly, rotate, use TalkBack briefly, toggle pause, switch AI modes (Off/Nano/Cloud if available).
   - Record: number of spoiler posts encountered and covered, missed spoilers (with reason traces via Diagnostics), false covers, lag or misalignment incidents, battery/heat notes, crashes.
   - Targets (from 01 §10): ≥ 90% of known-spoiler posts covered; ≤ 1 false cover per 50 unrelated posts.
   - A results template and instructions for turning misses/false covers into new fixtures or corpus cases (sanitized) and re-running evaluation.
8. **Documentation set:** README (user quick start, FAQ, limits), `docs/ARCHITECTURE.md` (diagrams updated), `docs/MAINTENANCE.md`, `docs/EVALUATION.md` (final numbers), `docs/TESTING.md` (final matrix), `docs/KNOWN_ISSUES.md` (honest), `CONTRIBUTING.md` (short), `SECURITY.md` (how to report issues).
9. **Backlog and roadmap:** `docs/ROADMAP.md` with prioritized post-v1 items: more AppPacks (X, Threads, YouTube Shorts/feed, Reddit, TikTok), community lexicon repository and contribution format, backdrop blur enhancement, Telugu OCR options, tablet/foldable polish, widget with stats, improved image-only detection, optional on-device embedding classifier.
10. **Final gate review:** walk every requirement ID in 01 and every acceptance box in Phases 1–8; produce `docs/FINAL_REPORT.md` with a traceability table (requirement → evidence → status) and an honest limitations section.

## 3. Deliverables
- Release candidate APKs (debug-signed or owner-signed) with checksums, built by CI from a tag.
- Final test, coverage, performance and evaluation reports.
- Complete documentation set and FINAL_REPORT.md.
- REAL_DEVICE_CHECKLIST.md ready for the owner.
- Tag `v1.0.0` (after the owner's real-device results are in) and `phase8-complete`.

## 4. Acceptance criteria
- [ ] Clean checkout builds debug and release; CI green; release APK installs and passes the L4 suite on emulator (API 30 and latest).
- [ ] Performance targets met and recorded: NFR-03 (T0+T1 p95 ≤ 20 ms; overlay ≤ 250 ms for text-evident spoilers in FakeFeed), NFR-04 (≤ 2 frames lag), NFR-05 (no idle work; battery delta measured and recorded on real hardware or marked **pending-owner**).
- [ ] 30-minute soak: no crashes, no ANRs, no overlay orphans, heap growth within a documented bound (e.g., < 10% after warmup), no growing window count.
- [ ] Chaos/fuzz and failure-injection suites pass; every found bug has a regression test (list in FINAL_REPORT).
- [ ] Coverage: `:core:model`, `:core:detection` ≥ 85%; others ≥ 60%; reported in CI.
- [ ] Static analysis clean; dependency license audit complete; no known critical/high vulnerabilities unaddressed; secret scan clean.
- [ ] Privacy verification repeated: zero default network calls; payload minimization; no PII in logs; PRIVACY.md claims all evidenced.
- [ ] Evaluation on held-out set meets NFR-09 (or documented, owner-approved gap), including the AI-assisted configuration with the scripted model.
- [ ] Parser self-check works (tested on degraded fixtures) and MAINTENANCE.md lets a developer add a fixture and update the pack in under 30 minutes (dry-run it and record the time).
- [ ] The GitHub release workflow produces artifacts and notes from a tag (verified on a pre-release tag).
- [ ] REAL_DEVICE_CHECKLIST.md completed by the owner with targets met, or the gate is marked **conditional** with the failed items converted into tracked issues and a remediation cycle (repeat tasks 2–3 and 10 as needed).
- [ ] FINAL_REPORT.md exists with full traceability and honest limitations.

## 5. Tests required
All layers re-run; additional chaos/fuzz, soak, release-build L4, evaluation regression, privacy, security, and workflow tests.

## 6. Pitfalls
- R8 can silently strip classes used via reflection or serialization; test the release build, not only debug.
- Emulators don't reproduce OEM battery killers or real Instagram behaviour; do not claim L7 evidence without the owner's run.
- Fixing misses by loosening thresholds raises false covers; always re-run the full evaluation after tuning.
- Don't add telemetry "just for release feedback"; the feedback loop is the owner's local checklist and exports.

## 7. Out of scope
Additional apps, iOS, store submission (unless the owner opts in), paid infrastructure.

## 8. Final handoff
Deliver the report in 00 §8 plus: link to the release, the FINAL_REPORT.md summary (what works, what's limited, what's pending-owner), the first three recommended roadmap items, and exact instructions for the owner's first real-device session.
