# Known Issues

## Open Issues

### Phase 1 - Project Scaffold

| ID | Severity | Title | Description | Impact | Workaround |
|----|----------|-------|-------------|--------|------------|
| KI-001 | Medium | Font files not bundled | Inter and Playfair Display fonts referenced in Theme.kt but not yet added to res/font | Design system uses fallback fonts | Add OFL fonts to core:designsystem/src/main/res/font/ |
| KI-002 | Low | Launcher icon not created | Adaptive launcher icon with themed layer not yet designed | App shows default Android icon | Create SVG icon and generate adaptive icons |
| KI-003 | Medium | Paparazzi screenshot tests not configured | Golden screenshot tests for component catalogue not set up | No visual regression detection | Configure Paparazzi in core:designsystem |
| KI-004 | Medium | Architecture rule enforcement incomplete | Negative test for dependency violations not fully implemented | Could miss dependency rule violations | Add Gradle dependency validation task |
| KI-005 | Low | No ktlint/detekt baseline | Using strict config without baseline may flag existing code | Initial CI may fail on style issues | Run ktlintFormat, detekt with baseline generation |

## Resolved Issues

| ID | Severity | Title | Resolution | Date |
|----|----------|-------|------------|------|
| - | - | - | - | - |

## Deferred to Later Phases

| ID | Phase | Title | Reason |
|----|-------|-------|--------|
| DEF-001 | 3 | AccessibilityService not implemented | Phase 3 scope |
| DEF-002 | 3 | AppPack for Instagram not implemented | Phase 3 scope |
| DEF-003 | 3 | NodeSnapshot builder not implemented | Phase 3 scope |
| DEF-004 | 3 | OCR integration not implemented | Phase 3 scope |
| DEF-005 | 4 | OverlayManager not implemented | Phase 4 scope |
| DEF-006 | 4 | Per-post window management not implemented | Phase 4 scope |
| DEF-007 | 5 | T2/T3 detection tiers not fully implemented | Phase 5 scope |
| DEF-008 | 5 | Perceptual hash not implemented | Phase 5 scope |
| DEF-009 | 5 | Verdict caching not implemented | Phase 5 scope |
| DEF-010 | 6 | Gemini Nano backend not implemented | Phase 6 scope |
| DEF-011 | 6 | BYOK Gemini REST client not implemented | Phase 6 scope |
| DEF-012 | 6 | AI budget manager not implemented | Phase 6 scope |
| DEF-013 | 7 | Onboarding flow not implemented | Phase 7 scope |
| DEF-014 | 7 | Privacy disclosure not implemented | Phase 7 scope |
| DEF-015 | 7 | Quick Settings tile not implemented | Phase 7 scope |
| DEF-016 | 8 | Performance benchmarks not run | Phase 8 scope |
| DEF-017 | 8 | Release signing not configured | Phase 8 scope |
| DEF-018 | 8 | Play Store listing not prepared | Optional |