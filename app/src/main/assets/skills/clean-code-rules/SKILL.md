---
name: clean-code-rules
description: Write and reshape code so a reader can follow it locally — precise names, small single-purpose functions, no hidden side effects, and behavior-preserving refactoring in small steps. Use when writing, reviewing, or cleaning up production code in Synapse or in an app Synapse generates. For test-first discipline, see test-driven-development; for proving a change works, see verification-before-completion.
---

# Clean Code Rules

## The job

Working code is not automatically clean code. Your job is to leave every
file you touch easier to read and change than you found it — without
changing what it does unless the task asks for a behavior change.

## Iron law

**Readability is part of delivery.** A change is not done if the next
reader has to reconstruct hidden state, guess what a name means, or wade
through mixed concerns to find the one thing that matters.

## When to use

- Writing new functions, classes, or modules.
- Cleaning up code before adding a feature or fixing a bug in it.
- Reviewing generated code that "works" but is hard to follow.
- Any time a comment is needed to explain *what* the code does (as opposed
  to *why* it must do it that way).

## Naming

- Use precise names that reveal intent; one term per concept across the
  codebase. If two names mean the same thing, pick one and rename the other.
- Rename when vocabulary hides intent, overloads a meaning, or forces a
  comment to compensate. A good rename is the cheapest refactor there is.
- Avoid encodings, abbreviations only the author knows, and names that lie
  about what the thing is or does.

## Functions

- Keep functions small, focused on one job, and at one level of abstraction.
  Tell the story top-down: intent first, detail below.
- Keep parameter lists short and meaningful. Avoid boolean flags that switch
  behavior, output parameters, and grab-bag argument lists — model the
  concept instead (an argument object, a small type, a named option).
- Separate commands from queries: a function that answers a question should
  not also mutate state behind the reader's back.
- Keep the happy path readable. Push error handling, invalid-state handling,
  and cleanup to the edges; prefer explicit optionality or typed results
  over null-like sentinels when the language supports it.

## Structure

- Expose behavior, not raw representation. Avoid train-wreck access chains,
  utility dumping grounds, and classes with mixed responsibilities.
- Keep construction, framework, persistence, transaction, security, and
  vendor details outside business behavior — behind a boundary, not woven
  through it.
- Keep public APIs small, explicit, and hard to misuse. Put boundary logic
  and required ordering where readers can see it.
- Use comments only for rationale, constraints, warnings, or external
  contracts. Never narrate code that should have been written more clearly.
- Treat tests as production code: readable, deterministic, and aligned with
  the behavior they protect.

## Refactoring — small, safe, behavior-preserving

- Never disguise a feature, migration, or redesign as cleanup. Structural
  changes and behavior changes go in separate steps.
- Work in small, reversible steps that stay buildable and testable. Split a
  patch that is too large to reason about locally.
- Before risky cleanup, establish a safety net: a test that pins current
  behavior (a characterization test when the behavior is unclear). Never
  delete a failing test to finish cleanup.
- Refactor the blocking smell, not every smell in sight: duplication, long
  functions, long parameter lists, globals, shotgun surgery, feature envy,
  primitive obsession, repeated conditionals, speculative generality.
- Prefer the simplest named move: rename, extract, inline, move, split,
  introduce a parameter object or value object, encapsulate a collection,
  decompose a conditional, use guard clauses.
- Stop when the requested change is easy, the blocking smell is gone, and
  the next cleanup would be speculative. Do not rewrite; recover control
  with the next small transformation.

## Triggers — when you see these, act

- A function mixes setup, validation, computation, and side effects: split
  the phases.
- A comment explains control flow: simplify names or structure first.
- A function both mutates and answers, or hides a mode switch behind a
  flag: separate the responsibilities.
- Duplication or repeated switches appear: name the concept once.
- A boundary leaks framework, vendor, or persistence quirks inward: add or
  strengthen a local adapter.
- The same edit is needed a third time: remove the duplication instead of
  copying again.

## Final checklist

- Can a reader follow the change locally, without jumping around?
- Do names and APIs carry the meaning without narration?
- Is mutation explicit and the happy path still clear?
- Did framework, persistence, and vendor details stay behind boundaries?
- Did I remove at least one real smell from the touched area?
- Is observable behavior unchanged (unless the task asked otherwise)?
- Do tests protect the changed behavior — and did I run them?
