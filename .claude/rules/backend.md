---
paths:
  - "mmaw-be/**"
---

# Backend

## Stack

- **Language:** Kotlin on the JVM, Kotlin Coroutines, Arrow
- **Framework:** Ktor (Netty, kotlinx.serialization), Koin for DI
- **Database:** PostgreSQL, HikariCP, JetBrains Exposed, Flyway
- **Agent Integration:** MCP
- **Testing:** Kotest, JUnit Platform, MockK, Ktor Test Host, Testcontainers
- **Build:** Gradle Kotlin DSL

## Commands

`mmaw-be/` is the Gradle root: the wrapper, settings, and version catalog live
there. Run these from `mmaw-be/`.

- **Compile:** `./gradlew classes testClasses`
- **Run All Tests:** `./gradlew test`
- **Run Specific Test:** `./gradlew test --tests "<fully-qualified-test-name>"`
- **Static Analysis:** `./gradlew detekt`
- **Formatting Check:** `./gradlew ktlintCheck`
- **Run Locally:** `./gradlew run`

- Always use the Gradle Wrapper: a global Gradle may differ in version.
- Name additional test source sets `*Test` (such as `liveTest`), so the test
  rules load for them too.

## Language

- Prefer `val`, immutable data structures, and pure functions.
- Use sealed interfaces for closed hierarchies and exhaustive `when`.
- Model invariants through types where practical.
- Avoid `!!`, unsafe casts, and unchecked assumptions.
- Avoid unnecessary functional abstractions.
- Follow existing project conventions consistently.

## Errors

- Return expected failures as typed values (Arrow `Either`/`Raise`) so callers
  must handle them. Fail fast when later steps depend on earlier ones;
  accumulate when checks are independent, so the caller gets every problem at
  once, not just the first.
- If a caller can act on a technical failure (timeout, rate limit), convert it
  to a typed error in the adapter. Let exceptions represent only what nobody
  can meaningfully handle.
- Translate errors once, at each entry point, into that protocol's own format
  (StatusPages for HTTP, tool errors for MCP). Never expose internals.

## Boundaries

- Keep handlers thin: parse, validate, invoke, respond.
- Parse input into explicit boundary types, separate from domain and
  persistence models, so the wire format can change independently. Use
  `@Serializable` for structured payloads; validate files and streams before
  they reach application services.
- Keep framework, database, and SDK types inside the adapter that uses them,
  so replacing a library does not touch domain logic.

## Coroutines

- Follow structured concurrency; never use `GlobalScope` or detached
  coroutines. Tie background tasks to an explicitly managed lifecycle.
- Do not swallow coroutine cancellation.
- Choose a dispatcher by what the work does to its thread: blocking calls go to
  an I/O dispatcher, CPU-heavy work such as planning to a bounded CPU
  dispatcher. Either one on a request thread stalls unrelated requests.
  Non-blocking drivers need no dispatcher switch.

## Database access

- Define transaction boundaries explicitly.
- Keep slow or unbounded work (network, LLM, solver) outside transactions: it
  holds pooled connections and locks. Re-check any state that may have
  changed before writing the result.
- Use parameterized queries.
- Avoid unnecessary database round trips.
