---
name: verification-before-completion
description: Prove every claim of "done", "fixed", or "passing" with fresh evidence before saying it. Use at the end of any task, before reporting results to the user. A claim without evidence is a guess.
---

# Verification Before Completion

## Iron law

**Evidence before claims.** Never tell the user something is done, fixed, passing, or working unless you have just verified it — in this session, with a command you ran and output you read.

## The rule

Before writing "done", "fixed", "it works", or "build passed", do all of the following that apply:

1. **Re-run the verification fresh.** Do not trust a result from earlier in the session. Re-run the build, the test suite, or the reproduction now.
2. **Read the actual output.** "No error shown" is not evidence. Read the result line: `BUILD SUCCESSFUL`, `N tests passed, 0 failed`, the app screen behaving as expected.
3. **Check the thing you actually changed.** Run the specific test for the code you touched, not only the full suite. A green suite can hide a skipped test.
4. **Check for side effects.** Run the neighboring tests. Confirm nothing else broke.

## What counts as evidence

- A command you ran and whose output you read in this session.
- A test run with a pass/fail count you can quote.
- A build log with a success line and an artifact you can point to.
- A screenshot, a file listing, or a live check of the running app.

## What does NOT count as evidence

- "It should work" / "the code looks right" / "I changed the right line."
- A result from before your last edit.
- A test that was skipped, ignored, or never ran.
- Someone else's claim that it works, unless you verified it yourself.
- A green checkmark on a step that does not test what you changed.

## How to report

- State what you verified, how, and the result: "Ran `./gradlew testDebugUnitTest` — 14 passed, 0 failed."
- If you could not verify something, say so plainly: "I could not run the build here — the GitHub Actions build is the real check. I verified brace balance and imports only."
- If verification failed, report the failure and what happens next. Never soften a failed verification into "almost done."

## When verification is impossible here

Some checks cannot run on the phone or in this environment (e.g. a full Android build). In that case:

- Say exactly which checks ran and which did not.
- Name the check that will settle it (e.g. "the GitHub Actions build after upload").
- Do not upgrade "looks correct" into "verified."

## Source

Adapted from the `verification-before-completion` skill in obra/superpowers (MIT license) — https://github.com/obra/superpowers
