# Kata 02: All Stuff, No Cruft

> Source: [Architectural Katas — Fundamentals of Software Architecture](https://fundamentalsofsoftwarearchitecture.com/katas/)

## 1. Problem Summary

A conference organizer needs a platform for speakers and attendees covering:
- Online schedules with room assignments and speaker talk management;
- Attendee upvoting/downvoting of talks;
- Up-to-the-minute schedule change notifications;
- Independent branding ("skinning") per conference;
- Secure online access to speaker slides for **registered attendees only**;
- Multi-channel session evaluations (**web, email, SMS, phone**).

The defining operational constraints are **highly bursty traffic** (extreme spikes during live events, mostly idle in between) and a **very small support staff**.

## 2. Users and Estimated Scale

- **Conferences:** dozens per year (each with independent branding/theme)
- **Speakers:** hundreds across events
- **Attendees:** thousands concurrently hitting schedules, votes, and slides during live keynote/break transitions
- **Support staff:** 1–2 engineers (heavy ops tooling is explicitly a liability)

## 3. Questions and Assumptions

- [x] **Schedule reads dominate (>95% of burst traffic):** sub-second eventual consistency after a room/time change via event-driven cache invalidation is acceptable.
- [x] **Talk voting is idempotent** per `(conferenceId, talkId, attendeeId)` and supports flipping a vote (`UP` ↔ `DOWN`).
- [x] **Multi-tenant isolation is logical** (`conferenceId` scoping + per-conference branding/theme JSON) to avoid running separate clusters per conference.
- [x] **Slide access** requires a valid registered attendee ticket belonging to that exact conference (no cross-conference access).
- [x] **Multi-channel evaluations** (web, email, SMS, phone) normalize into a single canonical domain evaluation record.

## 4. Scope and Non-Scope

**In scope (architectural spike):**
- Event-driven modular core under `dev.omatheusmesmo.katas.allstuff.*`, enforced by **ArchUnit**.
- Multi-tenant conference branding & attendee ticket registration (`conference`).
- Talks, room assignments, **cache-aside** schedule reads, and `ScheduleChangedEvent` publishing (`schedule`).
- Idempotent attendee talk voting (`voting`).
- Real-time event fan-out + automatic cache invalidation on `ScheduleChangedEvent` (`notifications`).
- Attendee-gated slide access returning `401`/`403` vs `200` (`slides`).
- Pluggable multi-channel evaluation adapters for Web, Email, SMS, and Phone (`evaluations`).
- **Hyperfoil** burst benchmark comparing **Quarkus uncached vs. Quarkus cache-aside vs. a lean Vert.x spike**.

**Out of scope:**
- Live SMS/telephony gateways (Twilio/SIP), S3/CDN binary storage, OAuth/SSO login UI, full frontend.

## 5. Architecture

- Priority characteristics: [`characteristics.md`](characteristics.md)
- Decisions (ADRs):
  - [`ADR-001`: Event-Driven Core + Cache-Aside for Bursty Traffic](adrs/ADR-001-event-driven-cache-aside.md)
  - [`ADR-002`: Logical Multi-Tenancy and Attendee-Only Slide Security](adrs/ADR-002-multi-tenant-skinning-and-slide-security.md)
  - [`ADR-003`: Inbound Channel Adapters for Multi-Channel Evaluations](adrs/ADR-003-multi-channel-evaluation-adapters.md)
  - [`ADR-004`: Quarkus vs. Vert.x Burst Benchmark Strategy](adrs/ADR-004-quarkus-vs-vertx-burst-benchmark.md)
- C4 diagrams (Mermaid): [`diagrams/c4-context-container.md`](diagrams/c4-context-container.md)

## 6. Running Tests and Benchmarks

To be added in the spike implementation PRs.

## 7. Retrospective

See [`retro.md`](retro.md).
