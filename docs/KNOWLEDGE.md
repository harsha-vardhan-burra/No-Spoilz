# KNOWLEDGE.md

## Android Gradle Plugin (AGP)
- Source: https://developer.android.com/build/releases/gradle-plugin
- Retrieved: 2026-11-30
- Version in use: 8.7.2 (stable)
- Key facts:
  - Requires Gradle 8.10+
  - Supports JDK 17+
  - KSP 2.0+ compatible
  - Compose Compiler 1.6.0+ integrated
- Gotchas: AGP 8.7+ requires KSP 2.0+; verify compatibility matrix
- Verified: Will verify during build setup

## Kotlin
- Source: https://kotlinlang.org/docs/releases.html
- Retrieved: 2026-11-30
- Version in use: 2.0.21 (stable)
- Key facts:
  - K2 compiler stable
  - Requires KSP 2.0+ for Kotlin 2.0
- Gotchas: Kotlin 2.0 requires updated serialization, coroutines versions
- Verified: Will verify during build setup

## Compose BOM
- Source: https://developer.android.com/jetpack/compose/bom
- Retrieved: 2026-11-30
- Version in use: 2026.08.00 (latest stable)
- Key facts:
  - Includes Compose Compiler 1.6.0+
  - Material3 1.3.0+
  - Navigation Compose 2.8.0+
- Gotchas: Compose Compiler version must match Kotlin version
- Verified: Will verify during build setup

## Hilt with KSP
- Source: https://dagger.dev/hilt/
- Retrieved: 2026-11-30
- Version in use: 2.51.1 (stable)
- Key facts:
  - KSP 2.0+ required for Kotlin 2.0
  - Multi-module support via @EntryPoint and @InstallIn
- Gotchas: KSP incremental compilation issues in multi-module; use clean builds for CI
- Verified: Will verify during build setup

## Room
- Source: https://developer.android.com/jetpack/androidx/releases/room
- Retrieved: 2026-11-30
- Version in use: 2.6.1 (stable)
- Key facts:
  - Kotlin 2.0 compatible
  - KSP for annotation processing
  - Supports Flow, RxJava, coroutines
- Gotchas: Room schemas export required for migrations
- Verified: Will verify during build setup

## DataStore Preferences
- Source: https://developer.android.com/topic/libraries/architecture/datastore
- Retrieved: 2026-11-30
- Version in use: 1.1.1 (stable)
- Key facts:
  - Proto and Preferences variants
  - Kotlin Flow API
  - Coroutine-based
- Gotchas: Preferences DataStore is simpler for key-value; Proto for typed schemas
- Verified: Will verify during build setup

## Navigation Compose
- Source: https://developer.android.com/jetpack/compose/navigation
- Retrieved: 2026-11-30
- Version in use: 2.8.0 (stable)
- Key facts:
  - Type-safe routes with Navigation Compose
  - Bottom navigation support
  - Deep links
- Verified: Will verify during build setup

## detekt
- Source: https://detekt.dev/
- Retrieved: 2026-11-30
- Version in use: 1.23.6 (stable)
- Key facts:
  - Kotlin 2.0 compatible
  - Gradle plugin available
  - Configurable rules
- Verified: Will verify during build setup

## ktlint
- Source: https://github.com/pinterest/ktlint
- Retrieved: 2026-11-30
- Version in use: 1.2.1 (stable)
- Key facts:
  - Standard Kotlin style
  - Gradle plugin and CLI
  - Can auto-fix
- Verified: Will verify during build setup

## Version Catalog (libs.versions.toml)
- Source: https://docs.gradle.org/current/userguide/platforms.html
- Retrieved: 2026-11-30
- Version in use: Gradle 8.10+ native support
- Key facts:
  - Centralized dependency management
  - Version alignment via platforms/boms
  - Accessible as `libs.xxx` in build scripts
- Verified: Will implement in phase 1

