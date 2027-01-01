# ADR-003: Anti-Corruption Layer for Legacy Systems

- **Status:** Accepted
- **Date:** 2027-01-01

## Context

Critical publishing data — distribution tracking, physical printing, and royalties — lives in heterogeneous legacy systems ranging from emailed Excel spreadsheets to deep mainframe integrations.

## Decision

Isolate all legacy integrations behind the **`legacy`** module acting as an **Anti-Corruption Layer (ACL)**:
- Core domain modules (`catalog`) depend solely on domain-owned ports (`PrintOrderPort`, `RoyaltyReportingPort`).
- The `legacy` module translates domain models into legacy contracts (CSV/spreadsheet formats, mainframe payloads).

## Alternatives Considered

1. **Calling legacy clients / using legacy DTOs directly inside `catalog`:** leaks mainframe/spreadsheet concepts into the core domain and blocks modernization.
2. **Big-bang legacy rewrite:** high risk and indefinitely delays unifying the CMS and bookstore.

## Consequences and Trade-offs

- **Positive:**
  - Protects the core domain model from legacy contamination.
  - Makes core tests deterministic via fakes and supports incremental *Strangler Fig* migration.
- **Negative / Risks:**
  - Small extra mapping/translation layer.
- **Validation (fitness function):**
  - **ArchUnit** rule forbidding any module outside `legacy` from importing legacy adapters or DTOs.
