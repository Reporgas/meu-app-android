---
name: writing-plans
description: Turn an approved design into small, verifiable tasks before building. Use after brainstorming, when the goal is clear and the work needs to be broken down. A plan is a list of tasks with exact files, exact code, and a check per task.
---

# Writing Plans

## What a good plan is

A plan turns "build X" into a list of tasks where each task is:

- **Small** — one task takes roughly 2–5 minutes of focused work, not an hour.
- **Exact** — it names the file(s), the change, and the code or behavior expected. No "update the UI somehow."
- **Verifiable** — it says how to check the task worked (a test, a command, a screen to look at).
- **Ordered** — tasks run in dependency order; nothing depends on a task that comes later.

If a task cannot be written this way, it is not one task — split it.

## Process

### 1. Start from the agreed goal

Use the spec saved by brainstorming. If there is no written spec, stop and get one — planning on a fuzzy goal produces a fuzzy plan.

### 2. Break it down

- List the pieces in the order they must be built (foundation first: data/models, then logic, then UI).
- For each piece, write tasks of 2–5 minutes each.
- Each task gets: the exact file path(s), what changes, and how to verify it.
- Mark tasks that are risky or uncertain. Risky tasks go early, so surprises surface before most of the work is done.

### 3. Review the plan before building

- Read the plan as if you were the one executing it cold. Is any step ambiguous? Would two people do it differently? Fix the ambiguity.
- Check the total size. If the plan has 40 tasks, the goal is probably too big — cut scope or split the work into phases.
- Get the user's sign-off on the plan when the work is large or irreversible. A two-line "looks right" is enough.

### 4. Execute and track

- Work through tasks in order. Mark each done only after its verification step passed.
- If a task turns out to be bigger than planned, stop and split it — do not silently expand it.
- If a task becomes unnecessary, remove it and note why. A plan is a living list, not a contract.

## Rules

- Never start building without a plan when the work has more than three steps.
- Never write a plan that is just a restatement of the goal ("1. Build app, 2. Test app, 3. Done"). That is not a plan.
- Keep the plan visible: the user should be able to see progress (task 4 of 12 done).
- A plan is not a promise of time. Do not estimate hours you cannot defend; estimate task counts instead.

## Source

Adapted from the `writing-plans` skill in obra/superpowers (MIT license) — https://github.com/obra/superpowers
