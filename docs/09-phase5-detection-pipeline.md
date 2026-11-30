# 09 — Phase 5: Detection Pipeline (Tiers T0–T2, Media Analysis, Cache, Evaluation)

**Prerequisites:** Phases 1–4 complete.
**Goal:** replace forced verdicts with real decisions from a tiered detector that is cheap, explainable and measurable. AI (T3) arrives in Phase 6 behind an interface that exists now with a fake implementation.

## 1. Inputs
- 01 (definitions, sensitivity, FR-05, FR-08, FR-09, FR-11, FR-14, NFR-03, NFR-09), 02 §3–4, 06 (lexicon), 04 §6–8.

## 2. Detection design (binding behaviour; algorithms are yours to refine)

**Principle:** a title mention alone is *not* a spoiler. A spoiler needs **relevance** (post is about a watch item) **and** **spoiler evidence** (specific plot/ending/twist/leak signal), weighted by sensitivity.

### T0 — Normalization and relevance
- Normalize all text: Unicode NFKC, case fold, strip diacritics where safe, collapse repeats ("sooooo"), unify hashtags, handle zero-width characters and look-alike obfuscation of letters (e.g., spaced letters "s p o i l e r", symbol substitutions) conservatively.
- Match watch item names, aliases, hashtags and entities with an efficient multi-pattern matcher plus bounded fuzzy matching (edit distance by length), word-boundary aware for Latin and script-aware for others.
- Output a **relevance score per watch item** and matched signals (name, hashtag, neutral entity, spoiler-risk entity). No relevance for any item → `SAFE`, stop (this is the path for ~all unrelated posts).

### T1 — Spoiler-intent scoring
- Score generic spoiler terms and phrases (lexicon, weighted, language-aware, with negation and "no spoilers" handling: a post saying "no spoilers" lowers score but does not zero it), proximity to title signals, presence of spoiler-risk entities, structural cues (all-caps "SPOILER", "ending explained", "post-credit", "leaked").
- Neutral/marketing cues (trailer, teaser, release date, tickets) reduce score.
- Combine signals with an explainable model (e.g., weighted logistic or additive score with caps); expose per-signal contributions in the verdict trace.
- Apply sensitivity thresholds (Light/Balanced/Strict). Decisions: `COVER`, `SAFE`, `UNDECIDED` (gray zone, needs T2/T3).

### T2 — Media evidence
- Only for posts with `UNDECIDED` or when relevance exists but caption is uninformative.
- **ScreenCapturer** (`:core:screen`): capture via the accessibility screenshot API (rate-limited; handle its error codes, secure-window blocks, and failures by failing open), crop to `mediaBounds`, downscale to a bounded size, never persist to disk, discard promptly.
- **OCR** with ML Kit text recognition on the crop; Latin always, Devanagari when enabled. Text from OCR re-enters T0/T1 as `extraTexts`.
- **Perceptual hash** of the crop for caching and near-duplicate detection (memes repost heavily).
- **Video:** sample at most N frames per post per dwell (config, default 2 at first sight and 1 after 1.5 s), never continuously.

### T3 — AI (interface now, implementation in Phase 6)
- Called only if still `UNDECIDED`, budget allows, and AI enabled. A fake implementation with scripted outputs is used in tests now.

### Cache
- Key: `(textHash, imagePHash?, watchlistVersion, sensitivityVersion)`. In-memory LRU (bounded) plus Room-backed cache with TTL; invalidated on watchlist/sensitivity change. Cache both COVER and SAFE verdicts. Near-duplicate image hits (Hamming distance threshold) reuse verdicts only when caption relevance signals match.

### Feedback adaptation (FR-08)
- Per watch item threshold offset adjusted by "Not a spoiler" (raise threshold) and "Reveal then continued…" is *not* treated as negative feedback. Bounded, decaying, resettable, deterministic given the same history; unit-tested.

### Budget manager (FR-11)
- Token buckets per minute and per day for T2 captures and T3 calls; global kill under low battery/power-saver (config); exposes remaining budget to Diagnostics.

## 3. Tasks

