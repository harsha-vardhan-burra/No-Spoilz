# 02 — Architecture and Technology Stack (FINAL)

All choices are final unless you record an ADR with evidence that a choice is infeasible. Versions are intentionally unspecified: use the latest **stable** releases at build time, pin them in the version catalog, and record them in `docs/KNOWLEDGE.md`.

## 1. Stack

| Concern | Decision | Notes |
|---|---|---|
| Language | Kotlin (latest stable), coroutines + Flow | No Java except where required |
| UI | Jetpack Compose + Material 3 (heavily themed per 03) | Single-activity, Navigation Compose |
| Overlay UI | Compose in `ComposeView` hosted in accessibility overlay windows | Needs a custom `LifecycleOwner`/`SavedStateRegistryOwner` for service-hosted Compose; verify pattern in docs |
| Min / target SDK | minSdk 30, compile/target latest stable | 30 required for `AccessibilityService.takeScreenshot` |
| DI | Hilt with KSP | See ADR-02 |
| Persistence | Room (watchlist, feedback, verdict cache), Preferences DataStore (settings) | |
| Serialization | kotlinx.serialization (JSON) | Lexicon, import/export, AI contracts |
| Networking | Ktor client (CIO or OkHttp engine) or OkHttp directly | Only for BYOK Gemini and optional lexicon update; decide in ADR |
| OCR | ML Kit Text Recognition (bundled models): Latin; Devanagari optional | Free, on-device |
| On-device AI | ML Kit GenAI APIs / Gemini Nano via AICore (Prompt API, multimodal) when device supports it | Capability-detected, never required |
| Cloud AI (optional) | Gemini API via REST, user-supplied key, free tier | Never default |
| Secret storage | Android Keystore-backed encryption (e.g., Tink AEAD with DataStore) | For BYOK key only |
| Image hashing | Pure-Kotlin perceptual hash (dHash/pHash) | No native deps |
| Text matching | Pure-Kotlin trie/Aho-Corasick over normalized text + fuzzy matching | In `:core:detection` |
| Build | Gradle Kotlin DSL, version catalog (`libs.versions.toml`), convention plugins | |
| Static analysis | ktlint + detekt + Android Lint (warnings as errors for new code) | |
| Testing | JUnit4, Kotest assertions or Truth, MockK, Turbine, Robolectric, Compose UI tests, UiAutomator/Espresso, MockWebServer, a screenshot-test lib (Paparazzi or Roborazzi, decide by ADR) | See 04 |
| CI/CD | GitHub Actions (free for public repos) | Build, test, lint, assemble; release workflow in 12 |
| Distribution | GitHub Releases (signed APK) | Play Store optional later |
| License | MIT (default) | Third-party licenses audited in 12 |

Dependency policy: only free to use, license-compatible with MIT distribution, actively maintained, and justified. Prefer Jetpack/Google/Kotlin first-party libraries. No analytics/ads/crash-reporting SDKs (00 §7).

## 2. Module graph

```
:app                       (Application, MainActivity, nav host, DI root, manifest, service declaration)
 ├─ :feature:onboarding    (consent, permissions guidance)
 ├─ :feature:watchlist     (watch items CRUD, seen list)
 ├─ :feature:settings      (apps, sensitivity, AI backend, data)
 ├─ :feature:diagnostics   (status, reason traces, tree dump, stats)
 ├─ :core:designsystem     (theme, tokens, components, overlay visuals)
 ├─ :core:screen           (Android: AccessibilityService, NodeSnapshot builder, AppPacks, ScreenCapturer, OCR, OverlayManager)
 ├─ :core:ai               (Android: AiBackend interface, Nano backend, Gemini BYOK backend, router, budget)
 ├─ :core:data             (Android: Room, DataStore, repositories, lexicon loader)
 ├─ :core:detection        (PURE KOTLIN/JVM: normalization, matchers, scoring, tier orchestration, cache keys, phash)
 └─ :core:model            (PURE KOTLIN/JVM: WatchItem, PostSnapshot, Verdict, Lexicon, enums, contracts)
:testing:fakefeed          (debug-only Android app imitating a social feed with known posts, for e2e tests)
:testing:fixtures          (JVM: sanitized NodeSnapshot JSON fixtures, synthetic evaluation corpus)
```

Dependency rules (enforce in build, fail the build on violation):
- `:core:model` and `:core:detection` have **no Android dependencies**.
- Features depend on `:core:*`, never on each other.
- `:core:detection` depends only on `:core:model`.
- `:core:screen` may not depend on `:core:ai` directly; it talks to detection through an interface in `:core:model`/`:core:detection`.
- `:app` wires everything.

## 3. End-to-end data flow

```
Allowlisted app in foreground
        │  AccessibilityEvent (scroll/content change), debounced
        ▼
 ScreenReader (:core:screen)
   walk AccessibilityNodeInfo ─► immutable NodeSnapshot tree (recycle nodes immediately)
        ▼
 AppPack.segmentPosts(snapshot) ─► List<PostSnapshot>  (bounds, text, hashtags, author, mediaBounds)
        ▼                                   │ stable PostKey
 VerdictStore lookup (memory + Room cache)  │  hit ► verdict reused
        │ miss
        ▼
 DetectionEngine (:core:detection)
   T0 normalize + title/entity match ──► no relevance? ► SAFE (stop)
   T1 spoiler-intent scoring ──► clear ► decide
   T2 media: capture crop ─► OCR ─► re-score; phash cache  ──► clear ► decide
   T3 AI classifier (budget permitting) ──► decide
        ▼
 Verdict  ──► OverlayManager (:core:screen)
   one overlay window per covered post, follows bounds, tap = reveal / not-a-spoiler
        ▼
 FeedbackRepository (Room) ──► per-user threshold adaptation
```

