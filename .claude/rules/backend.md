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

`mmaw-be/` is the Gradle root: the wrapper, settings, and version catalog belong
there. Run these from `mmaw-be/`.

- **Compile:** `./gradlew classes testClasses`
- **Run All Tests:** `./gradlew test`
- **Run Specific Test:**
  `./gradlew :<module>:test --tests "<fully-qualified-test-name>"`.\
  Without the module, the build fails in every other module that has tests but no match.
- **Static Analysis:** `./gradlew detekt`
- **Formatting Check:** `./gradlew ktlintCheck`
- **Formatting Fix:** `./gradlew ktlintFormat`, and for `build-logic`
  `./gradlew :build-logic:ktlintFormat`
- **Run Locally:** `./gradlew run`. It needs PostgreSQL
  (`docker compose up -d postgres` from the repository root) and `DB_URL`,
  `DB_USER`, and `DB_PASSWORD`. Take the values from `docker-compose.yaml`, with
  `localhost` as the host in `DB_URL`.

Always use the Gradle Wrapper: a global Gradle may differ in version.

In the Claude Code sandbox:

- Give Java a writable temp folder first, or Gradle fails with `Operation not
  permitted`:
  `export JAVA_TOOL_OPTIONS="$JAVA_TOOL_OPTIONS -Djava.io.tmpdir=$TMPDIR"`
- `ktlintCheck` ("Failed to run Gradle Worker Daemon") and Testcontainers tests
  ("Could not find a valid Docker environment") cannot run there. These are not
  project faults: ask the user to run them. Run tests that need no container by
  module or class, such as `./gradlew :http:test`.
- Java ignores `HTTPS_PROXY`, so downloading new dependencies fails until the
  same proxy is passed as `-Dhttps.proxy*` properties in `GRADLE_OPTS`.

## Modules

`mmaw-be/adr/0001-multi-module-structure.md` defines what each module contains
and which modules it may depend on.

- The build does not enforce that table: check it before adding a
  `project(...)` dependency.
- `core` may use Koin, an accepted exception to framework-free domain logic.
- Before adding the first tests to a module, apply the `mmaw.kotlin-tests`
  plugin in its build file instead of declaring Kotest there.
- Read the ADR's MCP notes before adding the MCP endpoint: the SDK's default
  setup would leave it without authentication.

## Language

- Prefer `val`, immutable data structures, and pure functions.
- Use sealed interfaces for closed hierarchies and exhaustive `when`.
- Model invariants through types where practical.
- Avoid `!!`, unsafe casts, and unchecked assumptions.
- Avoid unnecessary functional abstractions when using Arrow.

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
- Declare a library as `api` when its types appear in a module's public
  signatures, otherwise as `implementation`. If it stays hidden, other modules
  compile only by accident or against a different version.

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
- Put migrations in `mmaw-be/data/src/main/resources/db/migration/`, the folder
  Flyway reads by default.
- Keep slow or unbounded work (network, LLM, solver) outside transactions: it
  holds pooled connections and locks. Re-check any state that may have
  changed before writing the result.
- Use parameterized queries.
