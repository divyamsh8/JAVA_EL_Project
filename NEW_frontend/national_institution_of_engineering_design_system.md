---
name: "National Institution of Engineering"
description: "Editorial academic portal design system with ink navy authority, warm archival paper surfaces, brick-maroon accents, antique-gold hairlines, and crisp tabular data."
---

## Overview

The National Institution of Engineering portal embodies the quiet authority of a collegiate academic ledger. Designed for faculty, department heads, students, and parents, it pairs editorial serif headings with a crisp, legible sans-serif for dense academic records, attendance logs, and attainment matrices.

The aesthetic is **Editorial Academic**: warm paper surfaces, ink-navy navigation, hairline rules, and ruled tables replace generic SaaS cards. Restraint is central—no gradients, no glassmorphism, no neon glows, and no decorative shadows. Hierarchy comes from typographic scale, deliberate whitespace, and 1px antique-gold or stone hairlines.

## Colors

The palette anchors on **Ink Navy** (`#1B2A41`) for institutional authority and **Warm Paper** (`#F6F2EA`) as the primary canvas, evoking printed academic registers. **Brick Maroon** (`#8E2C2C`) is used sparingly for urgent academic alerts, active badges, and primary destructive or critical marks. **Antique Gold** (`#B8964A`) provides 1px hairline dividers and active navigation markers. **Sage** (`#2F6B48`) signals good standing and present status, while **Amber** (`#8A4F0E`) marks warnings and pending reviews.

```yaml
colors:
  ink-navy: "#1B2A41"
  on-ink-navy: "#FFFFFF"
  warm-paper: "#F6F2EA"
  warm-paper-low: "#EFE9DD"
  warm-paper-card: "#FCFBF7"
  warm-paper-high: "#E6DFD1"
  brick-maroon: "#8E2C2C"
  on-brick-maroon: "#FFFFFF"
  brick-maroon-soft: "#F7E9E9"
  on-brick-maroon-soft: "#6E1E1E"
  antique-gold: "#B8964A"
  antique-gold-hairline: "#D4C29A"
  sage: "#2F6B48"
  on-sage: "#FFFFFF"
  sage-soft: "#E7F1EB"
  on-sage-soft: "#1F4D32"
  amber: "#8A4F0E"
  on-amber: "#FFFFFF"
  amber-soft: "#FBF0E1"
  on-amber-soft: "#6B3C08"
  primary: "#1B2A41"
  on-primary: "#FFFFFF"
  primary-container: "#223148"
  on-primary-container: "#D5E3FF"
  secondary: "#8E2C2C"
  on-secondary: "#FFFFFF"
  secondary-container: "#F7E9E9"
  on-secondary-container: "#6E1E1E"
  tertiary: "#765A12"
  on-tertiary: "#FFFFFF"
  tertiary-container: "#FFEFD4"
  on-tertiary-container: "#5B4300"
  error: "#9E2A2B"
  on-error: "#FFFFFF"
  error-container: "#FCEAEA"
  on-error-container: "#6E1E1E"
  background: "#F6F2EA"
  on-background: "#1B2A41"
  surface: "#F6F2EA"
  surface-container-lowest: "#FCFBF7"
  surface-container-low: "#F1ECE2"
  surface-container: "#EAE3D5"
  surface-container-high: "#E2DACB"
  on-surface: "#1B2A41"
  on-surface-variant: "#4A5568"
  outline: "#75777E"
  outline-variant: "#D5CEC0"
```

## Typography

A dual-font strategy balances institutional heritage with high-density data legibility. **Libre Baskerville** serves all page titles, section headings, and institutional marks. **Lato** powers all body copy, navigation labels, tables, and form controls, with `tabular-nums` enforced on all numeric columns, USNs, percentages, and timestamps. **Source Code Pro** is reserved for USN identifiers, course codes, and CSV/export tokens.

