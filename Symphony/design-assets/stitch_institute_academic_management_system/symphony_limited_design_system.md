---
name: "Meridian IT Institute Design System"
description: "Architectural, high-clarity design system for an enterprise IT certification institute covering public discovery, exam portals, and multi-role operations."
---

## Overview

Meridian IT Institute serves working engineers, university candidates, faculty, advisors, and administrators across a unified certification and exam platform. The visual language balances **academic authority** with **operational precision**: warm sand-tinted surfaces, deep ocean teal for primary actions, coral amber for urgent deadlines and calls to action, and crisp architectural framing with hairline borders rather than heavy shadows.

## Colors

The palette pairs a deep ocean teal primary with a high-contrast coral amber secondary accent over neutral, warm-tinted light surfaces. Semantic status colors (`success`, `warning`) are reserved strictly for enrollment, payment, and exam status indicators and never used decoratively.

- **Primary:** Deep ocean teal (`#003441` / `#0F4C5C`) anchors navigation bars, primary buttons, and active states.
- **Secondary:** Coral amber (`#A04100` / `#FD7729`) highlights registration deadlines, entrance exam CTAs, and key actions.
- **Surfaces:** Neutral, low-glare surfaces (`#F9F9FA` base, `#FFFFFF` cards, `#F3F4F5` / `#EDEEEF` tonal containers) keep dense schedules and fee tables legible.

```yaml
colors:
  success: "#146C2E"
  on-success: "#FFFFFF"
  success-container: "#D3F8DC"
  on-success-container: "#0B461C"
  warning: "#8F4E00"
  on-warning: "#FFFFFF"
  warning-container: "#FFE8CC"
  on-warning-container: "#5C3000"
  light:
    primary: "#003441"
    on-primary: "#FFFFFF"
    primary-container: "#0F4C5C"
    on-primary-container: "#D6F0F8"
    secondary: "#A04100"
    on-secondary: "#FFFFFF"
    secondary-container: "#FFE2D1"
    on-secondary-container: "#5E2300"
    tertiary: "#482700"
    on-tertiary: "#FFFFFF"
    tertiary-container: "#F5E4D3"
    on-tertiary-container: "#482700"
    error: "#BA1A1A"
    on-error: "#FFFFFF"
    error-container: "#FFDAD6"
    on-error-container: "#93000A"
    background: "#F9F9FA"
    on-background: "#191C1D"
    surface: "#F9F9FA"
    surface-dim: "#D9DADB"
    surface-bright: "#FFFFFF"
    surface-container-lowest: "#FFFFFF"
    surface-container-low: "#F3F4F5"
    surface-container: "#EDEEEF"
    surface-container-high: "#E7E8E9"
    surface-container-highest: "#E1E2E4"
    on-surface: "#191C1D"
    surface-variant: "#DCE4E7"
    on-surface-variant: "#40484B"
    outline: "#70787C"
    outline-variant: "#C0C8CB"
    inverse-surface: "#2E3132"
    inverse-on-surface: "#F0F1F2"
    inverse-primary: "#9ACEE1"
  dark:
    primary: "#9ACEE1"
    on-primary: "#003542"
    primary-container: "#0F4C5C"
    on-primary-container: "#D6F0F8"
    secondary: "#FFB693"
    on-secondary: "#562000"
    secondary-container: "#7A3000"
    on-secondary-container: "#FFDBCC"
    tertiary: "#F3BC87"
    on-tertiary: "#492901"
    tertiary-container: "#623D13"
    on-tertiary-container: "#FFDCBE"
    error: "#FFB4AB"
    on-error: "#690005"
    error-container: "#93000A"
    on-error-container: "#FFDAD6"
    background: "#111415"
    on-background: "#E1E2E4"
    surface: "#111415"
    surface-dim: "#111415"
    surface-bright: "#37393B"
    surface-container-lowest: "#0C0F10"
    surface-container-low: "#191C1D"
    surface-container: "#1D2021"
    surface-container-high: "#282A2B"
    surface-container-highest: "#333536"
    on-surface: "#E1E2E4"
    surface-variant: "#40484B"
    on-surface-variant: "#C0C8CB"
    outline: "#8A9295"
    outline-variant: "#40484B"
    inverse-surface: "#E1E2E4"
    inverse-on-surface: "#2E3132"
    inverse-primary: "#306576"
```

## Typography

A three-family technical hierarchy pairs **Outfit** for geometric, authoritative display and section headings, **Geist** for crisp, high-legibility body copy and UI controls, and **Geist Mono** for roll numbers, certificate verification codes, fees, and timestamps. Every display and headline level above `32px` includes a `-mobile` counterpart.

