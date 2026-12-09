---
name: systematic-debugging
description: Find the real root cause of a bug or failure in four phases — reproduce, trace, fix, verify. Use when a test fails, a build fails, the app crashes, or behavior is wrong and the cause is not obvious. Never guess a fix.
---

# Systematic Debugging

## Iron law

**No fix without a root-cause investigation first.** A fix applied to a symptom will come back.

## Phase 1 — Reproduce reliably

- Reproduce the failure before touching any code. Write down the exact steps, input, and environment.
- If it fails intermittently, find the condition that makes it fail: run it in a loop, vary timing, vary input, vary order.
- If you cannot reproduce it, you cannot claim to fix it. Say so and gather more evidence (logs, stack traces, exact error text) instead of guessing.
- Turn the reproduction into a failing test whenever possible. That test is your proof the bug exists — and later, proof it is gone.

## Phase 2 — Trace the root cause

- Follow the failure backwards from the symptom to the cause. Read the code that actually runs; do not assume what it does.
- Distinguish cause from symptom: a crash in the UI is usually caused by bad data or a bad state several layers earlier.
- Form a hypothesis, then test it with the smallest possible experiment (a log line, a unit test, a minimal reproduction). Discard hypotheses that fail the experiment.
- Check the recent changes first: what changed since this last worked? But verify — "recent" is a hint, not proof.
- Common traps: stale state, wrong assumptions about an API (return values, nullability, threading), off-by-one errors, time/timezone handling, and code that only works in one order of operations.

## Phase 3 — Fix with defense in depth

- Fix the root cause, not the symptom.
- Add a defense at more than one layer when the failure could recur: validate input where it enters, handle the error where it is used, and make the invalid state unrepresentable if you can.
- Keep the fix minimal. Do not refactor surrounding code in the same change — that hides whether the fix worked.
- Add a regression test that fails without the fix and passes with it.

## Phase 4 — Verify the fix holds

- Run the reproduction from Phase 1 again. It must now pass.
- Run the full test suite. Nothing else may break.
- If the bug was intermittent, run the reproduction repeatedly (at least 10 times) or under the stressful condition that triggered it.
- Only then declare the bug fixed — with the evidence: what the root cause was, what changed, and what test proves it.

## Rules

- Never say "fixed" without running the reproduction after the fix.
- Never fix by trial and error: random changes until the test passes produce code nobody understands.
- If the investigation shows the bug is in a library, a server, or someone else's code, say so with the evidence — do not work around it silently.
- Keep notes during the investigation: hypothesis, experiment, result. A debugging session without notes repeats itself.

## Source

Adapted from the `systematic-debugging` skill in obra/superpowers (MIT license) — https://github.com/obra/superpowers
