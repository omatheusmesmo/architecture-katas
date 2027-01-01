# Architecture Katas (Java)

A hands-on study monorepo solving the [Architectural Katas](https://fundamentalsofsoftwarearchitecture.com/katas/) from *Fundamentals of Software Architecture* (Mark Richards & Neal Ford).

Each kata lives isolated under `katas/<nn>-<slug>/` with its own architecture docs, ADRs, C4 diagrams (Mermaid), Java code (TDD), and **Hyperfoil** benchmarks where performance matters.

## Repository Rules

- **English only** for all code, documentation, ADRs, commit messages, and PRs.
- **One commit per PR** (atomic Conventional Commits on a dedicated branch per PR).
- **Group ID / root package:** `dev.omatheusmesmo` (from `omatheusmesmo.dev`).
- **TDD** (Red → Green → Refactor) for every functional increment, plus **ArchUnit** fitness functions to enforce architectural boundaries.
- **Quarkus as the default stack**, with targeted benchmarks against alternatives (e.g., Vert.x, Helidon, plain JDK Virtual Threads) whenever throughput, latency, or memory justifies the comparison.
- **Intentional style diversity** across katas to learn real trade-offs instead of repeating the same pattern.

## Structure

```text
architecture-katas/
├── README.md
├── benchmarks/          # Hyperfoil guidelines and comparison results
├── templates/           # README, characteristics (-ilities), and ADR templates
└── katas/               # Isolated katas with docs + ADRs + code + tests
```

## Katas Index

| # | Kata | Architectural Style | Stack | Key `-ilities` | Hyperfoil Benchmark | Status |
|---|------|---------------------|-------|----------------|---------------------|--------|
| 01 | [Agile Dead Trees](katas/01-agile-dead-trees/README.md) | Modular Monolith + Outbox + ACL | Java 25 / Quarkus 4 | Modularity, Domain Agility, Elasticity, Legacy Isolation | `get-by-id` p99 `0.56 ms` @ 498 rps; `publish-beta` p99 `11.27 ms` @ 87 rps | Completed (PR 5) |
| 02 | [All Stuff, No Cruft](katas/02-all-stuff-no-cruft/README.md) | Event-Driven + Cache-Aside + Multi-Tenant | Java 25 / Quarkus 4 (+ Vert.x comparison) | Elasticity, Simplicity, Extensibility, Security | Planned (burst comparison) | Docs ready (PR 6) |

## Adding a New Kata

1. Create `katas/<nn>-<slug>/` using the templates from `templates/`.
2. Capture assumptions, scope, and top 3–5 architecture characteristics (`-ilities`) before writing code.
3. Record significant decisions in `adrs/` with discarded alternatives and trade-offs.
4. Implement the architectural spike with TDD and validate performance targets with Hyperfoil where relevant.
5. Capture lessons learned in `retro.md` and update the index table above.
