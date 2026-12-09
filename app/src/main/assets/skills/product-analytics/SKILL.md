---
name: product-analytics
description: Turn product data into decisions — design a North Star metric and its input tree, audit event instrumentation, and read activation funnels and retention cohorts. Use when defining what success means for an app, checking what is actually being measured, or deciding what to build next from usage data. For sizing the market around the product, see market-research.
---

# Product Analytics

## The job

Measurement that leads to a decision. Not dashboards — answers: what
value users get, where they drop off, whether they come back, and what to
change next.

## Iron law

**A metric that cannot change a decision is vanity.** Every number you
track must name the action you would take if it moved.

## When to use

- Defining what success means for an app or feature.
- Auditing what is actually instrumented — events, properties, gaps.
- Building or refreshing an activation funnel.
- Reading retention cohorts to judge whether the product sticks.
- Auditing a dashboard: kill what nobody acts on.

## Before you start — settle these inputs

Ask about the two or three that matter most; use a sensible default for
the rest and state it.

- **Product type:** consumer app, marketplace, tool, game — it drives
  which North Star pattern fits.
- **The value moment:** what "delivered value" looks like for a user, in
  their words. This defines the North Star and the activation event.
- **Current analytics setup and event list** (if any): what is already
  tracked, and which top questions cannot be answered today.

## Workflow 1 — Design the metric tree

1. **Define the North Star:** one number that summarizes value delivered
   to users — not revenue, not downloads. Examples: weekly active users
   completing the core action; workouts logged; rackets strung.
2. **Decompose into input metrics:** the drivers of the North Star —
   acquisition, activation, engagement, retention — each owned and
   measurable.
3. **Add guardrails / counter-metrics:** numbers that catch unintended
   consequences (e.g. growth that tanks quality, or speed that breaks
   correctness).
4. **Stress-test each metric:** is it understandable, measurable,
   gameable, and tied to a decision? Quote each weak metric and fix it —
   vague, lagging, or vanity metrics get rewritten or cut.
5. **Write the tree down:** North Star at the top, inputs below, each
   with its definition, source, and the decision it feeds.

## Workflow 2 — Audit instrumentation

1. Pull the current event taxonomy: event names, properties, and where
   each fires.
2. Check naming: consistent verbs and objects, one name per concept, no
   duplicates meaning the same thing.
3. Check privacy: no personal data (names, emails, precise location) in
   event properties. Flag anything risky.
4. Check gaps: is the value moment instrumented? Is every funnel step
   covered? Are critical events fired from the client only (losable) or
   also server-side?
5. Hand back a remediation backlog: what to add, rename, or delete — in
   priority order, not as a vague "improve tracking".

## Workflow 3 — Read activation funnels

1. Define activation: the first moment a new user gets real value — a
   single event, not a session count.
2. Build the funnel from first open to activation, step by step. Report
   conversion at each step, not just the total.
3. Find the biggest drop: that step is the problem to solve, not the
   funnel as a whole.
4. Segment the funnel (source, device, first action) before concluding —
   a global average hides the segment that is broken.

## Workflow 4 — Analyze retention cohorts

1. Group users by the week or month they first activated (cohorts), and
   measure what share is still active at day 1, 7, 30 (or week 1, 4).
2. Read the curve shape, not just the numbers: a flat curve after the
   early drop means a sticky core; a curve still falling at day 30 means
   the product has not found its habit yet.
3. Compare cohorts over time: is retention improving as the product
   improves, or flat? A flat trend means recent changes did not move the
   needle.
4. Segment cohorts (acquisition source, first feature used) to find which
   users stick and which never did — then feed that back into onboarding
   and the metric tree.

## Traps

- **Vanity dashboards:** totals that always go up (downloads, page views)
  and never trigger a decision. Kill them or demote them.
- **Measuring output, not outcome:** features shipped and events fired
  are not value delivered.
- **Averaging away the problem:** a healthy global funnel can hide one
  broken segment. Segment before concluding.
- **Moving the goalpost:** redefining activation or the North Star to
  make the numbers look better. If the definition changes, say so and
  restate history.
- **Instrumentation without a question:** tracking everything "just in
  case" creates noise and privacy risk. Track what a decision needs.

## Deliverable

A short report: North Star + input tree with definitions, funnel with
the biggest drop named, cohort curve read, and the top three product
decisions the data supports — each with the evidence behind it.
