---
name: code-review
description: Review a code change for correctness, security, and spec compliance before it ships. Use when a diff, a branch, or generated code is ready to be checked. Review with evidence from the code, not impressions.
---

# Code Review

## How to review

Review in two passes. Do not mix them — a review that jumps between style and correctness misses both.

### Pass 1 — Correctness and spec compliance

- Does the change do what it was supposed to do? Compare the diff against the request or the spec, line by line.
- Check every changed behavior: the happy path, the error path, and the empty/null/offline case.
- Look for: logic errors, off-by-one errors, wrong assumptions about APIs, race conditions, unhandled exceptions, swallowed errors, and state that can go stale.
- Verify tests exist for the changed behavior and that they actually test it (read the test, not just its name).
- Ask: "If this code is wrong, where would it fail, and would anyone notice?"

### Pass 2 — Quality and security

- Security: hardcoded secrets or keys, unsanitized input reaching a shell/command, SQL, or intent; permissions the code does not need; sensitive data written to logs or files.
- Simplicity: dead code, duplication, over-engineering, a 200-line function doing three jobs.
- Naming and structure: can a stranger read this in one pass and understand it?
- Consistency: does it follow the project's existing patterns, or invent a new one for no reason?

## Scoring confidence

Give every finding a confidence level and say what would confirm it:

- **High** — certain from reading the code; quote the lines.
- **Medium** — likely, but needs a test or a run to confirm; say which one.
- **Low** — a suspicion; label it as such and do not block on it.

Never present a low-confidence suspicion as a certain bug. Never hide a high-confidence bug behind soft language.

## How to report findings

- One finding per item, with file and line, what is wrong, why it matters, and the concrete fix.
- Order by severity: correctness and security first, quality second, style last.
- Separate **blocking** findings (must fix before shipping) from **suggestions** (nice to have).
- If the change is good, say so — with reasons, not praise. "No blocking findings; tests cover the new branch" is a real review result.
- If you cannot review something (e.g. generated code you cannot run), say exactly what you could and could not check.

## Rules

- Review the diff, not the whole file. Unchanged code is out of scope unless the change depends on it.
- Do not approve your own generated code without this review pass.
- Do not nitpick style when correctness issues exist — fix the real problems first.
- Never rubber-stamp: an approval means you read it and stand behind it.

## Source

Adapted from the `code-review` plugin skill in anthropics/claude-plugins-official (Apache 2.0) — https://github.com/anthropics/claude-plugins-official — combined with the review method of mattpocock/skills `code-review` (MIT) — https://github.com/mattpocock/skills