Latency design: text-only path (T0/T1) completes synchronously in the reading coroutine. T2/T3 are asynchronous; while they run, a post that is *suspect* (some signal, undecided) may show a lightweight "Checking…" cover (configurable, default on for Strict/Balanced) to avoid a flash of spoiler.

## 4. Key contracts (behavioural sketches; exact signatures are yours to design)

```kotlin
// :core:model
data class PostSnapshot(val key: PostKey, val appId: String, val bounds: RectI, val mediaBounds: RectI?,
                        val author: String?, val caption: String, val hashtags: List<String>,
                        val extraTexts: List<String>, val hasVideo: Boolean)
data class Verdict(val watchItemId: Long?, val score: Float, val decision: Decision,
                   val category: Category?, val tier: Tier, val reasons: List<ReasonCode>)

// :core:detection
interface DetectionEngine { suspend fun evaluate(post: PostSnapshot, ctx: DetectionContext): Verdict }
interface MediaAnalyzer  { suspend fun analyze(post: PostSnapshot): MediaEvidence }   // implemented in :core:screen (capture+OCR)
interface AiClassifier   { suspend fun classify(req: AiRequest): AiResult }             // implemented in :core:ai

// :core:screen
interface AppPack { val packageNames: Set<String>; fun segmentPosts(root: NodeSnapshot): List<PostSnapshot> }
```

Behavioural contracts that tests must pin down:
- `PostKey` is stable for the same post across scroll events (derived from content hash, not node identity) and unique among simultaneously visible posts.
- `DetectionEngine.evaluate` is deterministic given the same inputs and watchlist version, except for T3.
- Verdicts are cacheable by `(contentHash, watchlistVersion, sensitivityVersion)`.
- Any thrown exception inside `evaluate` is converted to a SAFE verdict with reason `ERROR` and logged to Diagnostics.

## 5. Threading and lifecycle

- Accessibility callbacks arrive on the main thread: do the minimum (enqueue a snapshot request) and return.
- Node traversal runs on a dedicated single-thread dispatcher with a time budget; abort and fail open if exceeded.
- Detection on `Dispatchers.Default`; OCR/AI on bounded dispatchers; overlay mutation on main.
- Use `SharedFlow`/channels with `conflate` for scroll events so only the latest state is processed.
- The service holds no long-lived references to `AccessibilityNodeInfo`; convert to snapshots immediately.
- Process death/service restart must be safe: state is rebuilt from Room and the next event.

## 6. Accessibility service configuration (requirements)

- Declared in the manifest with the bind permission and a config XML resource.
- `packageNames` in the config restricted to the allowlist (Instagram in v1). A debug resource overlay adds the FakeFeed package.
- Event types: scrolled, window content changed, window state changed. Retrieve window content enabled. Screenshot capability enabled. Report view IDs enabled.
- Do **not** declare the accessibility-tool flag (NoSpoilz is not an accessibility tool). Implement the prominent disclosure (11).
- Code-level guard: ignore events from any package not in the allowlist even if delivered.
- Verify the exact attribute names against official docs; log in KNOWLEDGE.md.

## 7. Architecture Decision Records to seed in `docs/DECISIONS.md`

- **ADR-01 Pure-Kotlin detection core.** Reason: fast JVM tests, no Android mocks, reusable. Consequence: Android-specific work (OCR, capture) enters via interfaces.
- **ADR-02 Hilt with KSP.** Reason: standard, scales across modules, testable with test modules. Alternative: manual DI container (simpler build, more boilerplate). Revisit only if build time or service injection becomes a problem.
- **ADR-03 Accessibility service for reading and overlay.** Reason: only non-root mechanism that reads other apps' on-screen content and draws over them without an extra overlay permission. Consequence: Play policy obligations, restricted-settings friction for sideloaded installs.
- **ADR-04 Tiered detection, AI last.** Reason: cost, battery, latency, privacy.
- **ADR-05 Local-first, BYOK for cloud.** Reason: zero cost and zero backend. Consequence: user setup friction; free-tier limits vary and are not guaranteed.
- **ADR-06 Per-post overlay windows (not one full-screen window).** Reason: touches outside covered posts pass through naturally. Consequence: more windows to manage; mitigate with pooling.
- **ADR-07 Opaque scrim as default cover; backdrop blur optional.** Reason: true cross-window blur depends on OS version and device support. Consequence: design for the scrim first (03).
- **ADR-08 No face/person identification.** Reason: ethics, privacy, policy. Consequence: image-only posts with no text signal rely on the optional deep-scan AI mode.
- **ADR-09 FakeFeed test app for e2e.** Reason: deterministic automated tests without logging into real social apps.

## 8. Build variants

- `debug`: includes diagnostics, tree dump, forced-verdict toggle, FakeFeed allowlisting, verbose logs (no PII).
- `release`: R8 minified, no verbose logs, diagnostics opt-in only, FakeFeed excluded.

## 9. Repository layout

```
/ (root) settings.gradle.kts, build.gradle.kts, gradle/libs.versions.toml, build-logic/ (convention plugins)
/app  /core/*  /feature/*  /testing/*
/docs  /.github/workflows  /config (detekt, ktlint)
/README.md /PRIVACY.md /CHANGELOG.md /LICENSE
```
