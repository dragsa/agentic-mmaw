---
paths:
  - "mmaw-fe/**"
---

# Frontend

## Stack

- **Language:** TypeScript (strict)
- **UI:** React (function components), MUI
- **Routing:** React Router, lazy-loaded routes
- **Server state:** TanStack Query for all server data; never copy it into
  another store
- **Client state:** React local state first; add Zustand only when UI state is
  shared across distant components
- **Forms and validation:** React Hook Form, Zod (also for API responses)
- **HTTP:** one `fetch` wrapper in the API layer
- **Build:** Vite, npm
- **Testing:** Vitest, Testing Library, MSW

Start on current stable majors that are compatible with each other. If a choice
is not listed here (such as the schedule timeline, charts, or real-browser
tests), propose it and ask: it is costly to reverse later.

## Commands

`mmaw-fe/` is the package root: `package.json` and the lockfile live there.
Run commands from `mmaw-fe/`.

- Use the scripts in `package.json`, run with npm: a second package manager
  creates a conflicting dependency tree.
- Cover type checking, linting, and tests. Many bundlers strip types without
  checking them, so a successful build does not prove the types are correct.

## Language

- Prefer `const`, immutable updates, and pure functions.
- Model closed sets of states as discriminated unions and handle them
  exhaustively, so a new state becomes a compile error.
- Avoid `any`, non-null `!`, and unchecked `as` casts: they disable the checks
  we rely on. Use `unknown` and narrow it.
- Follow existing project conventions consistently.

## Errors

- Treat loading, empty, failed, and stale as explicit states. Never render a
  failed or incomplete request as an empty result: the user may act on it.
- Branch on the API's typed error codes, not on message text, which can change.
- Show all errors the API returns, not just the first.
- Use error boundaries for unexpected rendering failures only; they do not
  catch errors from event handlers or asynchronous code.

## Boundaries

- Keep business decisions on the backend and only present their results: a
  second implementation will diverge and contradict the first.
  Client-side validation is for quick feedback, never the authority.
- Validate API responses at runtime where they enter the app; TypeScript types
  are erased and prove nothing about received data.
- Keep wire types in the API layer and map them to view models when the two
  differ, so contract changes do not spread through components.
- Keep library-specific types inside the module that wraps the library when
  they would otherwise spread across features.

## Components, state, and effects

- Keep components focused on rendering; move logic into pure functions or hooks.
- Derive values during render instead of copying them into state, because
  copies drift out of sync.
- Use effects only to synchronize with external systems, and clean up
  subscriptions, timers, and requests.
- Cancel or ignore superseded requests, so a slow old response cannot overwrite
  newer data.

## Sensitive data in the browser

- Keep personal data and tokens out of URLs, logs, analytics, and error reports:
  these are copied to places we do not control. Persist them in browser storage
  only as a deliberate, agreed decision.
- Render external and LLM-generated content as text. If markup is required,
  sanitize it first.
- Make the time zone explicit when showing or entering times: an implicit
  conversion silently changes their meaning.

## Accessibility

- Prefer semantic HTML, keep every action usable from the keyboard, and never
  convey warnings by color alone.
