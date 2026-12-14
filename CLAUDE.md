# Project: MMAW — My Meds Actually Work

Personal Adaptive Medication Planning platform combining agentic
research with deterministic constraint-based planning.

## Project Structure & Area Rules

Each area is a self-contained build in its own folder. Its stack, commands, and
conventions live in `.claude/rules/`:

- **`mmaw-be/`:** `backend.md`, `backend-tests.md`, `migrations.md`
- **`mmaw-fe/`:** `frontend.md`, `frontend-tests.md`

Keep area-specific code and build files inside their folder; the repository root
is for what spans both, such as Docker Compose and documentation.

These load automatically only when a matching file is read. Before planning
work in an area or creating its first files, read its rules explicitly.

## Dependencies & Versions

- Take versions from the build files (version catalog, Gradle toolchain,
  `package.json`, lockfile, Dockerfile), not from documentation: a copy there
  goes stale silently.
- When bumping a language runtime, update the build configuration and Docker
  images together, because a mismatch only surfaces at container build or
  startup.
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
- Introduce abstractions only when justified by actual requirements.
- Avoid speculative generalization and premature optimization.
- Keep entry points (REST, MCP, scheduled jobs, etc.) as thin adapters over
  shared application services: duplicated business logic will diverge and
  give different answers to the same question.

## API Contract

- Give each protocol we expose one machine-readable contract, such as the
  OpenAPI document for REST or the tool schemas for MCP. Check the provider and
  every consumer and fake in this repository against it: otherwise each side
  passes its own tests while they disagree.
- Let callers tell failures apart without parsing text: report every problem,
  each with a stable code and, where relevant, the field it refers to. Carry
  this in the protocol's own error mechanism, because its clients look for
  failures only there.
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
- Send real PII data to external services.
- Expand implementation beyond the requested scope.
- Commit, push, or deploy changes.
- Modify agent instruction files.
