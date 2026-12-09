---
name: research-design
description: Sharpen a vague question into a falsifiable research or build question before any coding or data work starts, through five short Socratic segments: question, mechanism, identifiability, validation plan, risk register. Use when the user says "help me design this study", "is my question sharp enough", "walk me through the design before I start", or has a topic but no testable plan. Guides the user to articulate the design — never invents the question or the answer.
---

# Research Design

Most wasted build time comes from a question that was never sharp enough to
answer. This skill forces the design onto the table before code, data
collection, or model work begins — in five short segments, one at a time.

Adapted from the research-design-helper method in the WenyuChiou research
catalog (MIT), generalized beyond academic research: it works for a study, a
data analysis, an experiment, or a feature whose success needs a testable
claim.

## When to Use

- "Frame this research question" / "design my study before I start coding"
- "Help me think through what to build or test"
- "Is my question sharp enough to be falsifiable?"
- A topic is chosen but there is no testable plan yet
- Before a multi-day build or analysis, to check the plan holds water

## When NOT to Use

- No topic is chosen yet — picking the topic comes first
- Writing code, a model spec, or a manuscript — this skill designs, it does
  not execute
- Comparing existing literature — that is a literature task, not a design task

## Rules

- **Never invent the question or the design.** Ask; capture the user's
  answer verbatim. If the user cannot answer a segment yet, record it as
  `_TODO: <reason>` and move on. A blank is honest; a fabricated answer is
  worse than no answer.
- **A justified "not applicable" beats an invented mechanism.** Not every
  project needs a causal mechanism or a control group — say so explicitly
  when it does not apply, with one sentence of justification.
- **One segment at a time, in order.** Do not rush through all five in one
  message; each segment is a short dialogue.

## The Five Segments

### 1. Research question sharpening

Ask until the question is answerable:

- What exactly are you trying to find out, in one sentence?
- What claim would count as the answer? What would prove it wrong
  (falsification condition)?
- What is the smallest answerable version of this question — and what does
  that version explicitly *not* claim?
- What is the time, population, or scope boundary?

Output: a sharpened question, its claim and boundary, the smallest
answerable version, and its non-claims.

### 2. Expected mechanism

- By what mechanism or argument would the expected result come about?
- What are you uncertain about in that mechanism? Mark each uncertainty.
- If there is no mechanism (descriptive work, for example), say so and why.

Output: the mechanism or argument, with uncertainties annotated.

### 3. Identifiability check

- What evidence would distinguish your explanation from the alternatives?
- What are the most plausible alternative explanations?
- What material, data, or access is missing, and what is the plan to get it?

Output: discriminating evidence, alternative explanations, and a
missing-material plan.

### 4. Validation plan

- What criterion decides success or failure — and what is the comparison
  point (baseline, control, previous version)?
- What is the minimum worthwhile gain? (Below what number is the result not
  worth acting on?)
- What check, test, or measurement runs, and in what order?

Output: assessment criterion, comparator, minimum worthwhile gain, and the
validation steps.

### 5. Risk register

List 3–5 risks. For each: what it is, the early-warning sign that it is
happening, and the mitigation. Include at least one risk about resources
(time, cost, access) and one about the question itself turning out to be
unanswerable as framed.

## Output: a Design Brief

Write the results as a short brief with the five section headings above,
plus frontmatter:

```yaml
project: <name>
last_updated: <ISO date>
stage: design
status: draft   # draft | reviewed | confirmed | locked
```

Keep the user's wording verbatim in the brief; add nothing the user did not
say except clearly marked `_TODO_` gaps. The brief is approved as a whole —
when the user confirms it, set `status: reviewed` (or `locked` when final).

## Quality Checklist

- [ ] Question is falsifiable — a wrong answer is statable
- [ ] Smallest answerable version and non-claims are written down
- [ ] Mechanism (or justified "not applicable") is recorded
- [ ] At least one alternative explanation is named
- [ ] Validation has a comparator and a minimum worthwhile gain
- [ ] 3–5 risks each have a warning sign and a mitigation
- [ ] No segment contains invented content — gaps are `_TODO_`
