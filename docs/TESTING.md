# TESTING.md

## Test Commands

### JVM Tests (L1, L2, L3)
```bash
# All JVM tests
./gradlew test

# Single module
./gradlew :core:model:test
./gradlew :core:detection:test
./gradlew :core:designsystem:test
./gradlew :app:test

# With coverage
./gradlew koverReport
```

### Instrumented Tests (L4)
```bash
# Requires running emulator/device
./gradlew connectedAndroidTest

# Single module
./gradlew :app:connectedAndroidTest
./gradlew :testing:fakefeed:connectedAndroidTest
```

### Lint & Static Analysis
```bash
# ktlint
./gradlew ktlintCheck
./gradlew ktlintFormat  # Auto-fix

# detekt
./gradlew detekt

# Android Lint
./gradlew lint
```

### Build Verification
```bash
# Debug APK
./gradlew assembleDebug

# Release APK
./gradlew assembleRelease

# Clean build
./gradlew clean assembleDebug
```

## Test Layer Mapping

| Requirement | Test | Layer | Status |
|-------------|------|-------|--------|
| FR-01 | WatchItemCrudTest | L1 | TODO |
| FR-02 | WatchItemSeenTest | L1 | TODO |
| FR-03 | SettingsAllowlistTest | L2 | TODO |
| FR-04 | PostSnapshotBuilderTest | L2 | TODO |
| FR-05 | DetectionEngineTest | L1 | TODO |
| FR-06 | OverlayManagerTest | L4 | TODO |
| FR-07 | OverlayInteractionTest | L4 | TODO |
| FR-08 | FeedbackRepositoryTest | L1 | TODO |
| FR-09 | OcrAnalyzerTest | L2 | TODO |
| FR-10 | AiBackendTest | L5 | TODO |
| FR-11 | BudgetManagerTest | L1 | TODO |
| FR-12 | LexiconLoaderTest | L1 | TODO |
| FR-13 | OnboardingFlowTest | L4 | TODO |
| FR-14 | DiagnosticsTraceTest | L2 | TODO |
| FR-15 | ExportImportTest | L2 | TODO |

## Test Environments

### Emulator Setup
```bash
# API 30 (minimum)
./scripts/setup_emulator.sh 30 nospoilz_api30

# Latest stable
./scripts/setup_emulator.sh 34 nospoilz_api34
```

### Enable Accessibility Service (Debug)
```bash
adb shell settings put secure enabled_accessibility_services com.example.nospoilz.debug/com.nospoilz.screen.NoSpoilzAccessibilityService
adb shell settings put secure accessibility_enabled 1
```

### FakeFeed Installation
```bash
./gradlew :testing:fakefeed:installDebug
```

## Device Matrix

| Device | API | Form Factor | Notes |
|--------|-----|-------------|-------|
| Pixel 8 Pro (emulator) | 34 | Phone | Primary test device |
| Pixel 6 (emulator) | 30 | Phone | Min SDK test |
| Owner's physical device | TBD | Phone | Real-world testing |

## Coverage Thresholds

| Module | Line Coverage | Branch Coverage |
|--------|--------------|-----------------|
| :core:model | ≥ 85% | ≥ 70% |
| :core:detection | ≥ 85% | ≥ 70% |
| :core:designsystem | ≥ 60% | ≥ 50% |
| :core:screen | ≥ 60% | ≥ 50% |
| :core:ai | ≥ 60% | ≥ 50% |
| :core:data | ≥ 60% | ≥ 50% |
| Features | ≥ 60% | ≥ 50% |

## CI Verification

GitHub Actions runs on every push/PR:
1. ktlintCheck
2. detekt
3. Android Lint
4. JVM tests (all modules)
5. assembleDebug
6. assembleRelease
7. Architecture rule checks
8. Design system build & tests

Artifacts uploaded:
- Debug APK
- Test reports (JUnit XML)
- Lint reports (HTML)
- Coverage reports (HTML + XML)

## Known Test Gaps (Phase 1)

- [ ] No L4 instrumented tests yet (need service implementation)
- [ ] No L5 contract tests yet (need AI backend)
- [ ] No L6 evaluation harness yet
- [ ] No L7 real-device checklist yet
- [ ] Screenshot golden tests not yet configured (Paparazzi)
- [ ] Architecture rule enforcement tests incomplete