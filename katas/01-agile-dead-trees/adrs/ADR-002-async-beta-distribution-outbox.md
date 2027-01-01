# ADR-002: Asynchronous Beta Distribution via Transactional Outbox

- **Status:** Accepted
- **Date:** 2027-01-01

## Context

When a beta chapter update is published, thousands of customers need to receive it. Sending notifications synchronously inside the publish request would increase tail latency, expose partial failures, and couple editorial workflows to downstream delivery availability.

## Decision

Use the **Transactional Outbox** pattern for beta chapter publishing:
1. Inside the same transaction that transitions a chapter to `PUBLISHED_BETA`, persist a `ChapterPublishedEvent` in the outbox.
2. An asynchronous dispatcher processes pending events with *at-least-once* semantics and an idempotency key (`eventId` + `subscriberId`).

## Alternatives Considered

1. **Synchronous HTTP/email fan-out loop:** simple for small lists, but collapses under spikes and suffers from partial failures.
2. **Direct publish to a broker (Kafka/RabbitMQ) without an outbox:** introduces the *dual-write* problem (DB commit succeeds while broker publish fails, or vice versa).

## Consequences and Trade-offs

- **Positive:**
  - Eliminates dual writes between editorial state and delivery events.
  - Fast response for authors/editors (`202 Accepted` after local commit).
  - Allows plugging in Kafka/Pulsar/SQS later by replacing only the relay.
- **Negative / Risks:**
  - Eventual consistency between publishing and subscriber delivery.
  - Subscribers/dispatchers must be idempotent due to possible redelivery.
- **Validation (fitness function / benchmark):**
  - TDD tests proving atomicity (failed commit produces no outbox event) and idempotency (reprocessing the same event does not duplicate delivery).
  - **Hyperfoil** benchmark measuring p95/p99 latency on the publish endpoint under load.
