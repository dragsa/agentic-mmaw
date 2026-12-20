# 0001. Backend multi-module structure

- **Status:** Accepted
- **Date:** 2026-12-20

## Context

The backend needs a module structure before the first code lands. REST and MCP
must share the same services, and domain logic must stay separate from the
database, the entry points, and LLM integrations.

"Module" below means a Gradle module; Koin modules are always named as such.

## Decision

| Module | Contains | Depends on |
|---|---|---|
| `common` | Shared utilities | – |
| `core` | Domain types, services including the planner, repository and transaction interfaces | – |
| `data` | Tables, repository implementations, database connection, migrations | `core` |
| `protocol` | Serializable API types | – |
| `http` | Routes, authentication and authorization, protocol-to-domain mapping, OpenAPI document | `core`, `protocol` |
| `mcp` | MCP tools and their routes | `core` |
| `research` | Agentic research: LLM and external medical sources | `core` |
| `app` | Entry point, configuration loading, assembly of all modules | all |

Any module may also use `common`, which depends on no other module.

1. **Repositories:** interfaces live in `core`, Exposed implementations in
   `data`. Otherwise `core` needs `data` for repositories while `data` needs
   `core` for domain types, and Gradle rejects the cycle.
2. **Transactions:** services set the boundaries through a small interface in
   `core`, implemented in `data`. LLM and planner work stays outside
   transactions.
3. **Dependency injection:** each service has its own Koin module. Each Gradle
   module combines its Koin modules into one umbrella Koin module, and `app`
   loads only the umbrellas. This applies to every module that has something to
   inject, including `core`.
4. **Configuration:** each module declares a plain typed config class. Only
   `app` reads environment variables.
5. **Protocol:** stays a separate module, because future services may need it
   as a jar.
6. **MCP and research:** both are modules. Their folders are placeholders for
   now.
7. **Authentication and authorization:** both live in `http`. Clients send an
   API key as a bearer token.
8. **Planner:** a package in `core`, because it is a service like the others.
9. **OpenAPI document:** owned by `http`, in `http/src/main/resources`.
10. **MCP access:** `http` defines the API key check, `mcp` exposes plain routes
    without one, and `app` mounts those routes behind the check. The two modules
    stay independent, and there is only one check to maintain.
11. **Build setup:** shared build configuration lives in convention plugins, and
    each module applies the ones it needs in its own Gradle file. The plugins
    are in `build-logic`, a separate Gradle build that `settings.gradle.kts`
    includes, because Gradle must compile them before it reads the module files
    that apply them. `build-logic` is not an application module, so it is not in
    the table above.

### Rejected

- **`subprojects { }` in the root Gradle file**, instead of convention plugins:
  shorter, but the root would configure every module from outside. A module's
  own file would not show what it is, and every difference between modules would
  become a special case in the root.
- **`buildSrc`**, instead of `build-logic`: it would also work, and the
  difference is small. `build-logic` is included explicitly, while Gradle adds
  `buildSrc` to every build script because of its folder name.

### Out of scope for now

- Background work: research runs, scheduled jobs, and their lifecycle.

## Consequences

- `core` depends on Koin. This is a deliberate exception to "Keep domain logic
  independent of frameworks and infrastructure" in `CLAUDE.md`.
- `protocol` must not depend on `core`, or every consumer of the jar would pull
  in the domain. If it uses `common`, `common` has to be published with it.
- Services in `core` do not check access and trust their caller. `app` must
  mount every route that reaches them behind the API key check, and needs a test
  that MCP requests without a valid key are rejected.
- The OpenAPI document and the API types live in different modules, so `http`
  needs tests that compare its responses with the document.
- `build-logic` adds a compile step to clean builds and whenever a convention
  plugin changes. The plugins look up version catalog entries by name, so a typo
  only shows up when Gradle runs.

## Notes to future self

### MCP endpoint: authentication and `ContentNegotiation`

Checked in the MCP Kotlin SDK source at commit `59fa923` (2026-12-11).

**Authentication.** Do not use `Application.mcpStreamableHttp`. It registers its
own routes at the application root, so `app` cannot mount it inside
`authenticate { }`, and the endpoint would be open. Declare the `/mcp` routes in
`mcp` and pass calls to `StreamableHttpServerTransport`, as the SDK's
`simple-streamable-server` sample does when authentication is on. These routes
also need Ktor's `SSE` plugin. `Route.mcp` can be nested, but uses the
deprecated SSE transport.

**`ContentNegotiation`.** `http` and `mcp` run on one server and both need this
plugin. Decide in `app` who installs it before adding the first MCP tool:

- MCP needs `json(McpJson)`. Other settings can make its responses fail to
  serialize at runtime.
- With our own routes, the SDK does not install the plugin for us.
  `mcpStreamableHttp` does, so calling it before our own
  `install(ContentNegotiation)` makes ours fail as a duplicate.

### Running a single test

`./gradlew test --tests "X"` fails with "No tests found for given includes" in
every module that has tests but no match. Name the module instead:

```
./gradlew :<module>:test --tests "X"
```

Checked with Gradle 9.9.4.

### Docker build

- With `app` as the entry point, the fat jar moves from `build/libs` to
  `app/build/libs`. Update the `COPY` path in the `Dockerfile`.
- Flyway finds its PostgreSQL support through a `META-INF/services` file. Check
  that it survives jar merging by starting the container. Not verified yet.

## Open points

- **API keys:** how they are issued, stored, and linked to a user. A separate
  ADR will follow.
