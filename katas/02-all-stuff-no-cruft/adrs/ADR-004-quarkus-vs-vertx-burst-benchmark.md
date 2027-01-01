# ADR-004: Quarkus vs. Vert.x Burst Benchmark Strategy

- **Status:** Accepted
- **Date:** 2027-01-01

## Context

The repository defaults to **Quarkus 4** (Java 25), while staying open to alternatives whenever numbers prove a meaningful gain in latency, throughput, or memory efficiency. *All Stuff, No Cruft*'s bursty schedule reads make it the ideal kata to run a real head-to-head comparison.

## Decision

Implement the full Kata 02 spike in **Quarkus 4** (with PostgreSQL + Cache-Aside), then run a **Hyperfoil** open-model burst comparison across three configurations using the exact same JSON contract and hardware:
1. **Quarkus 4 — Uncached** (direct PostgreSQL read per burst request)
2. **Quarkus 4 — Cache-Aside** (in-process cache invalidated by `ScheduleChangedEvent`)
3. **Lean Vert.x HTTP server — Cache-Aside** (minimal non-blocking spike serving the same cached schedule endpoint)

## Alternatives Considered

1. **Guessing which runtime is faster without measuring:** violates evidence-driven architecture.
2. **Rewriting the entire kata in Vert.x:** unnecessary boilerplate; benchmarking the hot read path isolates the exact runtime overhead delta while keeping domain productivity in Quarkus.

## Consequences and Trade-offs

- **Positive:**
  - Separates the architectural win (**Cache-Aside**) from the runtime win (**Quarkus vs. Vert.x**).
  - Reuses `benchmarks/HyperfoilRunner.java` with zero duplicate harness code.
- **Negative / Risks:**
  - Single-host benchmarks must document CPU contention and run warmups to stay fair.
- **Validation (benchmark):**
  - Side-by-side Hyperfoil tables (`p50`, `p95`, `p99`, `max`, `req/s`, `0 errors`) recorded in [`../retro.md`](../retro.md).
