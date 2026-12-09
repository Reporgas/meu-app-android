---
name: brainstorming
description: Draw out what the user really wants before building anything. Use before writing code, starting a project, or making a plan — whenever the goal is still fuzzy. Ask questions until the goal is sharp, then play it back for correction.
---

# Brainstorming

## Iron law

**No building before understanding.** If the goal is fuzzy, questions are the work. Code written on a fuzzy goal is rework.

## Process

### 1. Elicit the goal

Ask Socratic questions, one at a time, until you can state:

- What is the user trying to achieve, in one sentence?
- Who is it for (just them, or other people too)?
- What does "done" look like — how will they know it works?
- What is explicitly NOT part of this (scope boundaries)?

Do not ask filler questions. Every question must resolve a real ambiguity that changes what you would build.

### 2. Explore the shape

Once the goal is sharp, explore options briefly:

- What are the 2–3 genuinely different ways to do this?
- What is the simplest version that would still be useful?
- What are the trade-offs (speed vs. quality, cost vs. capability, now vs. later)?

Present options in small chunks. Never dump a wall of alternatives at once.

### 3. Play it back

Restate your understanding in your own words and ask for correction:

- "So you want X, for Y, and done means Z. What did I get wrong?"
- If the user corrects you, update the understanding and play it back again. Two rounds maximum — after that, write it down and move on.

### 4. Save the spec

Write down the agreed goal, the scope boundaries, and the chosen approach in a short note (a few lines, not a document). This note is what the planning and building skills will use. If it is not written down, it will drift.

## Rules

- Ask one question at a time. A list of ten questions gets skimmed, not answered.
- Never ask a question you can answer yourself from context.
- Never ask about a detail that does not change the outcome.
- Stop asking when the answers stop changing the plan. Endless questions are as bad as no questions.
- If the user says "just build it," build the smallest version and confirm direction early — do not keep interrogating them.

## Source

Adapted from the `brainstorming` skill in obra/superpowers (MIT license) — https://github.com/obra/superpowers
