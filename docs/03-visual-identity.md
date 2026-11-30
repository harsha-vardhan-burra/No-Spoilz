# 03 — Visual Identity and Design System

You are designing a brand and implementing it. This file gives you the brief, the constraints and the process. The specific palette, type, icon and layouts are **your decisions**, recorded as ADRs and delivered as design tokens in code.

## 1. Brief

**What NoSpoilz is emotionally:** a calm, protective curtain over a surprise. Cinematic and a little theatrical, never alarmist, never preachy. It should feel like the moment before a film starts: lights dimming, curtain still closed, anticipation intact.

**Personality words:** protective, anticipatory, cinematic, quiet, playful-but-respectful, trustworthy.
**Anti-words (avoid):** warning, danger, censorship, blocked, surveillance, corporate, generic.

**Core metaphor to explore:** curtain / veil / sealed envelope / theatre house lights / a closed door with light underneath. Pick one primary metaphor and use it consistently in the logo, overlay and onboarding. Do not mix three.

## 2. Process you must follow

1. **Write a brand brief** (`docs/design/BRAND.md`): name decision, metaphor, personality, voice and tone rules, 5 do's and 5 don'ts, with reasoning.
2. **Explore** at least three distinct visual directions on paper (short descriptions plus a quick mockup or SVG each). Choose one. Record why the others lost (ADR).
3. **Define tokens** (colour, type, spacing, radius, elevation, motion) as a single source of truth, then implement them in `:core:designsystem` as theme code and resources. No raw values in feature code.
4. **Design the overlay first** (it is the product's face, §4), then onboarding, watchlist, settings, diagnostics.
5. **Build a component catalogue** screen (debug only) showing every component in light/dark and key states.
6. **Capture screenshots** of every screen and overlay state into `docs/design/screens/` and include them in the phase handoff.
7. **Run the checks in §7** and record results.

## 3. Constraints on the identity

- Distinctive, memorable colour theme. **Do not ship the default Material purple baseline, and avoid the generic blue-black-white tech look.** Choose a bold, coherent palette with a clear primary, a secondary, a surface family, and a semantic set (success/neutral/attention) that suits the metaphor. Support light and dark themes with equal care. Dynamic colour (Material You) may be offered as an opt-in setting but is not the default identity.
- Typography: free, open-licensed fonts only (e.g., OFL from Google Fonts), bundled in the app (no runtime downloads). Max two families. Define a type scale with distinct display, title, body, label roles. Verify Devanagari/Telugu fallback renders acceptably in UI text.
- Iconography: a custom adaptive launcher icon (foreground, background, monochrome/themed layer) designed as SVG/vector. Consistent stroke/fill style for in-app icons; use the Material icon set only where it does not clash.
- Imagery: only original, abstract or illustrative assets you create (vector or code-drawn). No film stills, no character art, no trademarked marks, no photos of real people.
- Motion: purposeful and short (150–300 ms for UI, up to 400 ms for the reveal). Respect system "remove animations". Never animate in ways that could cause distraction during scrolling in another app.
- Voice: warm, brief, spoiler-safe. Examples of tone, not copy: "Hold the curtain." / "Still sealed." Avoid exclamation spam and emoji walls.

## 4. The overlay (highest-priority design work)

The overlay appears on top of arbitrary third-party content, in any theme, at any aspect ratio, for fractions of a second while the user scrolls fast. It must therefore be:

- **Opaque enough to be a true cover** (default fully opaque or ≥ 96% opaque scrim). No partial transparency that leaks shapes or colours of the content beneath. Optional backdrop blur is an enhancement only where supported.
- **Legible in under 200 ms:** one dominant line "May spoil <Title>" (truncate long titles with ellipsis, never wrap more than two lines), one small generic category chip, one clear "Reveal" affordance.
- **Instantly recognisable as NoSpoilz** (colour and a small motif/mark), so users trust it is not the app's own UI.
- **Responsive to post shape:** layouts for tall (Reels/Stories-like), square, wide, and very short posts (a compact "pill" cover) with defined minimum sizes; degrade gracefully, never overflow or clip text.
- **Safe on touch:** large hit targets (≥ 48 dp) within the cover; tapping outside the buttons but on the cover does nothing harmful (optionally a gentle shake hint); swipe/scroll gestures pass through to the underlying app (design the touch region carefully, see 08).
- **Accessible:** TalkBack reads "Hidden: may spoil <Title>. Double tap to reveal." Contrast ≥ 4.5:1 for text, 3:1 for UI components. Large-font scaling supported inside size limits.
- **Never leaks:** only the user's own watch-item name and a generic category (00 §7.6).

States to design and screenshot: *Checking…* (undecided), *Covered* (decided), *Revealed* (brief "Cover again" affordance is optional), *Error/unknown* (fail open: no cover), *Compact pill*, *Reduced motion*.

## 5. App screens to design (v1)

1. Onboarding (3–4 steps): promise, how it works, privacy/disclosure (consent step, see 11), enable service guide.
2. Home: protection status (on/paused/service not running), quick pause, protected titles summary, this week's stats.
3. Watchlist: list, add/edit item, seen list, empty state.
4. Settings: apps, sensitivity, AI backend, data (export/import/delete), about/licences.
5. Diagnostics: status checks, last decisions with reason trace, tree dump (debug), battery/OEM help.
6. Quick Settings tile: label and icon for paused/active.

Provide empty, loading, error and permission-missing states for each. Keep flows short; avoid jargon (never say "AccessibilityService" to the user without explaining it in plain words in onboarding).

## 6. Design system deliverables (in `:core:designsystem`)

- `NoSpoilzTheme` with colour scheme, typography, shapes, spacing, elevation, motion tokens.
- Components: primary/secondary/tertiary buttons, chips, list items, text fields, dialogs, switches, banners (status), empty states, the overlay components (cover, pill, checking), step indicator, stats tile.
- Previews for every component in light/dark, 1.0× and 1.5× font scale.
- `docs/design/TOKENS.md` listing tokens, values, usage rules and contrast ratios.

## 7. Design quality checks (record results in `docs/design/CHECKS.md`)

- Contrast audit of every foreground/background pair (script or tool; list ratios).
- Large-text test at 200% font scale on key screens: no clipped or overlapping text.
- TalkBack walkthrough notes for onboarding and overlay (use Accessibility Scanner or manual checks where possible).
- Overlay legibility test over a set of busy and flat backgrounds (use FakeFeed posts with high-contrast, dark, light, photographic-like backgrounds you generate yourself).
- Reduced-motion verification.
- Screenshot tests (golden images) for the component catalogue and the overlay states.

## 8. Acceptance for the identity (checked again at each phase that adds UI)

- [ ] Brand brief, three explored directions, and chosen-direction ADR exist.
- [ ] Tokens implemented once; zero hard-coded colours/strings/dimensions in feature code (lint rule or script to enforce).
- [ ] Launcher icon is adaptive with themed layer; looks right on light/dark launchers.
- [ ] All overlay states designed, implemented and golden-tested.
- [ ] Contrast and font-scale checks pass and are recorded.
- [ ] The palette is recognisably *not* the default Material look, and the owner can describe the brand in one sentence from the screenshots.
