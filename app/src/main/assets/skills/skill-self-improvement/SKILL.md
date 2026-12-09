---
name: skill-self-improvement
description: Improve the skill library from what actually happens in work sessions. Use at the start of any multi-step task or work session, and whenever the user corrects you, you make a judgement call, or you repeat the same workaround twice. Log observations with evidence, stage every proposed change for the user's approval, and never edit a skill silently. Also trigger when the user mentions skill observations, the observation log, or improving a skill.
---

# Skill Self-Improvement

## The goal

Skills improve best from friction noticed during real work — not from sitting down to "improve a skill" in the abstract. This skill formalises that noticing: capture corrections, judgement calls, and repeated workflows as evidence, then turn them into small, approved skill updates. Nothing touches a skill until the user approves it.

## The observation log

Keep one log directory in the persistent workspace, e.g. `skill-observations/observation-log/`. One Markdown file per observation, named by date and topic. Each observation records:

- **What happened:** the concrete event — a correction, a judgement call, a repeated workaround, a skill that misfired or was missing.
- **Evidence:** the exact user message, tool result, or file involved. Quote it, don't paraphrase it away.
- **Which skill:** the skill involved, or "none — gap" if no skill covered it.
- **Proposed change:** the smallest edit that would have prevented the friction, or a new-skill candidate if the work repeats.
- **Status:** `logged`, `staged`, `approved`, `applied`, or `rejected`.

The log is append-only. Never rewrite an observation after the fact — add a follow-up note instead. Keep the log in a stable workspace path that survives across sessions, never inside a temporary checkout.

## What counts as an observation

- **A correction:** the user corrects a fact, a choice, or a behaviour. ("That price is from the wrong store.")
- **A judgement call:** you chose between two reasonable options with incomplete information. Record what you chose and why.
- **A repeated workflow:** you did the same multi-step sequence twice. The third time, it is a skill candidate.
- **A skill misfire:** a skill triggered when it should not have, or failed to trigger when it should have. Record the trigger text.
- **A gap:** a task had no skill to cover it and you had to improvise the method from scratch.

Do not log trivia. One observation per event, one event per file — a vague "session went well" entry is noise.

## Checkpoints

After every third completed task in a session, pause briefly and ask: did anything in the last three tasks deserve an observation? If yes, log it before continuing. This is a lightweight checkpoint, not a full review — keep it to one or two sentences per observation.

At the end of a session, or when the user asks, run a short review:

1. Read the unreviewed observations.
2. Group duplicates: the same friction three times is one strong signal, not three weak ones.
3. For each group, draft the smallest concrete change: an added rule, a corrected example, a tightened trigger description, or a new skill candidate (name + one-line description + trigger).
4. Present the staged changes to the user with the evidence attached: what happened, where, and why the change fixes it.

## The approval gate — non-negotiable

- **Never edit a skill without explicit user approval** of the specific change. Present the exact diff or the exact new wording; "improve the skill" is not approval of a particular edit.
- **Never auto-apply a staged change** in a later session. A staged change waits until the user says yes.
- **Rejected changes stay recorded** with the reason. Do not re-propose them without new evidence.
- **Foreign skills** (adapted from other authors) get the same treatment, and the adaptation note in the skill file is updated when the change is applied.

## Proposing a new skill

When a repeated workflow has no skill, draft a candidate using the `skill-creator` skill: one job, imperative steps, 40–120 lines, frontmatter with `name` and `description`. Present the candidate alongside the observations that justify it — at least two independent occurrences — and let the user decide.

## Review cadence

- **Per session:** checkpoint every 3 tasks; log as you go.
- **On request:** full review of the unreviewed backlog, staged changes presented for approval.
- **Never:** silent background rewriting of skills, bulk edits across many skills at once, or changing a skill's trigger description to make it fire more often without evidence it should.

## Source

Method adapted from `task-observer` ("One Skill to Rule Them All") by Eoghan Henn and contributors (CC BY 4.0) — https://github.com/rebelytics/one-skill-to-rule-them-all — rewritten in own words and simplified for Synapse's workspace (observation log + user approval, without Claude-Code-specific hooks or config files). Attribution required by the source license; keep this note when the skill is installed.
