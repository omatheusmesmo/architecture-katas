# Architecture Characteristics (`-ilities`)

Rule: choose **4 priority characteristics** driven directly by the business context — bursty live traffic and a tiny support team.

| Priority | Characteristic | Why it matters in this kata | Metric / Fitness Function |
|----------|----------------|-----------------------------|---------------------------|
| 1 | **Elasticity / Burst Readiness** | Conferences sit idle most of the year and explode with concurrent schedule reads, votes, and notifications during live breaks. | **Hyperfoil** open-model burst benchmarks (`constantRate` / `increasingRate`) measuring p50/p95/p99 latency comparing uncached vs. cache-aside Quarkus vs. lean Vert.x. |
| 2 | **Operational Simplicity** | A very small support staff (1–2 engineers) cannot operate Kafka clusters, service meshes, or per-conference deployments. | Single-deployable core with zero mandatory external broker in the spike (clean event port ready for managed pub/sub if scaling horizontally). |
| 3 | **Extensibility (Skinning & Channels)** | Each conference has its own branding, and evaluations arrive via web, email, SMS, and phone. | **ArchUnit** rules isolating channel adapters from the domain; TDD tests verifying each evaluation channel normalizes identically. |
| 4 | **Security (Attendee-Only Slides)** | Speaker slide decks must never leak to non-attendees or attendees of a different conference. | TDD and `@QuarkusTest` checks verifying `401`/`403` for missing/wrong-conference tickets and `200` for valid conference attendees. |

## Explicit Trade-offs

What we are consciously **sacrificing** to protect the priorities above:

- **Strict multi-node linearizability on schedules:** traded for cache-aside read absorption with event-driven invalidation (sub-second staleness window acceptable during room changes).
- **Dedicated database/cluster per conference:** traded for logical multi-tenancy (`conferenceId` scoping) so a tiny staff can operate one platform across dozens of events.
- **Distributed broker durability in the spike:** in-process domain event bus keeps ops minimal now, behind a port that can swap to managed pub/sub (SQS/SNS/Redis Streams) when running multiple instances.
