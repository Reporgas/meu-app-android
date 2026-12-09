---
name: idea-validation
description: Give a brutally honest build/no-build verdict on an app or startup idea by scoring it across six dimensions (demand, competition, monetization, distribution, retention, founder fit) with a multiplicative floor — one fatal weakness kills the score — then naming the riskiest assumption and the cheapest test for it. Use when the user has an idea and asks "should I build this?", "is this worth it?", or wants validation before investing weeks of work.
---

# Idea Validation

Validate in minutes what would cost months to regret. This skill scores an
idea across six dimensions, applies a hard floor (a catastrophic weakness
cannot be averaged away), and ends with one verdict and one next action.

Synthesized from the idea-scoring and decision-memo methods in the
idea-validation-agents collection (MIT), condensed into a single skill that
runs without that repo's file scaffolding.

## When to Use

- "Should I build this app / game / startup idea?"
- The user has an idea (e.g. a new app inside Synapse) and wants a verdict
  before building
- Comparing two or three ideas to pick one
- The user wants an honest check, not encouragement

## When NOT to Use

- Brainstorming new ideas → use `brainstorming` to generate, this skill to
  judge
- The idea is already validated and the question is what to build first →
  use `product-discovery` / `product-strategy`
- The user only wants a quick gut check, not a scored verdict — say so and
  give the short version instead of running the full process

## Rules

- **No hedging in the verdict.** State BUILD, TEST, PIVOT, or DROP and own it.
- **Never invent market data.** If a dimension has no evidence, score it low
  and say what is missing.
- **Evidence over opinion.** Every strength and risk must cite a concrete
  data point — never "good potential".
- **Risks get more detail than strengths.** People overweight strengths;
  this skill corrects for that.

## Steps

### 1. Gather evidence per dimension

Score each dimension 0–100. At least 3 of 6 dimensions need real evidence,
and **Demand and Distribution are mandatory** — without a real problem and a
way to reach users, scoring is meaningless. If either is missing, stop and
say what evidence is needed.

| Dimension | Weight | What it measures |
| --- | --- | --- |
| Demand | 20% | Real human desire + validated signals (searches, complaints, trends, pre-orders) |
| Competition | 10% | Positioning gaps, defensibility; higher = more favourable landscape |
| Monetization | 20% | Unit economics: willingness to pay, price point, LTV vs cost to acquire a user |
| Distribution | 20% | How users are reached: organic reach, viral loop, channels, founder's edge |
| Retention | 15% | Habit formation, usage frequency, churn risk |
| Founder fit | 15% | The builder's edge: domain knowledge, skills, audience, distribution advantage |

Scoring guidance: 80–100 strong evidence; 60–79 good with gaps; 40–59
mixed; 15–39 weak; 0–14 speculation only.

### 2. Apply the multiplicative floor

Compute the weighted score, then apply the floor: **any dimension below 20
caps the final score** — a fatal weakness cannot be averaged away by strong
other dimensions. State the floor explicitly when it bites
("Monetization 12 caps the final score at 35").

Verdict bands:

| Final score | Verdict |
| --- | --- |
| 70–100 | **BUILD** — scoped MVP |
| 45–69 | **TEST** — run the riskiest-assumption test first |
| 25–44 | **PIVOT** — the core is weak; change the idea, not the effort |
| 0–24 | **DROP** — archive it and move on |

### 3. Name the riskiest assumption (RAT)

The lowest-scoring critical dimension points to the riskiest assumption:
the one thing that, if wrong, kills the idea. Convert it into the cheapest
test that could prove it wrong — a landing page, five user interviews, a
manual prototype, a price test — with a concrete pass/fail threshold and a
timeframe ("if 10 of 50 visitors leave an email in 7 days, demand is real").

### 4. Run a pre-mortem

Assume the idea failed 12 months from now. Write the 3 most likely causes
of death, based on the risk profile.

### 5. Write the decision memo (~400–600 words)

Scannable in under 2 minutes:

1. **Verdict line** — one sentence.
2. **Score + confidence** — one line; if confidence is not high, add a
   watermark naming the missing dimensions.
3. **Top 3 strengths** — one sentence each, with one data point.
4. **Top 3 risks** — two sentences each: the risk, and what happens if
   ignored.
5. **Riskiest assumption + cheapest test** — the one thing to test before
   writing code.
6. **Pre-mortem** — 3 bullets.
7. **Recommended next step** — one action, specific (channel, spend,
   threshold, timeline). An alternative path exists only as a contingency.
8. **Kill criteria** — the specific outcome that means "stop and move on".

If the verdict is DROP, name one lesson from the analysis that applies to
future ideas.

## Quality Checklist

- [ ] Demand and Distribution both have real evidence, not speculation
- [ ] Every score cites a data point; missing data is flagged, not invented
- [ ] Multiplicative floor applied and stated when it bites
- [ ] Verdict is one of BUILD / TEST / PIVOT / DROP, stated without hedging
- [ ] One riskiest assumption with a concrete, cheap test and pass threshold
- [ ] Pre-mortem written; kill criteria defined; memo under ~600 words
