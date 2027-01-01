# Retrospective — Kata 01: Agile Dead Trees

## What went well
- **Executable fitness functions (ArchUnit):** 7 automated rules enforce cycle freedom, isolated module boundaries (`authoring`, `review`, `beta`, `catalog`, `legacy`), ACL containment (`..legacy.internal..`), and framework-free `..domain..` packages on every `mvn test` and CI run.
- **Cross-module Dependency Inversion (`beta` → `authoring`):** `AuthoringService.publishBeta` invokes the outbound port `ChapterPublishedNotifier`, implemented by `TransactionalOutboxBetaNotifier` with `TxType.MANDATORY`. Both the chapter update and the `beta.outbox_events` insert commit atomically inside the same PostgreSQL transaction while preserving an acyclic DAG.
- **Isolated PostgreSQL schemas + Flyway + `validate`:** separating `authoring`, `beta`, and `catalog` schemas from day one makes future extraction much safer without premature microservices overhead.
- **DB-enforced idempotency:** `PRIMARY KEY (event_id, subscriber_id)` + `INSERT ... ON CONFLICT DO NOTHING` guarantees redelivery produces zero duplicate beta deliveries.
- **Edge validation vs. domain invariants:** `quarkus-hibernate-validator` removes REST payload boilerplate (`400 Bad Request`), while domain constructors/state machines keep invariants safe regardless of caller.

## What hurt / surprised us
- **Percentile scale trap in Hyperfoil/HdrHistogram:** `StatisticsSnapshot.getPercentiles(double[])` delegates straight to `Histogram.getValueAtPercentile(d)`, which expects **`0..100` (`{50.0, 95.0, 99.0}`)**, not `0..1`. Our first run printed `p50 == p95 == p99 < mean`, which immediately exposed the bug — always sanity-check tail latency distributions!
- **Read vs. write asymmetry:** `chapter-publish-beta-outbox` (update chapter + insert snapshot + insert outbox row + commit fsync) is **~28x slower at p50** (`5.96 ms` vs `0.21 ms`) than `catalog-get-by-id`.
- **Single-host contention:** running Hyperfoil, Quarkus JVM, and PostgreSQL 18 on the same 12-core host triggered Hyperfoil's `CpuWatchdog` (>80% CPU on multiple cores during `beta-publish-outbox`), which explains the sporadic `max` spikes (`51–67 ms`).
- **JPA deprecation warnings on Hibernate ORM 8:** raw `Query.executeUpdate()` / `getResultList()` emit deprecation warnings in Java 25 / Quarkus 4 — worth switching to typed queries/Panache in future katas.

## Hyperfoil Benchmark Results

- **Date:** `2027-01-01T16:15:33Z`
- **Environment:** 12 CPUs, 30 GiB RAM (16 GiB available), Temurin OpenJDK `25.0.5`, Quarkus `4.0.2.1` fast-jar (`-Xmx512m`), PostgreSQL `18` (Docker)
- **Seeded data:** 20 catalog books, 50 beta subscribers on the target book
- **Load model:** Open model (`constantRate`), 64 shared HTTP connections, 5s warmup + 15s steady-state
- **Runner:** `katas/01-agile-dead-trees/benchmarks/run-benchmarks.sh`

### `kata-01-catalog-read` (~995 total HTTP req/s steady-state)

| Phase | Metric | Requests | Responses | Errors | Req/s | Mean (ms) | p50 (ms) | p95 (ms) | p99 (ms) | Max (ms) |
|-------|--------|----------|-----------|--------|-------|-----------|----------|----------|----------|----------|
| steadyRead | catalog-get-by-id | 7465 | 7465 | 0 | 497.7 | 0.24 | 0.21 | 0.40 | 0.56 | 10.29 |
| steadyRead | catalog-list | 7465 | 7465 | 0 | 497.7 | 0.36 | 0.31 | 0.69 | 1.22 | 7.80 |
| warmup | catalog-get-by-id | 765 | 765 | 0 | 153.0 | 1.00 | 0.68 | 2.47 | 3.65 | 15.07 |
| warmup | catalog-list | 765 | 765 | 0 | 153.0 | 1.47 | 1.17 | 3.34 | 4.62 | 15.79 |

### `kata-01-beta-publish-outbox` (~348 transactional write HTTP req/s steady-state)

| Phase | Metric | Requests | Responses | Errors | Req/s | Mean (ms) | p50 (ms) | p95 (ms) | p99 (ms) | Max (ms) |
|-------|--------|----------|-----------|--------|-------|-----------|----------|----------|----------|----------|
| steadyPublish | chapter-approve-review | 1305 | 1305 | 0 | 86.9 | 4.80 | 4.29 | 7.01 | 10.88 | 52.43 |
| steadyPublish | chapter-create | 1305 | 1305 | 0 | 87.0 | 5.93 | 5.37 | 8.52 | 21.63 | 67.63 |
| steadyPublish | chapter-publish-beta-outbox | 1305 | 1305 | 0 | 86.9 | 6.39 | 5.96 | 8.98 | 11.27 | 51.90 |
| steadyPublish | chapter-submit-review | 1305 | 1305 | 0 | 86.9 | 4.89 | 4.29 | 6.85 | 11.08 | 61.60 |
| warmup | chapter-approve-review | 110 | 110 | 0 | 21.9 | 6.79 | 6.16 | 11.60 | 15.79 | 19.27 |
| warmup | chapter-create | 110 | 110 | 0 | 22.0 | 11.14 | 8.22 | 21.10 | 94.37 | 105.38 |
| warmup | chapter-publish-beta-outbox | 110 | 110 | 0 | 21.9 | 11.69 | 9.83 | 19.27 | 45.35 | 50.07 |
| warmup | chapter-submit-review | 110 | 110 | 0 | 22.0 | 7.41 | 6.26 | 13.24 | 26.61 | 27.79 |

## What we would change at 20x traffic
- **Decouple and cache `catalog` reads:** add HTTP caching/Redis and PostgreSQL read replicas (or extract `catalog` first, since its schema is already isolated and reads dominate storefront traffic).
- **Scale the `beta` outbox relay independently:** move polling workers to `SELECT ... FOR UPDATE SKIP LOCKED` with batched inserts into `beta.deliveries`, or relay `beta.outbox_events` to Kafka/Pulsar for massive fan-out spikes.
- **Add pagination and indexes:** `catalog-list` returns the whole table right now; add cursor pagination and composite indexes on `beta.outbox_events (status, created_at)` and `authoring.chapters (book_id, chapter_number)`.
- **Keep `authoring` and `review` together:** their traffic is orders of magnitude lower than storefront reads and beta fan-out — splitting them out would add distributed complexity with zero payoff.
