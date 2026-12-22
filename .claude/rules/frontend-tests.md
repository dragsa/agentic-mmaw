---
paths:
  - "mmaw-fe/**/*.test.ts"
  - "mmaw-fe/**/*.test.tsx"
  - "mmaw-fe/**/*.spec.ts"
  - "mmaw-fe/**/*.spec.tsx"
  - "mmaw-fe/**/test/**"
  - "mmaw-fe/vite.config.*"
  - "mmaw-fe/vitest.config.*"
---

# Frontend tests

- Use Vitest with Testing Library. Ask before adding another test library.
- Keep shared test setup and MSW handlers in a `test/` folder, so these rules
  load for them too.
- Test what the user sees and does: query by role, label, or text rather than
  CSS class or component internals, so refactoring does not break tests.
- Test pure logic directly, without rendering. Use data-driven tests for
  multiple input scenarios and property-based tests for invariants where useful.
- Fake the backend at the network boundary with MSW rather than mocking our own
  API module or hooks, so parsing and error handling still run. Keep fakes
  consistent with the API contract.
- Cover loading, empty, failed, and stale states as well as success, especially
  where a missing warning could mislead the user.
- Reserve real-browser tests for critical journeys and behavior a simulated DOM
  cannot reproduce, because they are slower and more fragile.
- Wait for observable conditions, not fixed delays.
- Control time, time zone, locale, and randomness explicitly.
- Prefer specific assertions over large snapshots, which get updated without
  being read.
