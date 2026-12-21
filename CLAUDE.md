@CLAUDE.ak.md

# Project: MMAW — My Meds Actually Work

Personal Adaptive Medication Planning platform combining agentic
research with deterministic constraint-based planning.

## Project Structure & Area Rules

Each area is a self-contained build in its own folder. Its stack, commands, and
conventions live in `.claude/rules/`:

- **`mmaw-be/`:** `backend.md`, `backend-tests.md`, `migrations.md`
- **`mmaw-fe/`:** `frontend.md`, `frontend-tests.md`

Rules load when a matching file is opened with Read, Write, or Edit. Before
changing files in an area only from the shell, read its rules yourself.

Architecture decisions live in each area's `adr/` folder. Read the relevant ones
before a structural change. To reverse one, add a new ADR that supersedes it.

Keep area-specific code and build files inside their folder; the repository root
is for what spans both, such as Docker Compose and documentation.

## Dependencies & Versions

- Take versions from the build files (version catalog, Gradle toolchain,
  `package.json`, lockfile, Dockerfile), not from documentation: a copy there
  goes stale silently.
- When bumping a language runtime, update the build configuration and Docker
  images together, because a mismatch only surfaces at container build or
  startup.
- When bumping the PostgreSQL image in `docker-compose.yaml`, update the
  Testcontainers tests in `mmaw-be/` too: each repeats the image name.
- Prefer stable dependency releases.
- Do not introduce or upgrade dependencies without justification.

## Verification

- Verify with the toolchain that owns the changed code, through its
  project-pinned entry point. A green build of another module proves nothing,
  and global tools drift between machines.
- If a change crosses the API contract, verify both sides.
- **Run the full stack:** `docker compose up --build`

## Architectural Principles

- Prefer a functional core with an imperative shell.
- Keep domain logic independent of frameworks and infrastructure.
- Separate deterministic business logic from probabilistic AI operations.
- Isolate side effects behind explicit boundaries.
- Prefer composition over inheritance.
- Prefer explicit dependencies over hidden global state.
- Keep entry points (REST, MCP, scheduled jobs, etc.) as thin adapters over
  shared application services: duplicated business logic will diverge and
  give different answers to the same question.

## API Contract

- The OpenAPI document (`mmaw-be/http/src/main/resources/openapi.yaml`, written
  by hand) is the single source of truth for the REST API. Check backend
  responses and frontend schemas and fakes against it.
- Return errors as a list, each with a stable machine-readable code and, where
  relevant, the field it refers to.
- Send exact moments as ISO 8601 with an offset. Send recurring dose times as
  local time plus an IANA time zone, never as a UTC instant.

## Testing Principles

- Use synthetic data in tests and examples.
- The default suite must pass without third-party network access or
  credentials; otherwise it is flaky, costly, and may leak data. Keep live
  checks, including LLM calls, in a separate opt-in suite.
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

- Preserve unrelated user changes.
- Do not introduce placeholder implementations without disclosure.
- Do not weaken validation or security constraints.
- Explicitly identify unresolved issues and assumptions.

## Out of Bounds

Do not perform the following without explicit confirmation:

- Change the agreed technology stack.
- Introduce major architectural changes.
- Introduce new infrastructure services.
- Change production configuration or deployment settings.
- Modify secrets or environment mappings.
- Execute destructive database or filesystem operations.
- Send real PII data to external services.
- Expand implementation beyond the requested scope.
- Commit, push, or deploy changes.
- Modify agent instruction files.
