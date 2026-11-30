# 11 — Phase 7: Onboarding, Permissions, Disclosure, Privacy and User Controls

**Prerequisites:** Phases 1–6 complete.
**Goal:** a new user can install the app, understand it, give informed consent, enable the accessibility service (including on sideloaded installs and aggressive OEMs), control and pause it easily, and trust what it does with their data.

## 1. Inputs
- 00 §7 (constraints 2, 4, 5, 10), 01 (FR-03, FR-13, FR-14, FR-15, NFR-07), 03 §5, 10 (AI privacy), Google Play AccessibilityService policy (research it directly).

## 2. Tasks

1. **Research** (KNOWLEDGE.md): current Google Play policy text on AccessibilityService (prominent disclosure and consent requirements, prohibited autonomous actions, declaration form), behaviour of Android "restricted settings" for sideloaded apps and how users allow it per Android version and OEM, deep links into accessibility settings, `TileService` and Quick Settings tile prompts, Android notification permission behaviour (if used), battery optimization and OEM autostart restrictions, Android Photo Picker/Storage Access for import/export.
2. **Onboarding flow (`:feature:onboarding`):** 3–4 short steps per 03 §5: (1) promise and how it works with a small illustrated demo (original art), (2) **prominent disclosure and consent**, (3) add your first watch item (skippable), (4) enable the service guide.
3. **Prominent disclosure (policy-aligned, separate screen):** must, in plain words and in-app (not only in a privacy policy): describe the data accessed (text and content on screen in the listed apps, screenshots of post images when enabled), explain how it is used (detect possible spoilers and cover them on-device), state that nothing is sent off-device unless the user turns on the cloud AI option and what is then sent, and require an **explicit affirmative action** (button/checkbox) to continue; decline leaves the app usable but inactive. Record consent with version and timestamp locally; re-prompt if the disclosure text version changes. Store the exact text version in code for auditability.
4. **Enable-service guide:** one tap opens the system accessibility settings; step-by-step illustrated instructions adapted to the user's Android version; detect when the service becomes enabled and advance automatically; detect when it's disabled later and show a clear status banner on Home.
5. **Sideload restricted-settings handling:** detect likely restricted state (service cannot be enabled / toggle greyed) and show instructions for allowing restricted settings from the app's info screen (document per version, verify on an emulator image where possible and mark real-device confirmation **pending-owner**). Provide a fallback help page.
6. **OEM and battery guidance:** detect manufacturer, show tailored tips to disable battery restrictions/autostart limits (links to settings intents where available), a "Service not running" health check and a "Fix it" screen. Keep copy short; link to a local help page, not external sites.
7. **Controls:**
   - Home: protection status (Active / Paused / Service off / Consent needed), one-tap pause with durations (until I resume, 1 h, until tomorrow).
   - Quick Settings tile toggling pause (with correct tile states and labels), prompts to add the tile in onboarding or settings (where the platform supports it).
   - Per-app toggles (Phase 2) wired to the service allowlist logic.
   - "Panic reveal": settings entry that disables all covers immediately (same as pause) and clears overlays.
8. **Privacy artifacts:** write `PRIVACY.md` in plain language covering what is read, what is stored (watchlist, settings, feedback counts, verdict cache hashes), what is never stored (captions, images, usernames), what is sent (nothing by default; precise cloud payload when enabled), retention, deletion, and permissions used. Mirror a short version in-app (Settings → Privacy). Include contact/issue-tracker link for the repository.
9. **Data controls:** Settings → Data: export/import (Phase 2), delete all data (Phase 2), clear verdict cache, clear audit log, diagnostics opt-in switch with explanation and automatic expiry, stats reset.
10. **Lexicon update opt-in:** add the switch and URL field (with validation, HTTPS only), "Check now", status and last-known-good version display, wifi-only option. Default OFF, with plain explanation that this is the only non-AI network use.
11. **Accessibility and localization:** ensure full TalkBack support on all flows, text scaling, high contrast; externalize all strings; provide English; provide Hindi as a stretch goal (resource files and review notes). Test with pseudo-locales for text expansion and RTL.
12. **Empty/error/permission-missing states** across the app per 03 §5.
13. **Policy compliance checklist** in `docs/POLICY_CHECKLIST.md`: map each relevant policy requirement to where the app satisfies it (disclosure screen, narrow scope, no autonomous actions, listing text draft if Play is ever used, declaration form answers drafted). Even if distribution is GitHub-only, keep it ready.
14. **Security review:** exported components audit (manifest), intent filters, file provider scope for sharing dumps/exports, backup rules (exclude sensitive data and keys from backup), network security config (cleartext disabled), permission list minimized and justified in the doc.

## 3. Deliverables
- Complete onboarding, consent, enablement and health flows.
- Controls: pause, QS tile, per-app toggles, panic reveal.
- PRIVACY.md, in-app privacy view, POLICY_CHECKLIST.md, security review notes.
- Tag `phase7-complete`.

## 4. Acceptance criteria
- [ ] Fresh install walkthrough on emulator from first launch to an active, protecting service completes using only on-screen guidance; recorded with screenshots (and **pending-owner** confirmation on a real device including the sideload restricted-settings step).
- [ ] The disclosure screen contains every required element (data accessed, usage, off-device behaviour, explicit affirmative action, separate from other disclosures) and is shown before any request to enable the service; declining keeps the service inactive and the app functional (UI tests).
- [ ] Consent record is versioned; changing the disclosure version triggers re-consent (test).
- [ ] The service performs no reading or overlay work without recorded consent (test with consent absent).
- [ ] Pause (all durations), QS tile, per-app toggles and panic reveal each stop reading and clear overlays within 500 ms (L4 timing).
- [ ] Health checks detect: service disabled, consent missing, restricted settings suspected, app not allowlisted, battery restrictions; each shows an actionable message (tests with simulated states).
- [ ] Default configuration produces zero network calls (re-verified); lexicon update and cloud AI each require explicit opt-in (tests).
- [ ] Manifest audit: no exported component beyond those required (launcher activity, accessibility service with the bind permission, TileService with its permission); cleartext traffic disabled; backup rules exclude sensitive stores (static test).
- [ ] TalkBack pass on all flows documented; text scale 200% has no clipped content on key screens; contrast report updated (03 §7).
- [ ] All user-facing strings externalized; pseudo-locale run shows no overflow regressions.
- [ ] PRIVACY.md statements are verified against code behaviour by a test checklist (each claim has a test or evidence reference).

## 5. Tests required
L3 flows and states, L2 consent/health logic, L4 pause/tile/timing, static manifest and string audits, privacy network test.

## 6. Pitfalls
- Disclosure buried in other text or auto-accepted is a policy failure; keep it on its own screen with an unambiguous button.
- Telling users "just enable the accessibility service" without explaining is both a trust and a policy failure.
- Restricted-settings behaviour differs by Android version and install method; verify and document rather than assuming.
- QS tile APIs and prompts differ by version; handle absence gracefully.

## 7. Out of scope
New app packs, release signing, store listing assets (prepared in 12 if desired).

## 8. Handoff
Report per 00 §8 with screen recordings, the consent text and version, POLICY_CHECKLIST.md, and the pending-owner device checks.
