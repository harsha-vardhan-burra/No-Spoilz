# 00 — Agent Protocol (READ THIS FIRST)

App name: **NoSpoilz** (chosen by the owner) — an Android app that detects social-media posts likely to spoil a movie, show, game or event the user has not yet experienced, and covers them with an overlay ("May spoil <title>") that the user can tap to reveal.

This folder is a complete, self-contained specification. You (the agent) are expected to take it from zero to a tested, releasable Android app, one phase at a time, without further hand-holding except where this file says to stop and ask.

---

## 1. How to use this folder

Files are numbered in the order you must read and execute them.

| File | Purpose |
|---|---|
| 00-agent-protocol.md | Rules of engagement, constraints, workflow (this file) |
| 01-product-vision.md | What we are building, for whom, and what "spoiler" means |
| 02-architecture-and-stack.md | Final tech stack, modules, data flow, decision records |
| 03-visual-identity.md | How to derive and implement the brand and design system |
| 04-verification-playbook.md | How to test, debug, fix and prove things work |
| 05-phase1-scaffold.md | Project skeleton, tooling, CI |
| 06-phase2-data-watchlist.md | Watchlist, lexicon, storage, settings |
| 07-phase3-screen-reading.md | Accessibility service, post extraction, test feed app |
| 08-phase4-overlay.md | Overlay engine that covers spoiler posts |
| 09-phase5-detection-pipeline.md | Tiered detector, OCR, caching, evaluation harness |
| 10-phase6-ai-backends.md | On-device Gemini Nano and bring-your-own-key Gemini |
| 11-phase7-onboarding-privacy.md | Permissions, disclosure, privacy, pause controls |
| 12-phase8-hardening-release.md | Performance, robustness, signing, release |

Rules:
1. Read 00–04 completely before touching code. They apply to every phase.
2. Execute phases strictly in order. Do not start phase N+1 until phase N's gate (see §6) is passed and recorded.
3. Each phase file is self-contained for its own scope but assumes 00–04.
4. **Never trust version numbers, artifact coordinates, API names or package IDs written in this folder.** They are intentions, not facts. Verify against official documentation and against a real build/device (see §3).

## 2. Roles

- **Human owner:** decides product direction, owns accounts/keys/devices, approves anything in §5.
- **Agent (you):** reads, researches, designs, implements, tests, debugs, fixes, documents and delivers. You make all engineering and design decisions not reserved for the owner, and you record them.

## 3. Knowledge acquisition (gathering required skills)

Before each phase, spend time learning exactly what that phase needs, from primary sources first (official Android Developers docs, Kotlin docs, ML Kit docs, Google AI docs, library READMEs/changelogs). Then write or update `docs/KNOWLEDGE.md` with one entry per topic:

```
### <topic>
- Source: <URL>   - Retrieved: <date>   - Version in use: <x.y.z>
- Key facts that affect our design (bullets)
- Gotchas / limits discovered
- How we verified it on a real build or device
```

Topics you must cover over the project (non-exhaustive): AccessibilityService lifecycle and config, AccessibilityNodeInfo traversal and cost, `takeScreenshot`, accessibility overlay windows, Jetpack Compose + Material 3, Room, DataStore, Hilt, ML Kit text recognition, ML Kit GenAI / AICore / Gemini Nano, Gemini REST API structured output, Android Keystore/Tink, Google Play AccessibilityService policy, Android restricted-settings behaviour for sideloaded apps, GitHub Actions for Android, Gradle version catalogs.

If the docs and this folder disagree, the docs win; log the discrepancy in `docs/DECISIONS.md`.

## 4. Working agreements (code and communication standards)

- All code is **production-grade, modular, scalable and logically consistent**. Prefer designs that reduce complexity over designs that merely add abstraction. Do not wrap existing functionality in extra layers without a concrete reason.
- Pure logic lives in pure Kotlin modules with no Android dependency so it is fast to test (see 02).
- Never assume the content of a file you have not read in this session. Read it first. If the current state of the repository is unknown to you, inspect it before writing.
- When a change is architectural, explain the decision and alternatives **before** the code (ADR in `docs/DECISIONS.md`).
- When you report a changed file to the owner, provide the **complete file contents**, not a diff, unless the owner asks otherwise.
- Prefer small, reviewable commits with clear messages. One concern per commit.
- No dead code, no commented-out blocks, no TODOs without a linked entry in `docs/KNOWN_ISSUES.md`.
- All user-facing strings live in resource files. No hard-coded colours, dimensions or strings in UI code.

## 5. Decision authority

**You decide (and log):** library choices within the stack in 02, internal APIs, algorithms, thresholds, UI layout and visuals within 03, test design, refactors.

**You must stop and ask the owner** (ask once, batch questions, offer a default so work can continue if unanswered for the current phase):

