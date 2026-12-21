---
paths:
  - "mmaw-be/**/src/test/**"
---

# Backend tests

- Use Kotest (FunSpec, Kotest assertions) on JUnit Platform, so tests share one
  structure and one style of failure output.
- Use property-based tests for deterministic logic and invariants, and
  data-driven tests for multiple input scenarios.
- Use kotlinx-coroutines-test for coroutines and testApplication for endpoints.
- Cover every new route in `OpenApiContractTest`: nothing else compares
  responses with the OpenAPI document.
- Fake external services at the lowest layer we control, so our serialization
  and error handling still run: MockEngine for Ktor clients, a local stub
  server for SDKs with their own HTTP client.
- When behavior depends on a database, cache, or broker, test against the real
  engine in Testcontainers, matching the deployed image and extensions.
  In-memory substitutes hide dialect differences.
- Use MockK primarily at effectful boundaries; prefer real implementations over
  internal mocks.
- Inject clocks and other nondeterministic dependencies.
