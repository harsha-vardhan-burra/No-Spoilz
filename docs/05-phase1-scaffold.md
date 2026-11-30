# 05 — Phase 1: Project Scaffold, Tooling and CI

**Prerequisites:** 00–04 read; owner questions in 00 §5 asked (defaults acceptable).
**Goal:** a clean, buildable, multi-module Android project with tooling, CI, architecture rules, design-system skeleton and a launchable placeholder app. No product features yet.

## 1. Inputs
- 02 (stack, modules, rules), 03 §2–3 (identity process), 04 (gates).

## 2. Tasks

1. **Research** (log in KNOWLEDGE.md): current stable Android Gradle Plugin, Kotlin, Compose BOM, Hilt/KSP, Room, DataStore, Navigation Compose, detekt, ktlint, version catalog and convention plugin patterns, GitHub Actions for Android.
2. **Repository init:** layout per 02 §9, `.gitignore`, `.editorconfig`, LICENSE (per owner answer), README skeleton, empty `docs/*` files with headings (PROGRESS, DECISIONS, KNOWLEDGE, TESTING, KNOWN_ISSUES), CHANGELOG.
3. **Gradle setup:** Kotlin DSL, `libs.versions.toml`, `build-logic` convention plugins (android-library, android-feature, jvm-library, compose, hilt, test defaults). All modules from 02 §2 created, compiling, with placeholder public APIs.
4. **Architecture enforcement:** build fails if `:core:model`/`:core:detection` gain Android dependencies, or if a feature depends on another feature, or `:core:screen` depends on `:core:ai`. Add a test or Gradle check proving the rule fails when violated (negative test documented).
5. **Static analysis:** ktlint, detekt (custom baseline-free config), Android Lint with warnings-as-errors for new code. Add a lint/script rule that flags hard-coded colours/strings/dp in feature modules.
6. **Test infra:** JUnit4 + Kotest/Truth + MockK + Turbine + Robolectric configured; one meaningful sample test per module type (JVM, Robolectric, Compose, instrumented). Coverage reporting (JaCoCo or Kover) with thresholds from 04 §6 (initially report-only, enforced from Phase 2).
7. **Design system skeleton:** run 03 §2 steps 1–3 now: write `docs/design/BRAND.md`, ADR for the chosen direction, implement `NoSpoilzTheme` with tokens (light/dark), bundled fonts, launcher icon (adaptive + themed), component catalogue screen (debug). Overlay visuals come in Phase 4 but their tokens are defined here.
8. **App shell:** single-activity Compose app with Navigation Compose, bottom/top navigation placeholders for Home, Watchlist, Settings, Diagnostics (debug), Hilt wired, edge-to-edge, themed splash.
9. **Build variants:** debug and release per 02 §8; release with R8 enabled and verified to build; FakeFeed module present as an empty debug-only app that installs.
10. **CI:** GitHub Actions workflow: on push/PR run build, JVM tests, lint, ktlint, detekt, assemble debug; cache Gradle; upload test reports, lint reports and the debug APK as artifacts. Add a status badge to README. Keep within free-tier minutes (cache, avoid emulator in CI for now).
11. **Scripts:** `/scripts` skeleton for emulator creation and test running (04 §2), runnable even if the emulator is unavailable (prints clear guidance).
12. **Docs:** README (what/why, build instructions, project layout, link to specs), TESTING.md with every command, PROGRESS.md with Phase 1 evidence.

## 3. Deliverables
- Repo builds from a clean clone with documented commands.
- CI green on the default branch.
- Debug APK that launches to a themed placeholder Home and navigates between placeholder screens.
- Design brand brief, tokens doc, three explored directions, ADRs (stack confirmation, DI, enforcement approach, screenshot test library).
- Tag `phase1-complete`.

## 4. Acceptance criteria
- [ ] `assemble` (debug + release) and all JVM tests pass from a clean checkout; CI is green.
- [ ] Module dependency rules are enforced and a documented negative test shows violations fail.
- [ ] ktlint, detekt and Android Lint pass with zero errors; hard-coded-value check works (shown by failing on a deliberate violation, then removed).
- [ ] App installs and launches on an emulator (or documented pending-owner step); screenshots of each placeholder screen in light and dark are saved.
- [ ] Theme tokens exist once; component catalogue renders in light/dark at 1.0× and 1.5× font scale; golden screenshot tests exist for it.
- [ ] Launcher icon (adaptive + monochrome layer) is present and reviewed.
- [ ] Coverage report generates in CI.
- [ ] Docs and ADRs complete; KNOWLEDGE.md has verified versions.

## 5. Tests required
- Sample test per layer (L1, L2, L3, one L4 smoke that launches the activity).
- Architecture-rule test/check.
- Screenshot goldens for the catalogue.

## 6. Pitfalls to watch
- Version catalog mismatches between AGP, Kotlin, KSP and Compose compiler; pin and verify together.
- Hilt + multi-module + KSP incremental build issues: verify clean and incremental builds both work.
- Release build R8 stripping serialization or Hilt classes later; keep the release build in CI from now so problems surface early.

## 7. Out of scope
Any real feature, Room schemas, accessibility service code, networking.

## 8. Handoff
Use the report format in 00 §8. Include screenshots, CI link, the command table from TESTING.md, and the list of owner-answered or defaulted questions.
