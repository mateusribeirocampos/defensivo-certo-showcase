# Defensivo Certo: Showcase

**[🇧🇷 Versão em português](./README.pt-BR.md)**

> This is a curated showcase of Defensivo Certo, a Brazilian platform for
> looking up registered agricultural pesticides against official government
> data, built by me. The production monorepo is private for security
> reasons, so this repo exists to share architecture, decisions, and
> selected code with recruiters and hiring teams. The product is live at
> [defensivocerto.com.br](https://defensivocerto.com.br).

## What Defensivo Certo does

Defensivo Certo lets Brazilian farmers, agronomists, and professionals look
up which pesticides are registered for a given crop/pest combination, backed
by the government's official AGROFIT registry. Data is normalized, kept
fresh via a weekly sync, and served through SEO-friendly public pages plus
an authenticated area with search history and favorites.

## Stack

- **Backend:** Java 21, Spring Boot 4, modular monolith
- **Frontend:** Next.js (App Router) with SSR/ISR, TypeScript
- **Data:** PostgreSQL (Flyway-versioned), persisted as the source of
  internal identity, not just a TTL cache
- **External integration:** government AGROFIT registry, consumed only
  through a backend-owned client (frontend never touches it directly)
- **Practice:** TDD-first, structural-clone and cohesion metrics measured
  from compiled bytecode in CI

## How it's built

The project follows Spec-Driven Development: every feature starts as a
written spec and acceptance criteria before any code. Implementation is
carried out by specialized AI agents, each one scoped to a single role
(architecture, security review, testing, domain modeling, and so on)
instead of one general-purpose agent doing everything. The developer
reviews, directs, and owns every decision; the agents are tools applied
with a defined scope, not an autonomous author.

See [`ARCHITECTURE.md`](./ARCHITECTURE.md) for the one-page overview with a
flow diagram.

## Architecture decisions

See [`docs/`](./docs/README.md) for sanitized ADRs covering the modular
monolith, authorization design, data-identity strategy, domain modeling,
and AI-assistant safety design.

## Code samples

See [`code-samples/`](./code-samples) for selected, self-contained excerpts
illustrating patterns used in the real codebase, not copy-pasted wholesale,
adapted to stand alone without the full project context.

## What's intentionally not here

Infrastructure topology, exact admin/ops endpoints and their auth mechanism,
deployment provider details, open security to-do items, and anything that
would help map the attack surface of a system running in production.