| Question | Default if unanswered |
|---|---|
| Final applicationId (the app name NoSpoilz is already decided) | `com.example.nospoilz` (flag it as placeholder in README) |
| License | MIT |
| Which physical Android device(s) and Android version the owner will test on, and whether it supports Gemini Nano | Assume emulator + owner device without Nano; Nano path built and tested with fakes |
| Signing keystore creation and storage | Generate a debug-only key; release signing left as documented manual step |
| Publishing to Google Play vs GitHub-only | GitHub Releases only |
| Anything requiring paid services, personal accounts, credentials, or real user data | Do not proceed; mock instead |
| Any change that conflicts with a Hard Constraint (§7) | Do not proceed |

Never block an entire phase on a question you can answer with a documented assumption.

## 6. Per-phase operating loop and gate

For every phase:

1. **Read** the phase file and re-read 00–04 sections it references.
2. **Research** the topics it needs (§3). Update `docs/KNOWLEDGE.md`.
3. **Plan.** Write a short plan in `docs/PROGRESS.md` (tasks, risks, test plan). Record ADRs for non-trivial choices.
4. **Build** incrementally. Keep the build green after every commit.
5. **Verify** using 04. Produce the evidence the phase file demands.
6. **Debug and fix** until every acceptance criterion passes. Add a regression test for every bug.
7. **Gate.** Check every box in the phase's *Acceptance criteria* and *Deliverables*. Only then mark the phase complete in `docs/PROGRESS.md`, tag the repo (`phaseN-complete`), and update `CHANGELOG.md`.
8. **Hand off.** Post the report format in §8 to the owner.

A phase is **not** complete if: the build is red, any test is skipped without a logged reason, lint/static analysis has errors, an acceptance criterion lacks evidence, or docs are stale.

## 7. Hard constraints (non-negotiable; override everything else)

1. **Zero recurring cost.** No paid services, no paid SDKs, no mandatory backend. The only permitted network use is: (a) optional user-initiated calls to the Gemini API with the **user's own** API key, (b) optional, opt-in download of lexicon updates from a static public URL. Everything else is on-device.
2. **Privacy by design.** Feed content is processed on-device by default. Nothing leaves the device unless the user enabled the cloud backend, and then only the minimum defined in 10. No analytics, no crash reporting SDKs, no ad SDKs.
3. **No facial recognition or identification of real people**, ever. "People shown" is inferred only from captions, hashtags, usernames and on-screen text.
4. **Read-and-overlay only.** The accessibility service never clicks, scrolls, types, navigates, dismisses, posts, likes or otherwise acts on the user's behalf in other apps.
5. **Scope-limited.** The service only observes allowlisted packages (02 §6) and does nothing when any other app is in the foreground.
6. **The overlay label must never leak the spoiler.** It may name the user's own watch item and a generic category only. Never display extracted text, entities or descriptions of the post content.
7. **Never fail dangerous.** If anything crashes or is uncertain beyond the budget, the app must fail open (show the feed unmodified) and never block the user's use of other apps.
8. **Use only fictional or self-authored content in tests, fixtures, screenshots and datasets.** No copyrighted posters, stills, scripts, lyrics, trademarks as artwork, or real people's photos.
9. **No secrets in the repository** (API keys, keystores, tokens). No secrets in logs.
10. **Accessibility service honesty:** do not set the accessibility-tool flag; implement the prominent disclosure and consent required by Google Play policy (11).

## 8. Phase handoff report format

```
Phase N — <name> — <date>
Status: COMPLETE | BLOCKED (reason)
What now works: (3–6 bullets, user-visible terms)
Evidence: test summary, coverage numbers, screenshots/recordings paths, benchmark numbers
Decisions made: links to ADR ids
Deviations from spec: none | list with justification
Known issues: ids in docs/KNOWN_ISSUES.md
Questions for owner: (only real blockers)
Next phase prerequisites: confirmed met
```

## 9. Repository artifacts you maintain

```
/docs/PROGRESS.md      phase status, plans, gate evidence
/docs/DECISIONS.md     ADR log (id, context, options, decision, consequences)
/docs/KNOWLEDGE.md     verified knowledge entries (§3)
/docs/TESTING.md       how to run every test layer, device matrix, results
/docs/KNOWN_ISSUES.md  open defects/limits with severity and workaround
/CHANGELOG.md          keep-a-changelog format
/README.md             user and developer overview (kept current)
/PRIVACY.md            plain-language privacy statement (11)
```

## 10. Precedence when instructions conflict

00 Hard constraints > 01 > 02 > 03 > the phase file > your judgement. If a requirement turns out to be infeasible, do not silently deviate: collect evidence, write an ADR proposing the closest alternative, continue with the alternative, and flag it in the handoff.
