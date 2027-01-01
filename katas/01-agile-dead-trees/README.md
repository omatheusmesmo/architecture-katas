# Kata 01: Agile Dead Trees

> Source: [Architectural Katas — Fundamentals of Software Architecture](https://fundamentalsofsoftwarearchitecture.com/katas/)

## 1. Problem Summary

A book publisher wants to unify its **authoring CMS** with its **online bookstore** to publish and deliver books to customers as quickly as possible — both electronic ("e-form") and physical ("dead trees"), including early-access **beta** editions.

## 2. Users and Estimated Scale

- **Publisher employees:** dozens (technical editors, copy-editors, operations)
- **Authors:** hundreds
- **Customers:** thousands to millions (browsing/purchasing in the catalog and receiving beta chapter updates)
- **Spikes:** popular book launches or beta chapter fan-out to thousands of subscribers

## 3. Questions and Assumptions

Because the prompt is intentionally ambiguous, we assume the following for this architectural spike:

- [x] **Publishing a chapter** creates an immutable version (`ChapterPublished`) that must pass technical review and copy-editing workflows before reaching beta or final release.
- [x] **Beta subscriber delivery** can be **eventually consistent** (it must not block the author/editor "Publish" request).
- [x] **Orders and purchases** are strongly consistent within the catalog/commerce boundary.
- [x] **Legacy systems** (royalty/distribution Excel spreadsheets and printing mainframe) are isolated behind dedicated adapters (*Anti-Corruption Layer*) — deterministic fakes in the spike.
- [x] **Small team** starting a long-term modernization: keep operational overhead low now while preserving clear module boundaries for future extraction.

## 4. Scope and Non-Scope

**In scope (architectural spike):**
- Explicit module boundaries (`authoring`, `review`, `catalog`, `beta`, `legacy`) under `dev.omatheusmesmo.katas.agiledt.*`, enforced by **ArchUnit**.
- Chapter lifecycle state machine: `DRAFT` → `IN_TECH_REVIEW` → `IN_COPY_EDIT` → `PUBLISHED_BETA` → `PUBLISHED_FINAL`.
- Beta chapter publishing with a **Transactional Outbox** for asynchronous fan-out to beta subscribers.
- **Anti-Corruption Layer (ACL)** ports for physical print ordering and royalty reporting.
- **Quarkus** REST API + **Hyperfoil** benchmark (catalog reads + beta publish/outbox).

**Out of scope:**
- Web/mobile UI, real OAuth/OIDC auth, real payment gateway, live mainframe integration.

## 5. Architecture

- Priority characteristics: [`characteristics.md`](characteristics.md)
- Decisions (ADRs):
  - [`ADR-001`: Modular Monolith as Initial Architecture](adrs/ADR-001-modular-monolith.md)
  - [`ADR-002`: Asynchronous Beta Distribution via Transactional Outbox](adrs/ADR-002-async-beta-distribution-outbox.md)
  - [`ADR-003`: Anti-Corruption Layer for Legacy Systems](adrs/ADR-003-anti-corruption-layer-legacy.md)
  - [`ADR-004`: Quarkus as Default Runtime and Benchmark Strategy](adrs/ADR-004-quarkus-stack.md)
- C4 diagrams (Mermaid): [`diagrams/c4-context-container.md`](diagrams/c4-context-container.md)

## 6. Running Tests and Benchmarks

Requires **Docker** (Quarkus Dev Services automatically provisions PostgreSQL and runs Flyway migrations during `%dev` and `%test`).

```bash
# Run unit, REST (@QuarkusTest), PostgreSQL integration, and ArchUnit fitness function tests
mvn -f katas/01-agile-dead-trees/pom.xml test

# Run Hyperfoil open-model benchmarks (builds fast-jar, starts ephemeral PostgreSQL 18, seeds data, cleans up)
./katas/01-agile-dead-trees/benchmarks/run-benchmarks.sh
```

### Module Layout (`dev.omatheusmesmo.katas.agiledt`)

Acyclic dependency DAG: `legacy` → `catalog` → `beta` → `authoring`, and `review` → `authoring`.

- `authoring` — chapter aggregate, lifecycle state machine (`Chapter`), immutable snapshots (`ChapterVersion`), `AuthoringService`, `ChapterPublishedNotifier` outbound port, PostgreSQL repository (`authoring` schema), and REST API (`/api/books/{bookId}/chapters`) with Hibernate Validator.
- `review` — technical review and copy-editing proposals (`ReviewProposal`) depending one-way on `authoring.domain`.
- `beta` — Transactional Outbox (`beta.outbox_events`), beta subscriber store (`beta.subscribers`), idempotent dispatcher (`beta.deliveries` with `ON CONFLICT DO NOTHING`), and `TransactionalOutboxBetaNotifier` implementing `authoring`'s outbound port in the same ACID transaction.
- `catalog` — `Book`, `PurchaseOrder`, `CatalogService`, PostgreSQL repositories (`catalog` schema), domain ports (`PrintOrderPort`, `RoyaltyReportingPort`), and REST API (`/api/catalog/books`) with Hibernate Validator.
- `legacy` — Anti-Corruption Layer (`legacy.internal.LegacyMainframePrintAdapter` and `legacy.internal.LegacyExcelRoyaltyAdapter`).

## 7. Retrospective

See [`retro.md`](retro.md).
