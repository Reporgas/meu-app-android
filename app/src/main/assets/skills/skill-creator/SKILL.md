---
name: skill-creator
description: Create, test, and improve a new Synapse skill. Use when the user asks for a new capability, a new way of working, or a reusable instruction set — or when an existing skill is not firing when it should. A skill is a small, testable instruction file.
---

# Skill Creator

## What a skill is

A skill is a folder with a `SKILL.md` file: a name, a description of when to use it, and step-by-step instructions the agent follows. A good skill does one job, fits in 50–150 lines, and is testable: you can tell whether it worked by watching the agent use it.

## Frontmatter (required)

```yaml
---
name: skill-name-in-lowercase-hyphens
description: What the skill does and WHEN to use it. Write this as a trigger: "Use when..." with the concrete situations. Max ~1000 characters.
---
```

- **name**: lowercase letters, numbers, hyphens only, max 64 characters. One job per name.
- **description**: this is what the agent reads to decide whether to load the skill. Put the trigger conditions first, not the philosophy. If the description is vague, the skill will never fire — or will fire at the wrong time.

## Body rules

1. **One job.** If the skill needs "and also..." twice, split it into two skills.
2. **Imperative steps, not essays.** Write "Do X, then Y" — not paragraphs about why X is nice. Put the reasoning in one short line per step, maximum.
3. **Concrete triggers and stop conditions.** Say when to start ("when the user asks for...") and when to stop ("do not use this for...").
4. **Examples over abstractions.** One short example of a correct run beats five paragraphs of principles.
5. **No scripts unless needed.** A skill is instructions first. Only add helper files when the task genuinely needs them, and never add a script that runs code the user did not ask to run.
6. **Keep it short.** If the file passes ~150 lines, move detail into a reference note or split the skill.

## How to test a new skill

1. **Write the trigger test first.** List 3 situations where the skill MUST fire and 3 where it must NOT fire.
2. **Run the skill** on a real task and watch: did it fire at the right time? Did it change the outcome for the better?
3. **Check the failure modes**: fired too late, fired on the wrong task, instructions too vague to follow, instructions so rigid they broke a simple task.
4. **Revise once** based on what you observed, then re-test. A skill that needs five revisions is probably two skills.
5. **Record the test** in one line at the bottom of the file: what task proved it works.

## Improving an existing skill

- If a skill fires at the wrong time, fix the description first — that is the trigger.
- If it fires at the right time but does the wrong thing, fix the steps.
- If nobody can say what the skill is for in one sentence, delete it or rewrite it from scratch.
- Never add rules to fix one bad run. Fix the rule that caused it.

## Source

Adapted from the `skill-creator` skill in anthropics/skills (Apache 2.0) — https://github.com/anthropics/skills