1. **Research** (KNOWLEDGE.md): Unicode normalization pitfalls, Aho-Corasick/trie implementation options in pure Kotlin, Hamming distance on 64-bit hashes, ML Kit text recognition model options and sizes, accessibility screenshot API behaviour and error codes, rate limits.
2. **Implement T0/T1** in `:core:detection` (pure Kotlin) with the interfaces in 02 §4, `DetectionContext` holding the compiled `WatchlistSnapshot` and settings.
3. **Implement MediaAnalyzer** in `:core:screen` (capture, crop, OCR, phash) behind the interface; fakes for tests.
4. **Tier orchestrator** with budgets, timeouts per tier (T0/T1 synchronous; T2 ≤ 400 ms soft limit; T3 ≤ 3 s soft limit), cancellation on post leaving screen, and conversion of any failure to a SAFE verdict with `ERROR` reason (fail open).
5. **Verdict cache** and **feedback adaptation**.
6. **Wire detection into the screen-reading flow and overlay** from Phases 3–4: posts → verdicts → overlay commands. Respect "checking cover" policy and its timeout.
7. **Diagnostics reason traces:** show last N verdicts with tier, score, signal contributions and timings (debug and opt-in release), content truncated and in-memory only.
8. **Evaluation harness (L6)** in `:testing:fixtures` + a Gradle task:
   - **Synthetic corpus builder:** author ≥ 600 labelled posts across ≥ 6 **fictional** franchises, in English, transliterated Hindi/Telugu, and mixed scripts, covering: explicit plot reveals, ending/twist discussions, leaked scene descriptions, reaction-only posts, trailers, release-date news, merch, unrelated posts, posts mentioning a title in non-spoiler ways, adversarial cases (obfuscated spoilers, "no spoilers but…", sarcasm, quoting fan theories, spoiler tags), look-alike names that should not match.
   - Labels per post: expected decision under each sensitivity, expected category.
   - **Metrics:** precision, recall, F1, false-positive rate on (a) marketing/neutral posts about watched titles, (b) unrelated posts; per sensitivity; per language; per tier contribution; share of posts reaching T2/T3.
   - A report generated as Markdown (`docs/EVALUATION.md`) and a CI check that fails if metrics regress beyond tolerance relative to a stored baseline.
   - Separate **held-out** subset not used for tuning; report both.
9. **Microbenchmarks** for T0/T1 (04 §8).
10. **FakeFeed scenarios:** add `spoiler_mix` (text), `ocr_memes` (text rendered into images), `neutral_marketing`, `unrelated_noise`, `dupes_and_reposts`, with ground truth. Extend L4 assertions to check the overlay appears only on expected posts.

## 4. Deliverables
- Working T0–T2 pipeline integrated end to end on FakeFeed.
- Evaluation harness, corpus, baseline metrics and report.
- Cache, budgets, feedback adaptation, traces.
- Tag `phase5-complete`.

## 5. Acceptance criteria
- [ ] On the held-out evaluation subset (Balanced, T0–T2 only): recall ≥ 0.90 on text-evident spoilers; false-positive rate ≤ 0.05 on neutral/marketing posts about watched titles; ≤ 0.02 on unrelated posts. If unmet, tune and iterate; if still unmet, document the gap with analysis and an improvement plan (the gate is passed only if the shortfall is ≤ 0.03 absolute and the owner is informed).
- [ ] Light/Strict behave monotonically: Strict covers a superset of Balanced, which covers a superset of Light (property test across the corpus).
- [ ] Obfuscation and multilingual cases meet a recall of ≥ 0.80 within their subsets; failures are listed in `docs/KNOWN_ISSUES.md`.
- [ ] Text-only path median ≤ 5 ms and p95 ≤ 20 ms per post on the benchmark corpus (record hardware).
- [ ] ≥ 90% of unrelated posts exit at T0 (measured) and never trigger capture or OCR (test with call counters).
- [ ] OCR path: FakeFeed `ocr_memes` posts with spoiler text rendered into the image are covered with ≥ 85% recall; neutral memes are not covered (L4).
- [ ] Cache: repeated posts hit the cache (≥ 95% hit rate in `dupes_and_reposts`); cache invalidates on watchlist change (tests).
- [ ] Budget limits enforced; behaviour under exhaustion degrades to T0/T1 without errors (tests with virtual time).
- [ ] Any exception injected into any tier results in a SAFE verdict and a logged reason code; the feed remains usable (tests).
- [ ] The overlay shows only the allowed generic label for all categories (re-run Phase 4 leak test with the real pipeline).
- [ ] End to end on FakeFeed: overlay appears on expected posts within ≤ 250 ms of the post stabilising for text-evident spoilers (L4 timing, recorded).
- [ ] Feedback adaptation: after N "Not a spoiler" events the matching pattern stops covering (test), and reset restores the baseline (test).
- [ ] Evaluation CI check passes; `docs/EVALUATION.md` is generated and committed.

## 6. Tests required
L1 heavy (matchers, scoring, property tests, fuzzing for normalization), L2 (cache persistence), L4 (end-to-end), L6 (evaluation), microbenchmarks, failure injection.

## 7. Pitfalls
- Common-word titles produce false positives; require stronger evidence or additional relevance signals when a title is a common word (derive "commonness" from alias length/dictionary heuristics you design, document).
- Over-tuning to the synthetic corpus: keep the held-out set untouched and add new adversarial cases from the owner's real-world dogfooding during later phases.
- ML Kit OCR cost: capture rate-limits and cropping keep it cheap; never OCR full screens.
- Privacy: no image or text persistence beyond the in-memory trace window.

## 8. Out of scope
AI backends (Phase 6), consent and onboarding (Phase 7), additional apps.

## 9. Handoff
Report per 00 §8, with `docs/EVALUATION.md`, a recording of FakeFeed covering only expected posts, performance numbers, and the known failure patterns.
