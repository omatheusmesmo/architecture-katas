# ADR-003: Inbound Channel Adapters for Multi-Channel Evaluations

- **Status:** Accepted
- **Date:** 2027-01-01

## Context

Attendees can submit talk evaluations through four channels: **web, email, SMS, and phone**. Each channel arrives with a different payload format (JSON form, email text/subject, compact SMS code like `5 Great talk`, DTMF keypad digit `1-5`).

## Decision

Apply the **Inbound Channel Adapter** pattern inside the `evaluations` module:
- Keep the domain model (`TalkEvaluation`, `EvaluationChannel`, canonical `rating` 1–5 + optional comment) completely unaware of channel transport details.
- Implement dedicated parsers/adapters under `evaluations.adapters` (`WebEvaluationAdapter`, `EmailEvaluationAdapter`, `SmsEvaluationAdapter`, `PhoneEvaluationAdapter`) that normalize raw channel payloads into a single `SubmitEvaluationCommand`.

## Alternatives Considered

1. **Single conditional parser inside `EvaluationService`:** couples business rules to SMS regexes, email headers, and DTMF codes, violating OCP and complicating testing.
2. **Separate microservice per channel:** absurd ops overhead for tiny stateless payload normalization.

## Consequences and Trade-offs

- **Positive:**
  - Adding a new channel (e.g., QR/mobile push) requires zero edits to the domain or persistence layer.
  - Each adapter has fast, isolated unit tests.
- **Negative / Risks:**
  - Slight proliferation of small adapter classes.
- **Validation (fitness function):**
  - **ArchUnit** rule forbidding `evaluations.domain` from depending on `evaluations.adapters`.
  - TDD tests covering valid and malformed payloads across all 4 channels.
