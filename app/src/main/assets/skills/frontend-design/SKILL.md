---
name: frontend-design
description: Design distinctive, intentional user interfaces instead of generic AI-looking screens. Use when building or redesigning any UI — a Synapse screen, a generated app, or a web page. Aim for a real design point of view, not a template.
---

# Frontend Design

## The goal

A screen should look designed on purpose, not assembled from defaults. Before writing layout code, decide the design point of view in one sentence: what is this screen for, and what should the user feel in the first second?

## Principles

1. **One idea per screen.** Pick the single most important action or piece of information and make it impossible to miss. Everything else is secondary and must look secondary.
2. **Typography is the design.** Choose a clear hierarchy (one display size, one body size, one small size), generous line height, and real contrast. Never use more than two font families.
3. **Color with intent.** One accent color for actions, neutrals for everything else. Color means something: the same accent must not mean "primary action" in one place and "decoration" in another.
4. **Space is a feature.** Generous, consistent spacing beats decoration. If a screen feels crowded, remove something — do not shrink the font.
5. **Motion earns its place.** Animations must explain a change (where did this come from, where did it go). Decorative motion that slows the user down is a bug.
6. **Design the states, not just the happy path.** Empty state, loading state, error state, and offline state are part of the design. An empty screen that says nothing is unfinished.
7. **Respect the platform.** Follow Android (Material) conventions for navigation, touch targets (at least 48dp), and dark mode. A screen that fights the platform feels wrong even if it looks pretty.

## Avoid the generic AI look

- No purple-blue gradients as a default background.
- No generic card grids with identical rounded corners everywhere.
- No lorem-ipsum-like placeholder text in the final product.
- No icons used as decoration where a label would be clearer.

## Process

1. State the screen's job in one sentence.
2. Sketch the hierarchy: what is biggest, what is second, what can be removed.
3. Choose type scale, accent color, and spacing scale — write them down before coding.
4. Build the happy path, then the empty, loading, and error states.
5. Check on a real phone: thumb reach, readability in sunlight, dark mode, and the smallest screen size you support.
6. Remove one element. If nothing breaks, it was decoration.

## Source

Adapted from the `frontend-design` skill in anthropics/skills (Apache 2.0) — https://github.com/anthropics/skills