```yaml
typography:
  display-lg:
    fontFamily: "Outfit"
    fontSize: 48px
    fontWeight: 700
    lineHeight: 54px
    letterSpacing: -0.02em
  display-lg-mobile:
    fontFamily: "Outfit"
    fontSize: 32px
    fontWeight: 700
    lineHeight: 38px
    letterSpacing: -0.02em
  headline-lg:
    fontFamily: "Outfit"
    fontSize: 34px
    fontWeight: 600
    lineHeight: 40px
    letterSpacing: -0.015em
  headline-lg-mobile:
    fontFamily: "Outfit"
    fontSize: 26px
    fontWeight: 600
    lineHeight: 32px
    letterSpacing: -0.01em
  headline-md:
    fontFamily: "Outfit"
    fontSize: 24px
    fontWeight: 600
    lineHeight: 30px
    letterSpacing: -0.01em
  headline-sm:
    fontFamily: "Outfit"
    fontSize: 20px
    fontWeight: 600
    lineHeight: 26px
    letterSpacing: 0em
  title-lg:
    fontFamily: "Geist"
    fontSize: 18px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: 0em
  title-md:
    fontFamily: "Geist"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 22px
    letterSpacing: 0em
  body-lg:
    fontFamily: "Geist"
    fontSize: 16px
    fontWeight: 400
    lineHeight: 24px
    letterSpacing: 0em
  body-md:
    fontFamily: "Geist"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 21px
    letterSpacing: 0em
  body-sm:
    fontFamily: "Geist"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 18px
    letterSpacing: 0.01em
  label-lg:
    fontFamily: "Geist"
    fontSize: 14px
    fontWeight: 500
    lineHeight: 20px
    letterSpacing: 0.01em
  label-md:
    fontFamily: "Geist"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
    letterSpacing: 0.02em
  label-sm:
    fontFamily: "Geist"
    fontSize: 11px
    fontWeight: 500
    lineHeight: 14px
    letterSpacing: 0.03em
  mono-md:
    fontFamily: "Geist Mono"
    fontSize: 13px
    fontWeight: 500
    lineHeight: 18px
    letterSpacing: 0em
```

## Layout & Spacing

Desktop layouts use a **Fixed-Max-Width 12-Column Grid** (`max-w-7xl`, `1280px` container) with `24px` page margins and `24px` grid gutters, collapsing cleanly to single-column stacks on smaller viewports. All spacing follows a strict `4px` / `8px` rhythm. Internal component padding (`gutter-sm`, `gutter-md`) is kept distinct from section-level vertical rhythm (`section`).

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 16px
  gutter-lg: 24px
  gutter-xl: 32px
  section: 56px
  page-margin: 24px
```

## Elevation & Depth

Meridian IT Institute uses **Sharp Architectural** depth: flat tonal layering (`surface` → `surface-container-low` → `surface-container-lowest`) paired with crisp `1px` hairline borders (`outline-variant`). Drop shadows are omitted on cards and panels to keep data tables, exam schedules, and forms crisp and distraction-free.

## Shapes

Corners are restrained and architectural (`4px` to `8px` across inputs, buttons, and cards), reinforcing technical precision. Full pill radii (`9999px`) are reserved exclusively for status badges and compact filter chips.

```yaml
rounded:
  sm: 4px
  DEFAULT: 6px
  md: 8px
  lg: 12px
  full: 9999px
```

## Motion & Micro-interaction

Interactions are immediate and mechanical. Hover and focus transitions resolve in `100ms`, while tab switches and modal reveals decelerate over `200ms`. Nothing loops or bounces, and `prefers-reduced-motion` is respected.

```yaml
motion:
  state-change:
    duration: 100ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 200ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 150ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

- **Tone of voice:** Authoritative, clear, and transparent. Avoid marketing fluff; state exact fees, durations, exam modes, and deadlines upfront.
- **Capitalisation:** Sentence case for headings, form labels, and navigation; title case for certification names (e.g., *Oracle Database OCA*) and level names (*Basic*, *Advanced*).
- **Terminology:** Use *Subject* for certification programs, *Class* for scheduled cohorts, *Candidate* for exam applicants, *Roll Number* for exam IDs, and *Advisor* for admissions/fee staff.
- **Action labels:** Use outcome-oriented verbs (*Check Result*, *Verify Certificate*, *Apply for Exam*, *Book Counseling*).
- **Numbers & dates:** Use `tabular-nums` for all fees (`$6,000`, `$4,275`), durations (`6 months`), seat counts (`18 / 24 seats`), and dates (`Dec 18, 2026`).

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Badge** → `@components/badge.html` — `badge-numeric`, `badge-dot`
- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Input Field** → `@components/input-field.html` — `input-field-text`, `input-field-icon`
- **Table** → `@components/table.html` — `table-standard`, `table-interactive`, `table-selectable`
- **Tabs** → `@components/tabs.html` — `tabs-horizontal`, `tabs-with-icon`