```yaml
typography:
  display-lg:
    fontFamily: "Libre Baskerville"
    fontSize: 36px
    fontWeight: 700
    lineHeight: 44px
    letterSpacing: -0.4px
  display-lg-mobile:
    fontFamily: "Libre Baskerville"
    fontSize: 26px
    fontWeight: 700
    lineHeight: 34px
    letterSpacing: -0.25px
  headline-lg:
    fontFamily: "Libre Baskerville"
    fontSize: 26px
    fontWeight: 700
    lineHeight: 34px
    letterSpacing: -0.2px
  headline-lg-mobile:
    fontFamily: "Libre Baskerville"
    fontSize: 22px
    fontWeight: 700
    lineHeight: 28px
    letterSpacing: -0.15px
  headline-md:
    fontFamily: "Libre Baskerville"
    fontSize: 20px
    fontWeight: 700
    lineHeight: 28px
    letterSpacing: 0px
  headline-sm:
    fontFamily: "Libre Baskerville"
    fontSize: 17px
    fontWeight: 700
    lineHeight: 24px
    letterSpacing: 0px
  title-lg:
    fontFamily: "Lato"
    fontSize: 18px
    fontWeight: 700
    lineHeight: 24px
    letterSpacing: 0px
  title-md:
    fontFamily: "Lato"
    fontSize: 15px
    fontWeight: 700
    lineHeight: 22px
    letterSpacing: 0.1px
  body-lg:
    fontFamily: "Lato"
    fontSize: 15px
    fontWeight: 400
    lineHeight: 22px
    letterSpacing: 0px
  body-md:
    fontFamily: "Lato"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  body-sm:
    fontFamily: "Lato"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 18px
    letterSpacing: 0.1px
  label-lg:
    fontFamily: "Lato"
    fontSize: 14px
    fontWeight: 700
    lineHeight: 20px
    letterSpacing: 0.2px
  label-md:
    fontFamily: "Lato"
    fontSize: 12px
    fontWeight: 700
    lineHeight: 16px
    letterSpacing: 0.3px
  label-sm:
    fontFamily: "Lato"
    fontSize: 11px
    fontWeight: 700
    lineHeight: 14px
    letterSpacing: 0.4px
  mono-sm:
    fontFamily: "Source Code Pro"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
    letterSpacing: 0px
```

## Layout & Spacing

Desktop uses a persistent 256px **Ink Navy** (`#1B2A41`) left sidebar with grouped sections and an **Antique Gold** active indicator, paired with a sticky 64px top bar and a fluid 12-column content canvas (`max-w-7xl`). Mobile (`390px`) collapses to a single-column layout with a 56px top bar and a fixed 5-slot bottom tab bar (`Home`, `Attendance`, `Marks`, `Alerts`, `More`) where all touch targets are at least `44px` tall and tables reflow into stacked cards with zero horizontal scroll.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 16px
  gutter-lg: 24px
  gutter-xl: 32px
  section: 40px
  page-margin: 24px
```

## Elevation & Depth

Flat, archival depth using **hairline borders** (`1px solid #D5CEC0` or `#D4C29A` antique-gold accents) and tonal paper steps (`#F6F2EA` canvas → `#FCFBF7` card surface → `#F1ECE2` table header/hover). No drop shadows, no backdrop blurs, no glassmorphism, and no gradients. Ruled tables use horizontal `1px` rules between rows with crisp column alignment.

## Shapes

Restrained rectangular geometry with `6px–8px` corner radii across cards, inputs, buttons, and table containers. Status chips and pills use `6px` or `9999px` only for compact count badges.

```yaml
rounded:
  sm: 4px
  DEFAULT: 6px
  md: 6px
  lg: 8px
  xl: 8px
  full: 9999px
```

## Motion & Micro-interaction

Motion is calm, tactile, and paper-like. Page transitions use a soft slide-fade, dashboard cards stagger in gently, numeric KPIs count up, and summary cards tilt subtly (`max 4deg`) on pointer hover. A persistent **"Reduce effects"** toggle disables all transforms, staggers, and count-ups into an immediate static fallback, honoring `prefers-reduced-motion`.

```yaml
motion:
  state-change:
    duration: 140ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 240ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 160ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

- **Tone:** Calm, collegial, and precise—like an academic registrar's ledger. Avoids marketing buzzwords and generic SaaS hype.
- **Capitalisation:** Sentence case for all page titles, form labels, and table headers; Title Case only for institutional names and formal document titles.
- **Action Labels:** Verb-object phrases (`Mark Attendance`, `Export CSV`, `Submit Course File`, `Approve Leave`) rather than generic `OK` or `Submit`.
- **Numbers & Identifiers:** Always use `tabular-nums` for attendance percentages (`84.2%`), CIE marks (`22 / 25`), timestamps (`09:15 AM`), and USN codes (`1DM24CS001`).
- **Demo Footer:** Every screen includes the institutional placeholder crest and the `DEMO – fictional data` footer badge.

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Badge** → `@components/badge.html` — `badge-numeric`, `badge-dot`
- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Table** → `@components/table.html` — `table-standard`, `table-interactive`, `table-selectable`
- **Tabs** → `@components/tabs.html` — `tabs-horizontal`, `tabs-with-icon`
