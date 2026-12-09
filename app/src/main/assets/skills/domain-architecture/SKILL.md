---
name: domain-architecture
description: Design code around the business domain — one shared language per bounded context, business rules in the domain layer, dependencies pointing inward — so frameworks, databases, and delivery details stay replaceable. Use when designing a new feature, module, or app structure, or when business logic is leaking into UI, persistence, or integration code. For naming and function-level cleanliness, see clean-code-rules.
---

# Domain Architecture

## The job

Organize code so the business — not the framework, database, or UI —
decides the shape. Domain behavior lives in one place, speaks one
language, and survives when the delivery mechanism changes.

## Iron law

**Details must not become the architecture.** Business policy stays
independent; dependencies point inward; volatile mechanisms remain
replaceable.

## When to use

- Designing a new feature, module, or whole app (e.g. a new app Synapse
  generates) before writing code.
- Business rules are scattered across controllers, screens, SQL, jobs, or
  serializers.
- The same word means different things in different parts of the system.
- A change ripples across many unrelated modules, or a framework/database
  swap would force rewriting business logic.

## The layers

- **Domain (center):** entities, value objects, domain services, and the
  rules that define what is allowed, what a transition means, and what must
  stay true. No framework, database, network, or UI imports here.
- **Use cases (around the domain):** one focused orchestration per
  application action — gather inputs, call the domain, persist through a
  port, return a plain result. No business branching beyond the domain.
- **Adapters (outer ring):** controllers, screens, presenters, gateways,
  repositories, and external service clients. They translate formats and
  call use cases; they own no business decisions.
- **Composition root:** the one outer place where concrete implementations
  are wired together. Nothing in the center constructs infrastructure.

## Ubiquitous language and bounded contexts

- Keep one shared language per bounded context across code, tests, docs,
  and conversation. If a term is awkward, ambiguous, or constantly
  translated, fix the language and rename the code before adding behavior.
- Define every bounded context explicitly. Never assume a term means the
  same thing elsewhere.
- When integrating with another model, choose the relationship first —
  shared kernel, customer/supplier, conformist, anticorruption layer,
  separate ways, open host service — plus a translation strategy and
  boundary tests, before writing boundary code.
- Protect the core domain: keep generic subdomains, infrastructure, and
  reusable mechanisms from consuming the attention the core deserves.

## Tactical patterns — use for meaning, not ceremony

- **Entities:** stable identity over time (a user, an order, a racket).
- **Value objects:** immutable descriptive values (money, a measurement,
  a date range) — equal by value, never mutated in place.
- **Aggregates:** a consistency boundary. Expose only the aggregate root,
  enforce invariants inside, and never let a half-formed object escape.
- **Repositories and factories:** hide persistence and complex creation;
  callers never see identity generation or storage details.
- **Domain services:** operations that belong to no single object but are
  still pure domain logic.
- Refactor toward deeper domain insight, not just mechanical cleanliness:
  make constraints, policies, calculations, and rules explicit when they
  carry domain meaning.

## Dependency rules

- Source dependencies point inward. Domain and use cases never import
  frameworks, databases, web handlers, queues, external SDKs, or UI types.
- Inner layers own the interfaces (ports) they need; outer layers
  implement them.
- Pass plain request/response models across use-case boundaries — never
  web requests, ORM rows, or framework response objects.
- Enforce boundaries with package structure, dependency rules, build
  constraints, or tests. A diagram or a folder name is not enforcement.
- Choose boundaries by volatility and substitution value; use the lightest
  enforceable boundary when full separation is too expensive.

## Data and scale — the DDIA note

- Design domain objects for the model first and persistence second; never
  expose database structure as the domain model.
- When data crosses a boundary (another service, a file, a sync), name the
  owner of each fact, the consistency timing (immediate vs eventual), and
  who wins on conflict — before writing the integration.
- Keep identifiers stable across systems; translate at the boundary, never
  inside the domain.

## Testing the architecture

- Test entities, use cases, and boundary contracts first — fast, without
  the real framework, database, network, or device. Test adapters
  separately at the seams.
- Test the model in the domain language: invariants, allowed and forbidden
  transitions, valid construction, and boundary translation — before
  generic infrastructure checks.
- When a test needs the framework or database to verify a business rule,
  the boundary is in the wrong place.

## Final checklist

- Is domain behavior explicit in the model, not hidden in delivery or
  persistence code?
- Do code, tests, and conversation use one language inside each context?
- Do dependencies point inward, with ports owned by inner policy?
- Are entities guarding invariants and use cases orchestrating one action?
- Are boundaries explicit and enforced, not just drawn?
- Does the structure reveal use cases and capabilities, not generic
  technical buckets?
- Can core tests run fast with fakes instead of real infrastructure?
