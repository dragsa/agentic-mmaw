# Project: MMAW — My Meds Actually Work

Personal Adaptive Medication Planning platform combining agentic
research with deterministic constraint-based planning.

## Tech Stack

- **Language:** Kotlin 2.5, JDK 21
- **Framework:** Ktor 3.x (Netty, kotlinx.serialization)
- **Functional Programming:** Arrow
- **Concurrency:** Kotlin Coroutines
- **DI:** Koin
- **Database:** PostgreSQL, HikariCP, JetBrains Exposed
- **Database Migrations:** Flyway
- **Frontend:** React, TypeScript
- **Agent Integration:** MCP
- **Testing:** Kotest, JUnit Platform, MockK, Ktor Test Host, Testcontainers
- **Build:** Gradle Kotlin DSL
- **Infrastructure:** Docker, Docker Compose

Use dependency versions defined in the project's version catalog.
Prefer stable dependency releases.
Do not introduce or upgrade dependencies without justification.

## Build & Verification Commands

- **Compile:** `./gradlew classes testClasses`
- **Run All Tests:** `./gradlew test`
- **Run Specific Test:** `./gradlew test --tests "<fully-qualified-test-name>"`
- **Static Analysis:** `./gradlew detekt`
- **Formatting Check:** `./gradlew ktlintCheck`
- **Run Locally:** `./gradlew run`
- **Docker Compose:** `docker compose up --build`

Always use the Gradle Wrapper.

## Architectural Principles

- Prefer a functional core with an imperative shell.
- Keep domain logic independent of frameworks and infrastructure.
- Separate deterministic business logic from probabilistic AI operations.
- Isolate side effects behind explicit boundaries.
- Prefer composition over inheritance.
- Prefer explicit dependencies over hidden global state.
- Introduce abstractions only when justified by actual requirements.
- Avoid speculative generalization and premature optimization.
- Reuse application logic across REST and MCP entry points.

## Kotlin & Functional Programming

- Prefer `val`, immutable data structures, and pure functions.
- Use sealed interfaces to represent closed hierarchies.
- Prefer exhaustive `when` expressions.
- Model invariants through types where practical.
- Use Arrow `Either` and `Raise` for expected domain failures.
- Reserve exceptions for unexpected technical failures.
- Avoid `!!`, unsafe casts, and unchecked assumptions.
- Avoid unnecessary functional abstractions.
- Follow existing project conventions consistently.

## Ktor & Coroutine Guidelines

- Keep route handlers thin: parse, validate, invoke, respond.
- Keep application services independent of Ktor-specific types.
- Map typed application errors to HTTP responses at the API boundary.
- Handle unexpected exceptions centrally through StatusPages.
- Use `@Serializable` for request and response DTOs.
- Keep API DTOs decoupled from domain and persistence models.
- Follow structured concurrency.
- Never use `GlobalScope` or detached coroutines.
- Tie background tasks to an explicitly managed lifecycle.
- Execute blocking JDBC operations on an appropriate I/O dispatcher.
- Do not swallow coroutine cancellation.

## Database Guidelines

- Manage schema changes through Flyway migrations.
- Never modify previously applied migrations.
- Keep Exposed-specific types within the persistence layer.
- Define transaction boundaries explicitly.
- Do not hold database transactions open during external HTTP or LLM calls.
- Use parameterized queries.
- Avoid unnecessary database round trips.

## Testing Guidelines

- Use Kotest as the primary testing framework.
- Run tests on JUnit Platform.
- Use Kotest assertions instead of kotlin.test assertions.
- Prefer FunSpec for consistent test structure.
- Use property-based testing for deterministic business logic
  and invariant verification where appropriate.
- Use data-driven tests for multiple input scenarios.
- Use kotlinx-coroutines-test for coroutine-based tests.
- Use testApplication for Ktor endpoint tests.
- Use Ktor MockEngine for external HTTP dependencies.
- Use Testcontainers for PostgreSQL integration tests.
- Use MockK primarily at effectful boundaries.
- Prefer real implementations over internal mocks.
- Inject clocks and other nondeterministic dependencies.
- Use synthetic data in tests and examples.
- Do not require live LLM calls for the default test suite.
- Include regression tests for bug fixes.
- Do not weaken existing tests to accommodate implementation changes.

## Security & Privacy

- Never commit credentials, API keys, or personal medical data.
- Never log sensitive personal data or credentials.
- Treat external input, including LLM output, as untrusted.
- Validate data at application boundaries.
- Do not bypass authentication or authorization.
- Minimize sensitive data transmitted to external services.

## Coding Agent Guidelines

- Inspect relevant code and documentation before implementation.
- Follow existing project structure and conventions.
- Prefer the smallest coherent change that satisfies the requirements.
- Preserve unrelated user changes.
- Avoid unnecessary refactoring and formatting changes.
- Do not introduce placeholder implementations without disclosure.
- Do not weaken validation or security constraints.
- Run relevant verification commands before completing changes.
- Report verification results accurately.
- Explicitly identify unresolved issues and assumptions.

## Out of Bounds

Do not perform the following without explicit confirmation:

- Change the agreed technology stack.
- Introduce major architectural changes.
- Introduce new infrastructure services.
- Change production configuration or deployment settings.
- Modify secrets or environment mappings.
- Execute destructive database or filesystem operations.
- Send real personal medical data to external services.
- Expand implementation beyond the requested scope.
- Commit, push, or deploy changes.
- Modify agent instruction files.
