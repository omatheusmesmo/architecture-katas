# ADR-001: Modular Monolith as Initial Architecture

- **Status:** Accepted
- **Date:** 2027-01-01

## Context

The publisher wants to unify its CMS and online bookstore quickly as part of a long-term modernization strategy, supported by a small engineering team. Domain boundaries are still maturing, and legacy integrations are heavy.

## Decision

Build the platform as a **Modular Monolith** in Java (a single Quarkus deployable under `dev.omatheusmesmo.katas.agiledt`), organized by bounded contexts (`authoring`, `review`, `catalog`, `beta`, `legacy`) with **dependency rules enforced by ArchUnit** during every `mvn test`.

## Alternatives Considered

1. **Microservices from day one:** would allow independent scaling of catalog/storefront vs. authoring, but adds network latency, distributed consistency, observability overhead, and high operational cost too early (*premature distribution*).
2. **Traditional layered monolith (Controller → Service → Repository):** easy to start, but mixes authoring, review, commerce, and legacy code into one tangled ball, making future extraction costly.

## Consequences and Trade-offs

- **Positive:**
  - Simple local transactions (e.g., updating chapter state + inserting into the outbox).
  - Low operational overhead and atomic deployments.
  - Explicit boundaries allow extracting `catalog` or `beta` later if traffic demands it.
- **Negative / Risks:**
  - Scaling is initially coupled across modules.
  - Requires automated guardrails to prevent boundary erosion.
- **Validation (fitness function):**
  - **ArchUnit** tests fail the build if a module imports internal types of another module or touches legacy implementations outside the ACL.
