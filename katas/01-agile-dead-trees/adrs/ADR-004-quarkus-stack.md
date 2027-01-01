# ADR-004: Quarkus as Default Runtime and Benchmark Strategy

- **Status:** Accepted
- **Date:** 2027-01-01

## Context

This repository standardizes on **Java 25** (`dev.omatheusmesmo`) with a preference for **Quarkus**, while staying open to comparing alternatives whenever throughput, latency, or memory improvements are meaningful.

## Decision

Use **Quarkus** (REST + `@QuarkusTest`) for the Kata 01 architectural spike, benchmarked with **Hyperfoil** (open model) on:
1. Concurrent book catalog reads;
2. Beta chapter publish writes into the outbox.

If Hyperfoil uncovers interesting bottlenecks (e.g., outbox contention or REST layer overhead), we will run a targeted comparison against an alternative runtime (e.g., Vert.x or plain JDK Virtual Threads).

## Alternatives Considered

1. **Spring Boot:** huge ecosystem, higher startup/memory footprint for this scenario; kept as a comparison candidate in future katas.
2. **Pure Vert.x from the start:** potentially lower overhead, but higher boilerplate for a domain-rich modular monolith.

## Consequences and Trade-offs

- **Positive:**
  - Strong balance between developer productivity, startup time, memory footprint, and runtime performance.
  - Mature support for TDD, ArchUnit, and integration testing.
- **Negative / Risks:**
  - For ultra-low-latency workloads, framework overhead may exceed a minimal Netty/Vert.x stack — to be measured, never assumed.
- **Validation (benchmark):**
  - **Hyperfoil** benchmark script under `benchmarks/` with warmup and `constantRate`/`increasingRate` phases recording p50, p95, p99, and req/s.
