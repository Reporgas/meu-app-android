---
name: webapp-testing
description: Verify a web app or generated app by actually running it and driving it like a user. Use when Synapse generates an app or a web page and you need to prove it works — not just that the code looks right. Never declare an app working without running it.
---

# Webapp Testing

## Iron law

**Run it like a user.** Code that was never executed is unproven. A green build is not a working app.

## Process

### 1. Start the app

- Build it, then launch it in the real environment (browser, emulator, or device).
- Confirm it starts without errors. Read the console/log output — a startup error the user never sees is still a failure.

### 2. Drive the main flows

- List the 3–5 things the app must do (its reason to exist). Drive each one exactly as a user would: tap, type, submit, navigate.
- For each flow, record: what you did, what you expected, what actually happened.
- Test the unhappy paths too: empty input, wrong input, no network, back button, rotation.

### 3. Capture evidence

- Take screenshots of each key screen and each failure.
- Copy the exact error text and the console/log lines around it.
- A failure without a screenshot and an error message will be impossible to fix later.

### 4. Report findings as bugs, not opinions

- One finding per issue: what you did, what happened, what should have happened, and the evidence (screenshot/log).
- Order by severity: crash/data loss first, broken flow second, visual issues last.
- If everything works, say so with the list of flows you drove. "Tested, works" without the list is not a test report.

### 5. Re-test after fixes

- After a fix, re-drive the exact failing flow from step 2 — not a different one.
- Run the full flow list once more. A fix that breaks another flow is not a fix.

## Rules

- Never test only the happy path.
- Never trust a test you did not watch run.
- Automate the repeatable flows when the app will be tested more than once (a small script that drives the flows and reports pass/fail), but keep a manual pass for anything the script cannot see — layout, readability, feel.
- If the app cannot be run here (no device, no emulator), say so plainly and name the environment where it must be tested. Do not upgrade "build passed" into "app works."

## Source

Adapted from the `webapp-testing` skill in anthropics/skills (Apache 2.0) — https://github.com/anthropics/skills
