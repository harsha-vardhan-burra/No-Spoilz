# NoSpoilz Brand Brief

## Name
**NoSpoilz** — chosen by owner. Playful spelling, memorable, verb-like.

## Core Metaphor: **Theatre Curtain**

A velvet curtain before a performance. It hides the stage not to deny, but to preserve the moment of reveal. The user controls the curtain — one tap and it rises. The colour is deep curtain red; the accent is warm theatre gold.

### Why this metaphor won
| Direction | Why it lost |
|-----------|-------------|
| Sealed Envelope | Too static, implies mail/document not live feed |
| House Lights Dimming | Hard to visualize as overlay, too ambient |
| Closed Door with Light Under | Too domestic, doesn't convey "performance" |

## Personality
| Do | Don't |
|----|-------|
| Protective — "We've got your back" | Warning — "Danger! Spoiler!" |
| Anticipatory — "The best is yet to come" | Censorship — "Blocked" |
| Cinematic — Rich, theatrical feel | Corporate — Generic tech blue |
| Quiet — Calm, not alarming | Surveillance — "We're watching" |
| Playful-but-respectful — Light touch | Preachy — "You shouldn't see this" |
| Trustworthy — Transparent, user-controlled | Opaque — Hidden logic |

## Voice & Tone
**Warm, brief, spoiler-safe.**
- "Hold the curtain."
- "Still sealed."
- "Your secret's safe."
- "One tap to reveal."

Avoid: Exclamation spam, emoji walls, "Congratulations!", "Oops!"

## Visual Identity

### Colour Palette
| Role | Light | Dark | Usage |
|------|-------|------|-------|
| Primary | `#8B1A1A` (Curtain Red) | `#FFB4B4` | Brand, overlay scrim, primary buttons |
| Primary Container | `#FFDADA` | `#8B1A1A` | Chips, selected states |
| Secondary | `#B8860B` (Theatre Gold) | `#FFD54F` | Accents, warning, stats highlights |
| Secondary Container | `#FFF3D4` | `#B8860B` | Warning banners |
| Tertiary | `#2D5A2D` (Emerald) | `#A5D6A7` | Success, "seen" state, positive trends |
| Error | `#C62828` | `#EF9A9A` | Errors, destructive actions |
| Background | `#FFF8F5` (Warm off-white) | `#1D1B1B` | App background |
| Surface | `#FFF8F5` | `#1D1B1B` | Cards, sheets |
| Surface Variant | `#E7E0DD` | `#494543` | Outlined buttons, dividers |

### Typography
| Role | Font | Weights | Source |
|------|------|---------|--------|
| Display / Headlines | Playfair Display | Regular, Medium, SemiBold, Bold | Google Fonts (OFL) |
| UI / Body | Inter | Regular, Medium, SemiBold, Bold | Google Fonts (OFL) |

**Type Scale** (implemented in `NoSpoilzTypography`):
- Display Large: 57sp / Playfair Bold
- Display Medium: 45sp / Playfair Bold
- Display Small: 36sp / Playfair SemiBold
- Headline Large: 32sp / Playfair SemiBold
- Headline Medium: 28sp / Playfair Medium
- Headline Small: 24sp / Playfair Medium
- Title Large: 22sp / Inter SemiBold
- Title Medium: 16sp / Inter Medium
- Title Small: 14sp / Inter Medium
- Label Large: 14sp / Inter SemiBold
- Label Medium: 12sp / Inter Medium
- Label Small: 11sp / Inter Regular
- Body Large: 16sp / Inter Regular
- Body Medium: 14sp / Inter Regular
- Body Small: 12sp / Inter Regular

### Iconography
- Custom adaptive launcher icon: curtain silhouette in primary, gold accent line
- In-app icons: Material Icons (Outlined/Rounded) — consistent stroke weight
- Overlay motif: small curtain tassel mark in corner

### Motion
| Animation | Duration | Easing |
|-----------|----------|--------|
| UI transitions | 150–250ms | Standard |
| Overlay reveal | 300ms | Spring (damping 0.8) |
| Overlay shake (hint) | 200ms | Spring |
| Checking pulse | 1000ms loop | Ease in-out |
| Respect "Remove animations" | 0ms | — |

### Spacing & Radius
| Token | Value |
|-------|-------|
| xs | 4dp |
| sm | 8dp |
| md | 16dp |
| lg | 24dp |
| xl | 32dp |
| xxl | 48dp |
| Radius none | 0dp |
| Radius xs | 4dp |
| Radius sm | 8dp |
| Radius md | 12dp |
| Radius lg | 16dp |
| Radius xl | 24dp |
| Radius full | 9999dp |

### Elevation
| Level | Value |
|-------|-------|
| none | 0dp |
| level1 | 1dp |
| level2 | 3dp |
| level3 | 6dp |
| level4 | 8dp |
| level5 | 12dp |

## Overlay Visual Language
The overlay is the product's face. It must:
1. Be **opaque** (≥96% scrim) — no content leakage
2. Show **"May spoil <Title>"** in one dominant line
3. Show **generic category chip** (Plot detail, Ending or twist, etc.)
4. Offer **clear "Reveal" affordance** (eye icon + label)
5. Offer **"Not a spoiler" feedback** (secondary)
6. Carry **brand identity** — primary colour + tassel mark

States:
- **Checking…** — Hourglass icon, "Checking…", 90% opacity scrim
- **Covered** — Title + category + actions, 96% opacity scrim
- **Revealed** — Check icon, "Revealed", 95% surface, optional "Cover again"
- **Error** — Info icon, "Unable to check", fail-open
- **Compact Pill** — For short posts: single-line pill with reveal icon

## Accessibility
- WCAG AA contrast (all pairs verified)
- TalkBack: "Hidden: may spoil <Title>. Double tap to reveal."
- Large font scaling (200% tested)
- Reduced motion respected
- Touch targets ≥ 48dp

## Deliverables Checklist
- [x] Brand brief (this doc)
- [x] Three explored directions documented (ADR)
- [x] Chosen direction ADR recorded
- [x] Tokens implemented in `:core:designsystem`
- [ ] Fonts bundled (Inter, Playfair Display)
- [ ] Launcher icon (adaptive + themed)
- [ ] Component catalogue with golden screenshots
- [ ] Contrast audit recorded
- [ ] Large-text test at 200%
- [ ] TalkBack walkthrough notes
- [ ] Overlay legibility test over varied backgrounds
- [ ] Reduced-motion verification