---
name: product-discovery
description: Turn a pile of feature ideas into an opportunity tree that traces every candidate back to a measurable outcome and a real user need. Use when the user has scattered app ideas, wants to decide what to build next, or needs to explain why a feature exists. Builds an outcome → opportunities → solutions → assumption-tests tree; does not rank a flat list (use product-strategy for that).
---

# Product Discovery

Every feature idea must earn its place by tracing back to a customer need and a
measurable outcome. This skill stops solution-first building: no feature gets
worked on until the need behind it is named and the outcome it serves is
measurable.

Adapted from the opportunity-solution-tree method (Teresa Torres) as used in
the pm-skills collection (Apache 2.0).

## When to Use

- The user has a long list of feature ideas and no structure
- Deciding what to build next for an app (e.g. Synapse, SensiFF, a game)
- Explaining to someone else why a feature is on the roadmap
- After user feedback or reviews, to connect what users said to what to do
- The user keeps jumping to solutions before the problem is clear

## When NOT to Use

- There is already a flat list of candidates and the only question is ranking
  them → use `product-strategy`
- Testing one specific assumption → design a single experiment instead
- The desired outcome itself is not agreed yet → agree on the outcome first

## Steps

### 1. Define the desired outcome

Write one outcome at the top of the tree. It must be:

- Measurable: a number with a starting point and a target
  (e.g. "raise 30-day retention from 40% to 55%")
- Within the builder's influence through product changes
- One outcome only — a tree with two roots is two trees

If the user cannot state a measurable outcome, stop and ask. Do not build a
tree around a vague goal like "make the app better".

### 2. Find opportunity areas

Branch 3–5 opportunity areas off the outcome. An opportunity is a customer
problem, need, or desire — never a feature. Phrase it from the user's
perspective:

- Good: "Players can't find the sensitivity that fits their phone"
- Bad: "Add a sensitivity wizard"

Sources: user messages, reviews, support questions, observed behaviour,
market trends. Each opportunity needs at least one piece of evidence noted
next to it (a quote, a number, a repeated complaint). An opportunity with no
evidence is a guess — label it as one.

### 3. Brainstorm solutions per opportunity

For each opportunity, list 2–4 candidate solutions. Do not self-censor yet:
quick experiments and big features both belong here. Keep each solution
specific enough to evaluate ("one-tap Rush preset" not "improve settings").

### 4. Name the riskiest assumption per promising solution

For each solution worth considering, write down the one assumption that, if
wrong, kills it (e.g. "users will trust a one-tap preset instead of tuning
manually"). Then design the cheapest test for that assumption — a question to
five users, a landing page, a prototype — before building the solution.

### 5. Prioritize the tree

Mark which opportunity branch to explore first, based on impact, confidence,
and effort. The rest stays on the tree as "later" — nothing is deleted, so
the reasoning is preserved when priorities change.

### 6. Record it as a living document

Write the tree out in this shape:

```markdown
## Outcome
<measurable outcome>

## Opportunities
- <opportunity> — evidence: <quote/number>
  - Solutions: <a>, <b>
    - Riskiest assumption: <...>
    - Cheapest test: <...>
  - Priority: first / later
```

Revisit it after each test or release: prune branches the evidence killed,
promote branches the evidence confirmed.

## Quality Checklist

- [ ] Outcome is measurable and influenceable
- [ ] Opportunities are customer needs, not features
- [ ] Each opportunity has evidence (or is labelled a guess)
- [ ] At least two solutions per opportunity — no single-solution branches
- [ ] Riskiest assumption is explicit for each promising solution
- [ ] One branch is clearly marked "first"
