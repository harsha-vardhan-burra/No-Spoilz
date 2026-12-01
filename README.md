# NoSpoilz

An Android app that detects social-media posts likely to spoil a movie, show, game or event the user has not yet experienced, and covers them with an overlay ("May spoil \<title\>") that the user can tap to reveal.

## Overview

NoSpoilz runs on your Android phone and protects you from accidental spoilers in social media feeds. It uses an accessibility service to read on-screen content in allowlisted apps (Instagram in v1), compares it against your personal watchlist of titles you want to protect, and draws a protective overlay over suspicious posts.

### Key Features

- **Watchlist Management**: Add titles with aliases, hashtags, entities, release dates, and sensitivity levels
- **Tiered Detection**: Fast text matching (T0/T1) → OCR/media analysis (T2) → AI classification (T3)
- **Protective Overlays**: "May spoil \<title\>" covers with one-tap reveal
- **Local-First Privacy**: All processing on-device by default; optional BYOK Gemini API
- **User Feedback**: "Not a spoiler" corrections improve future detection
- **Zero Recurring Cost**: No subscriptions, no mandatory backend, no analytics

## Screenshots

*Coming soon - will be added after Phase 1 completion*

## Architecture

```
:app                       (Application, MainActivity, nav host, DI root)
 ├─ :feature:onboarding    (consent, permissions guidance)
 ├─ :feature:watchlist     (watch items CRUD, seen list)
 ├─ :feature:settings      (apps, sensitivity, AI backend, data)
 ├─ :feature:diagnostics   (status, reason traces, tree dump, stats)
 ├─ :core:designsystem     (theme, tokens, components, overlay visuals)
 ├─ :core:screen           (AccessibilityService, NodeSnapshot, AppPacks, OCR, OverlayManager)
 ├─ :core:ai               (AiBackend interface, Nano backend, Gemini BYOK backend, router, budget)
 ├─ :core:data             (Room, DataStore, repositories, lexicon loader)
 ├─ :core:detection        (PURE KOTLIN: normalization, matchers, scoring, tier orchestration)
 └─ :core:model            (PURE KOTLIN: WatchItem, PostSnapshot, Verdict, Lexicon, enums, contracts)
:testing:fakefeed          (debug-only test feed app)
:testing:fixtures          (sanitized NodeSnapshot JSON fixtures, evaluation corpus)
```

### Core Principles

1. **Pure-Kotlin detection core** - Fast JVM tests, no Android mocks
2. **Tiered detection, AI last** - Cost, battery, latency, privacy
3. **Local-first, BYOK for cloud** - Zero cost and zero backend
4. **Per-post overlay windows** - Touches outside covered posts pass through
5. **Opaque scrim as default cover** - True cross-window blur is enhancement only

## Building

### Prerequisites

- Android Studio Koala (2024.1.2) or later
- JDK 17
- Android SDK 34
- Gradle 8.10+ (via wrapper)

### Commands

```bash
# Clean build
./gradlew clean

# Assemble debug APK
./gradlew assembleDebug

# Assemble release APK
./gradlew assembleRelease

# Run all JVM tests
./gradlew test

# Run lint checks
./gradlew ktlintCheck detekt lint

# Generate coverage report
./gradlew koverReport

# Install on connected device/emulator
./gradlew installDebug
```

### Using Scripts

```bash
# Set up and start emulator (requires ANDROID_HOME)
./scripts/setup_emulator.sh

# Run tests
./scripts/run_tests.sh [unit|instrumented|all|coverage|lint]
```

## Configuration

### Application ID

The default application ID is `com.example.nospoilz` (placeholder). Change it in `app/build.gradle.kts` before releasing.

### Build Variants

- **debug**: Includes diagnostics, tree dump, forced-verdict toggle, FakeFeed allowlisting, verbose logs
- **release**: R8 minified, no verbose logs, diagnostics opt-in only, FakeFeed excluded

## Testing

See [TESTING.md](docs/TESTING.md) for detailed testing instructions.

### Test Layers

- **L1 Unit (pure)**: `:core:model`, `:core:detection` - JUnit4, Kotest, Turbine
- **L2 Unit (Android-aware)**: Room DAOs, DataStore, repositories - Robolectric
- **L3 UI**: Compose screens, golden screenshots - Compose test APIs, Paparazzi
- **L4 Integration**: Service + overlay + detection against FakeFeed - UiAutomator, Espresso
- **L5 Contract**: Gemini REST client against MockWebServer
- **L6 Evaluation**: Detection quality on synthetic corpus
- **L7 Real-device manual**: Owner's phone with real Instagram

## Documentation

- [Product Vision](docs/01-product-vision.md)
- [Architecture & Stack](docs/02-architecture-and-stack.md)
- [Visual Identity](docs/03-visual-identity.md)
- [Verification Playbook](docs/04-verification-playbook.md)
- [Progress Tracking](docs/PROGRESS.md)
- [Decisions Log](docs/DECISIONS.md)
- [Knowledge Base](docs/KNOWLEDGE.md)
- [Testing Guide](docs/TESTING.md)
- [Known Issues](docs/KNOWN_ISSUES.md)
- [Changelog](CHANGELOG.md)

## Distribution

GitHub Releases (signed APK). Google Play Store optional later.

## License

MIT License - see [LICENSE](LICENSE) for details.

## Privacy

See [PRIVACY.md](PRIVACY.md) for the plain-language privacy statement.

## Contributing

This is a personal project. Issues and PRs welcome but response time may vary.

## Status

**Phase 1: Project Scaffold, Tooling and CI** - IN PROGRESS

See [PROGRESS.md](docs/PROGRESS.md) for detailed phase status.