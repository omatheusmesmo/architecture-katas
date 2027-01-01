# ADR-001: Event-Driven Modular Core + Cache-Aside for Bursty Traffic

- **Status:** Accepted
- **Date:** 2027-01-01

## Context

Unlike Kata 01 (steady editorial + commerce workflows), *All Stuff, No Cruft* faces extreme **bursty traffic**: almost zero load between conferences, then thousands of attendees simultaneously refreshing schedules, voting, and checking room changes during live transitions — all maintained by a **very small support staff**.

## Decision

Build an **Event-Driven Modular Core** backed by **Cache-Aside** for conference schedules:
- Schedule reads hit an in-process cache keyed by `conferenceId`, falling back to PostgreSQL on a miss.
- Room/time updates commit to PostgreSQL and emit a `ScheduleChangedEvent` through a domain event port.
- Listeners react independently: one **invalidates the cache entry** and another **fans out real-time notifications** to connected conference subscribers.

## Alternatives Considered

1. **Kafka/microservices event mesh:** handles huge multi-region throughput, but a 1–2 person ops team cannot justify running brokers, partitions, and consumer lag alerts for idle months.
2. **Uncached direct PostgreSQL reads:** operationally simplest, but live keynote-break bursts hammer the DB connection pool repeatedly for identical immutable-ish schedule payloads.

## Consequences and Trade-offs

- **Positive:**
  - Read bursts are absorbed in memory at sub-millisecond latency without over-provisioning PostgreSQL.
  - Decoupled event listeners keep notification fan-out out of the organizer's write path.
  - Very low ops burden (single deployable, zero mandatory broker).
- **Negative / Risks:**
  - In-process cache and event bus are node-local; horizontal scaling beyond 1 instance requires swapping the cache/bus ports to Redis/Valkey or managed pub/sub.
  - Brief eventual consistency window between DB commit and cache eviction.
- **Validation (fitness function / benchmark):**
  - TDD tests verifying cache hit, DB update, event-driven eviction, and subscriber notification delivery.
  - **Hyperfoil** open-model burst benchmark comparing uncached vs. cache-aside schedule reads.
