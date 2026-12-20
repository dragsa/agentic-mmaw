# 0000. ADR format

- **Status:** Accepted
- **Date:** 2026-12-20

## Context

Architecture decisions need a record of why they were made, so that nobody later
has to follow or reverse them blindly. Records are easier to write and compare
when they share one format. `0001` already follows a well-known one, with a few
additions.

## Decision

ADRs follow **Michael Nygard's format** from
[Documenting Architecture Decisions](https://www.cognitect.com/blog/2011/11/15/documenting-architecture-decisions)
(Cognitect, 2011).

### Required parts, from Nygard

| Part | Content |
|---|---|
| Title | Number and a short noun phrase |
| Status | Proposed, Accepted, Deprecated, or Superseded, with a link to the replacement |
| Context | The facts and constraints behind the decision, stated neutrally |
| Decision | What we will do |
| Consequences | All results of the decision: positive, negative, and neutral |

### Our additions

- **Date** is required, next to the status.
- These are optional. Leave them out when empty:
  - **Rejected**, under Decision: alternatives and why we did not choose them.
  - **Out of scope for now**, under Decision: what was deliberately postponed.
  - **Notes to future self:** pitfalls to remember during implementation, with
    what they were checked against.
  - **Open points:** questions still to be answered.

### Rules

- Name files `NNNN-short-title.md`. Number them in sequence within their folder
  and never reuse a number.
- When a decision is reversed, write a new ADR and mark the old one as
  superseded. Do not delete it.
- Record one significant decision per ADR. Closely related choices may share
  one, as in `0001`.

### Template

```markdown
# NNNN. Title

- **Status:** Proposed
- **Date:** YYYY-MM-DD

## Context

## Decision

### Rejected

### Out of scope for now

## Consequences

## Notes to future self

## Open points
```

## Consequences

- Records stay short and look the same, and the reasoning stays next to the
  code.
- Because of our additions, tools that expect Nygard's exact template may need
  adjusting.
