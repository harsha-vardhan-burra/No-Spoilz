# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- Initial project scaffold with multi-module architecture
- Gradle version catalog with all dependencies
- Convention plugins for android-library, android-feature, jvm-library, compose, hilt, test
- Core model module with WatchItem, PostSnapshot, Verdict, Lexicon, DetectionContext, AiContracts
- Core detection module with TextNormalizer, TrieMatcher (Aho-Corasick), SpoilerScorer, DetectionEngine
- Core designsystem module with NoSpoilzTheme, typography, components, overlay components, catalogue screen
- App module with Hilt DI, Navigation Compose, placeholder screens (Home, Watchlist, Settings, Diagnostics)
- FakeFeed test app with fictional social feed posts
- GitHub Actions CI workflow (build, test, lint, architecture checks)
- Test runner and emulator setup scripts
- Documentation: README, TESTING.md, PROGRESS.md, KNOWLEDGE.md

### Architecture Decisions (ADRs)
- ADR-01: Pure-Kotlin detection core
- ADR-02: Hilt with KSP for DI
- ADR-03: Accessibility service for reading and overlay
- ADR-04: Tiered detection, AI last
- ADR-05: Local-first, BYOK for cloud
- ADR-06: Per-post overlay windows
- ADR-07: Opaque scrim as default cover
- ADR-08: No face/person identification
- ADR-09: FakeFeed test app for e2e

## [1.0.0] - TBD

### Added
- Initial release