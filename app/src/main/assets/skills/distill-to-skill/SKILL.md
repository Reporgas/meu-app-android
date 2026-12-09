---
name: distill-to-skill
description: Turn a book, long video transcript, podcast, course, or interview into a small set of executable skills. Use when the user asks to distill, extract, or "turn this book/video/podcast into a skill" — i.e. they want the frameworks, principles, and methods inside long-form content converted into reusable skills an agent can invoke in real situations. Not for simple summaries, book reviews, or imitating the author's voice.
---

# Distill to Skill

## The goal

Reading, watching, or listening is not the same as being able to use what was learned. This skill turns long-form content into executable skills: the methods inside it, extracted, verified against the source, and packaged so an agent can invoke them later instead of letting them rot in notes.

Distill methods, not content. A summary compresses; a skill answers "what do I do, when, and how do I know it worked?"

## What to distill — and what not to

Distill: decision frameworks, mental models, step-by-step procedures, checklists, calculation rules, troubleshooting flows, principles with clear conditions.

Do NOT distill: excerpts, plot summaries, opinions without a method attached, the author's persona or speaking style, or anything you cannot verify against the source text.

## Before you start

1. **Get the source text.** PDF, EPUB, plain text, subtitles, or a transcript file. Never distill from memory — if there is no text, stop and ask the user for it. For video/audio, get a transcript first.
2. **Get the metadata.** Title + author + year (books) or title + creator + date (video/podcast/course). This names the output and anchors the audit trail.
3. **Get the purpose.** Learning/reference → one compact skill. Daily workflow use or combining across sources → a small pack with a router. If unsure, start with one skill.
4. **Pilot with one source.** Unless the user explicitly says "batch", distill one item first and confirm the pipeline works before doing more.

## The pipeline

### Stage 0 — Understand the whole source

Read the full text (in chunks if long). Write a short overview before extracting anything:

- The core argument in 2–3 sentences.
- The skeleton: main parts and how they connect.
- Key terms, defined in the author's own sense.
- What the author gets wrong or leaves out — your critical read.
- Show this to the user and confirm the skeleton is right before continuing.

### Stage 1 — Extract in five lenses

Go through the source five times, once per lens. Each pass produces candidate units — one method per unit, each with a source location (chapter, page, or timestamp):

1. **Frameworks** — decision frameworks, mental models, processes, workflows.
2. **Principles** — rules, checklists, formulas, thresholds, "always/never" statements.
3. **Cases** — worked examples from the source, marked as the author's own examples.
4. **Counter-examples** — failure modes and warnings the source explicitly cautions against.
5. **Glossary** — key concepts the methods depend on, defined briefly.

Coverage check: compare the candidate list against the Stage 0 skeleton. Every major task the source promises must have a candidate or a recorded reason it was left out. Never claim "nothing missing" without this check.

### Stage 2 — Verify every candidate (three checks)

A candidate becomes a skill only if it passes all three:

- **V1 — Sourced:** the source text actually supports the method as stated, within its stated limits. A mechanism explained fully in one place can pass.
- **V2 — Executable:** given a new, legal input, an agent could run the method and check the result. Vague advice fails.
- **V3 — Useful:** it prevents a real omission, standardizes a decision, or makes delivery more reliable. Author originality is not required.

Sort failures into: reference-only (true but not executable — keep as background), needs-review (gaps in source or conditions), rejected (fails a check — keep the reason on file). Show the user the four groups and get a light confirmation before building.

### Stage 3 — Build capability cards

For each verified unit, write one card with six parts:

- **R — Reason:** what problem this solves, and when to use it.
- **I — Intent:** the trigger conditions, phrased so an agent can recognize them.
- **A1 — Author's example:** the source's own example, or an explicitly labelled synthetic exercise if the source has none. Never present a synthetic example as the author's.
- **A2 — The method:** the steps, in imperative form, with inputs, branches, and a clear completion standard.
- **E — Edge cases:** where it does not apply, and the common mistakes.
- **B — Boundaries:** what is out of scope, and what to do instead.

### Stage 4 — Pressure-test

For each card, actually run it on a representative task with fresh input and check the output against the completion standard. A card that was never executed is not done. Failed cards go back to Stage 3; if they fail twice, demote them to reference-only.

### Stage 5 — Compile and deliver

Assemble the cards into the final skill(s): one skill for a single source, or a small pack (one router skill + a few standalone skills) when several units are strong enough to stand alone. Each skill gets a frontmatter `description` that states its trigger conditions clearly. Ask the user where to install the result, and hand over a short digest: what was distilled, what was rejected and why, and one example task each skill handles.

## Quality rules

- Every capability must pass all three verification checks.
- Every card must have all six parts; a missing author's example is labelled, never faked.
- Quotes from the source stay short (one short passage per point).
- Keep the audit trail: candidates, rejected units with reasons, and the coverage check. Generated output is not silently overwritten — if the user edited a delivered skill by hand, ask before replacing it.

## Source

Method adapted from the `cangjie-skill` project by kangarooking (MIT) — https://github.com/kangarooking/cangjie-skill — rewritten in own words and simplified for a single-agent context (sequential passes instead of parallel sub-agents).
