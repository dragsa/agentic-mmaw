# 0002. Access control

- **Status:** Accepted
- **Date:** 2026-12-21

## Context

One instance holds the medication data of several people. REST and MCP reach the
same services in `core`, so both must apply the same access rules. In MCP, an
LLM chooses the tool arguments, so they cannot be trusted to say who is calling.

## Decision

1. **`core` decides.** It defines `UserId`, resolves an API key to a `UserId`,
   and checks in its services what that user may access. The key lookup is an
   interface in `core`, implemented in `data`, like the repositories.
2. **Ktor does the HTTP part.** Clients send an API key as a bearer token.
   `http` defines one Ktor bearer check, which reads the key, asks `core`, and
   either attaches the `UserId` to the call or answers 401. It has no rules of
   its own.
3. **One check for both entry points.** `app` mounts the `mcp` routes behind the
   same check. `http` and `mcp` depend on `core`, not on each other.
4. **No operation without a `UserId`.** Every service operation that `http` or
   `mcp` can call takes one, including operations on shared data such as drug
   interactions. The only exception is resolving an API key, which produces it.
   `/health` stays open, because it calls no service.
5. **A `UserId` comes only from the check**, never from a path, query, body, or
   MCP tool argument.
6. **People reach only their own data.** Repository operations on personal data
   take the `UserId` too, so queries filter by owner. Another person's record is
   reported as not found, so its existence does not leak.

### Rejected

- **Authorization in `http`:** `mcp` cannot reach it, so any valid key would
  give MCP clients access to everyone's data.
- **Authorization in each entry point:** the copies would diverge and give
  different answers.
- **Authentication in Ktor alone:** Ktor checks a key through a function we
  provide, but whose key it is comes from stored data, which `http` reaches only
  through `core`.

### Out of scope for now

- Shared access, such as caregivers. Operations would then need two IDs: who is
  asking, and whose data it is.
- Administrator roles.

## Consequences

- REST and MCP follow the same rules. A new entry point cannot forget the
  `UserId`, because the call would not compile.
- The compiler does not check where a `UserId` came from. Decision 5 depends on
  review and tests.
- `core` stays independent of Ktor: it receives the key as a plain value.
- Services need tests that one person can neither read nor change another
  person's record.
- `app` needs tests that REST and MCP requests without a valid key are rejected,
  and that each passes on the `UserId` that belongs to the key.
- Tables with personal data need an owner column from their first migration.
- `http` and `mcp` will need Ktor's `ktor-server-auth` library.

## Notes to future self

### MCP endpoint

Checked in the MCP Kotlin SDK source at commit `59fa923` (2026-12-11).

- **Own routes.** Do not use `Application.mcpStreamableHttp` or
  `mcpStatelessStreamableHttp`. They register their routes at the application
  root, so `app` cannot mount them behind the check, and the endpoint would be
  open. Declare the `/mcp` routes in `mcp` and pass calls to
  `StreamableHttpServerTransport`, as the SDK's `simple-streamable-server`
  sample does when authentication is on. `Route.mcp` can be nested, but uses the
  deprecated SSE transport.
- **`UserId` in tools.** A tool handler receives the tool request and the client
  connection, but not the Ktor call. Read the `UserId` in the route and create
  the MCP `Server` for it, so its tools already know the user.
- **Sessions.** Prefer stateless mode: `setSessionIdGenerator(null)` and one
  `Server` per request. With sessions, the SDK finds a session by its
  `Mcp-Session-Id` alone, so anyone with a valid key and another person's
  session ID would act as that person. If SSE streams make sessions necessary,
  store the `UserId` with each session, reject requests from anyone else, and
  install Ktor's `SSE` plugin.
- **`Host` and `Origin`.** With our own routes, the SDK does not check these
  headers. Install its `DnsRebindingProtection` plugin on the route.

### Ktor type-safe authentication

`authenticateWith` gives a route a principal that is never null, which suits
decision 4. It was still experimental in the Ktor documentation on 2026-12-21.
The classic `authenticate` works too, but its principal is nullable.

## Open points

- **API keys:** how they are issued, stored, revoked, and linked to a user. A
  separate ADR will follow.
