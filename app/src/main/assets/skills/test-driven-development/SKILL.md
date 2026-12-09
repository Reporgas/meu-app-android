---
name: test-driven-development
description: Enforce true RED-GREEN-REFACTOR for any new feature, bug fix, or behavior change. Use when writing or changing production code in Synapse or in an app Synapse generates. Never write production code without a failing test first.
---

# Test-Driven Development

## Iron law

**No production code without a failing test first.** Code written before its test exists must be deleted, not kept "because it works."

## The cycle

### 1. RED — write one failing test

- Pick the smallest behavior slice you can test (one function, one rule, one screen state).
- Write the test first, in the project's existing test framework (JUnit for Android/Kotlin).
- Run it. It MUST fail. If it passes, the test proves nothing — rewrite it until it fails for the right reason.
- Name the test after the behavior, not the implementation: `openApp_withUnknownName_showsError`, not `testOpenApp`.

### 2. GREEN — write the minimal code to pass

- Write only enough production code to make this one test pass. Nothing extra, no "while I'm here" features.
- Run the test. It must pass. If it does not, change the code, not the test — unless the test itself is wrong, and then say so explicitly.
- Do not refactor during GREEN.

### 3. REFACTOR — clean up, tests green

- Remove duplication, clarify names, simplify structure.
- Run the full test suite after every refactor step. All tests must stay green.
- If a refactor breaks a test, revert the refactor, not the test.

### 4. Commit

- One behavior slice = one commit. Commit message states the behavior, e.g. `TDD: reminder fires at the scheduled time`.

## Rules

- **One slice at a time.** Never write tests for three features at once; the failure becomes unreadable.
- **Test behavior, not implementation.** Tests should survive a rewrite of the internals.
- **No test, no code.** Configuration, UI text, and glue code that cannot be unit-tested must at least be verified by running the app or the build.
- **A failing test you did not write first is a bug report, not TDD.** Write the failing test that reproduces the bug before fixing it.
- **Never delete a failing test to make the suite green.** A failing test is information. Fix the code or fix the test's expectation — and state which one you did and why.

## Anti-patterns (do not do these)

- Writing the implementation first and the test after ("test-after" is not TDD).
- Testing mocks instead of real behavior.
- Giant tests that assert ten things; when they fail, nobody knows what broke.
- Skipping RED because "this change is trivial." Trivial changes are exactly the ones that break builds.

## Source

Adapted from the `test-driven-development` skill in obra/superpowers (MIT license) — https://github.com/obra/superpowers