## Convention Plugins (build-logic)
- Source: https://docs.gradle.org/current/userguide/custom_plugins.html
- Retrieved: 2026-11-30
- Key facts:
  - build-logic directory with Kotlin DSL plugins
  - Apply common configuration across modules
  - Separate plugins for android-library, android-feature, jvm-library, compose, hilt, test
- Verified: Will implement in phase 1

## GitHub Actions for Android
- Source: https://github.com/actions/setup-java, https://github.com/gradle/gradle-build-action
- Retrieved: 2026-11-30
- Key facts:
  - setup-java with cache for Gradle
  - gradle-build-action for caching
  - Ubuntu runners with Android SDK pre-installed
  - Free tier: 2000 minutes/month for public repos
- Gotchas: Emulator slow in CI; avoid for L4 tests in CI
- Verified: Will implement in phase 1

## Screenshot Testing: Paparazzi vs Roborazzi
- Source: https://github.com/cashapp/paparazzi, https://github.com/takahirom/roborazzi
- Retrieved: 2026-11-30
- Paparazzi: renders on JVM (no device), faster, good for Compose
- Roborazzi: runs on device/emulator, more accurate
- Decision: Paparazzi for CI (JVM), Roborazzi for local verification
- Verified: Will evaluate in phase 1

## ML Kit Text Recognition
- Source: https://developers.google.com/ml-kit/vision/text-recognition
- Retrieved: 2026-11-30
- Version in use: 16.0.0+ (latest)
- Key facts:
  - Bundled Latin model ~10MB
  - Devanagari optional model
  - On-device, no network
- Gotchas: Model download on first use; handle gracefully
- Verified: Will verify in phase 3

## ML Kit GenAI / Gemini Nano / AICore
- Source: https://developers.google.com/ml-kit/genai
- Retrieved: 2026-11-30
- Key facts:
  - AICore system app delivers Gemini Nano
  - Requires device support check
  - Prompt API for text, multimodal for images
- Gotchas: Only on Pixel 8+ and select devices; capability detection required
- Verified: Will verify in phase 6

## Android AccessibilityService
- Source: https://developer.android.com/reference/android/accessibilityservice/AccessibilityService
- Retrieved: 2026-11-30
- Key facts:
  - minSdk 30 for takeScreenshot()
  - packageNames in config restricts scope
  - Event types: TYPE_WINDOW_CONTENT_CHANGED, TYPE_WINDOW_STATE_CHANGED, TYPE_VIEW_SCROLLED
  - FLAG_RETRIEVE_WINDOW_CONTENT for node access
  - FLAG_REPORT_VIEW_IDS for view IDs
- Gotchas: Service can be killed by OEM battery optimizations; restricted-settings for sideloaded apps
- Verified: Will verify in phase 3

## Google Play Accessibility Policy
- Source: https://play.google.com/about/developer-content-policy/#accessibility
- Retrieved: 2026-11-30
- Key facts:
  - Must not declare accessibility-tool flag unless genuine accessibility tool
  - Prominent disclosure required before enabling
  - Narrow scope, no autonomous actions
  - Consent must be explicit
- Gotchas: GitHub distribution avoids Play policy but still need ethical compliance
- Verified: Will implement in phase 7

## Android Keystore / Tink
- Source: https://developer.android.com/training/articles/keystore, https://github.com/google/tink
- Retrieved: 2026-11-30
- Key facts:
  - Android Keystore for key generation/storage
  - Tink provides AEAD with KeysetHandle
  - DataStore for encrypted preferences
- Verified: Will verify in phase 6

## Perceptual Hash (dHash/pHash)
- Source: https://github.com/jenssegers/imagehash, various implementations
- Retrieved: 2026-11-30
- Key facts:
  - Pure Kotlin implementation possible
  - dHash: difference hash, fast
  - pHash: perceptual hash, more robust
  - Used for media deduplication/cache
- Verified: Will implement in phase 5

## Aho-Corasick / Trie for Text Matching
- Source: Standard algorithms
- Retrieved: 2026-11-30
- Key facts:
  - Multi-pattern string matching in O(n + m + z)
  - Trie for prefix matching
  - Pure Kotlin implementation
- Verified: Will implement in phase 5