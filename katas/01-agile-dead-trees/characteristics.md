# Architecture Characteristics (`-ilities`)

Rule: choose **4 priority characteristics**. You cannot maximize everything simultaneously.

| Priority | Characteristic | Why it matters in this kata | Metric / Fitness Function |
|----------|----------------|-----------------------------|---------------------------|
| 1 | **Modularity / Maintainability** | First step of a long-term modernization with a small team; poor coupling now stalls the whole migration. | **ArchUnit** tests blocking forbidden cross-module imports and ensuring the domain never depends on legacy/infra details. |
| 2 | **Workflow / Domain Agility** | The publisher competes on time-to-publish and author retention; editorial workflow changes must stay safe and testable. | TDD tests covering every valid and invalid chapter lifecycle transition. |
| 3 | **Elasticity / Read Performance** | Launches drive catalog read spikes (thousands to millions of customers) and beta chapter fan-out bursts. | **Hyperfoil** open-model benchmark measuring p95/p99 latency and throughput for catalog reads and beta publish/outbox writes. |
| 4 | **Interoperability (Legacy Isolation)** | Royalties, distribution, and physical printing remain locked in spreadsheets and a mainframe. | All legacy interactions go exclusively through `legacy` module ports (enforced by **ArchUnit**). |

## Explicit Trade-offs

What we are consciously **sacrificing** to protect the priorities above:

- **Independent deployment per domain (microservices):** traded for operational simplicity and local transactional consistency in a modular monolith.
- **Immediate consistency for beta delivery:** publishing confirms immediately for the author/editor, while subscriber delivery is eventually consistent via the outbox.
- **Absolute raw network throughput:** Quarkus is chosen for strong performance + productivity; if Hyperfoil highlights a bottleneck, we can benchmark alternatives (e.g., Vert.x / plain JDK Virtual Threads).
