---
name: product-strategy
description: Rank a list of features or initiatives by running several prioritization frameworks (RICE, ICE, MoSCoW, weighted scoring) and comparing where they agree and disagree. Use when the user has a candidate list and must choose what to build, cut, or do first. Never invents scores — missing inputs are labelled as assumptions or estimation scaffolds.
---

# Product Strategy

One framework hides as much as it reveals. Score the same list with several
frameworks, compare the rankings, and treat disagreement as the most valuable
signal: it exposes hidden assumptions about reach, effort, or value.

Adapted from the multi-framework prioritization method in the pm-skills
collection (Apache 2.0).

## When to Use

- Choosing what to build next from a list of features or app ideas
- Cutting scope for an MVP or a release
- Deciding between several initiatives with limited time (solo builder)
- The user asks "what should I prioritize?"

## When NOT to Use

- There is no candidate list yet, only scattered ideas → use
  `product-discovery` to structure them first
- Testing one specific assumption → design an experiment instead
- Sizing a market (TAM/SAM/SOM) rather than ranking work

## Steps

### 1. Collect the candidate list and the decision context

Each item needs a name and one sentence of description. Also record the
context: "MVP scope", "next sprint", "which app to build first". Note what
data exists per item (impact guess, effort guess, user signal) and what is
missing. Missing data is never silently filled in.

### 2. Filter frameworks by data availability

Run every framework whose inputs exist; skip the rest and say why.

| Framework | Runs when |
| --- | --- |
| **ICE** (Impact × Confidence × Ease, each 1–10) | Always — the lowest-input framework |
| **RICE** (Reach × Impact × Confidence / Effort) | Quantitative reach, impact, and effort estimates exist or the user accepts an estimation scaffold |
| **MoSCoW** (Must / Should / Could / Won't) | The decision is about commitment or scope bounding |
| **Weighted scoring** | Several criteria matter and the user provides or accepts weights (e.g. user value 40%, effort 30%, strategic fit 30%) |
| **Kano** (Must-have / Performance / Delighter) | Only with real user-research input — never infer it |

At least one framework always runs (ICE).

### 3. Score each item per framework

Score explicitly in a table per framework. If an input is an assumption,
write it in the notes column ("Reach not provided; assumed 500 users/qtr").
Refuse to fabricate precise-looking numbers from nothing — offer an
estimation scaffold (rough ranges the user can correct) instead.

Example ICE table:

| Item | Impact (1–10) | Confidence (1–10) | Ease (1–10) | ICE score |
| --- | --- | --- | --- | --- |
| Offline fish growth | 8 | 7 | 6 | 336 |

### 4. Compare rankings across frameworks

Build one comparison table: each item's rank under every framework that ran.
Mark agreement:

- **Strong agreement** — top-ranked everywhere: high confidence, do it
- **Divergence** — ranked 1st by one framework, 8th by another: stop and
  examine why. Usually one framework is weighting an assumption the other
  ignores. Name that assumption out loud before deciding.

### 5. Recommend, with the risks of the ranking itself

End with a short executive summary: recommended order, the 2–3 items to do
first, and what could go wrong with this prioritization (e.g. "ranking rests
on an untested reach assumption for item X; cheapest check is ...").

## Rules

- Never reduce to a single framework when several apply.
- Never present an estimated score as measured data.
- If the list has 10 or fewer items, show every item in rank order instead
  of forcing a top-5/bottom-5 split.
- The output is a ranked list plus reasoning — not a decision made for the
  user. The user picks; the skill makes the trade-offs visible.

## Quality Checklist

- [ ] Every framework that ran is named; every skipped one has a reason
- [ ] All assumptions are labelled in the notes, not hidden in the numbers
- [ ] Cross-framework comparison table exists
- [ ] Divergences are explained, not smoothed over
- [ ] Recommendation names what to do first and what could invalidate it
