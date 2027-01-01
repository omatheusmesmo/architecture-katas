# ADR-002: Logical Multi-Tenancy and Attendee-Only Slide Security

- **Status:** Accepted
- **Date:** 2027-01-01

## Context

Each conference requires its own independent branding ("skinning"), and speaker slide decks must only be accessible to registered attendees of that specific conference — while keeping deployment count minimal for a tiny support staff.

## Decision

Use **logical multi-tenancy** scoped by `conferenceId`:
- Every conference stores an independent `ConferenceTheme` (brand name, primary/accent colors, logo URL) served via API for client-side skinning.
- Attendee tickets bind `(conferenceId, attendeeId, ticketCode)`.
- Slide endpoints validate the caller's attendee ticket against the requested slide's `conferenceId`:
  - Missing ticket → `401 Unauthorized`
  - Ticket from another conference or unknown attendee → `403 Forbidden`
  - Valid ticket for that conference → `200 OK`

## Alternatives Considered

1. **One deployment + database per conference (silo model):** strongest isolation and customizability, but completely unmanageable for a tiny support staff running dozens of conferences.
2. **Global slide URLs / shared attendee token:** leaks speaker material across conferences or to unauthenticated users.

## Consequences and Trade-offs

- **Positive:**
  - Zero extra infrastructure per new conference (instant onboarding via config/API).
  - Clear, testable tenant-scoped authorization rule for speaker slides.
- **Negative / Risks:**
  - A missing `conferenceId` predicate in a query could cause cross-tenant leaks — mitigated by explicit tests covering cross-conference access.
- **Validation (fitness function):**
  - TDD + `@QuarkusTest` security tests proving `401`, `403` (cross-conference ticket), and `200` (valid attendee).
