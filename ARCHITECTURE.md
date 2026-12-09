# Architecture: Executive Summary

One-page overview. For the reasoning behind each decision, see
[`docs/`](./docs/README.md).

## What it is

Defensivo Certo normalizes Brazil's official pesticide registry (AGROFIT)
into a fast, searchable, SEO-friendly public product, plus an authenticated
area with history, favorites, and an AI assistant anchored to a single
record (never free-form chat). Solo-built, frontend live, backend
pre-launch.

## Stack

| Layer | Choice |
|---|---|
| Backend | Java 21, Spring Boot 4, modular monolith |
| Frontend | Next.js (App Router), SSR/ISR, TypeScript |
| Database | PostgreSQL, Flyway-versioned schema |
| External data | Government AGROFIT registry (official pesticide data) |
| AI assistant | LLM behind a provider-agnostic client, anchored to one record at a time |

## High-level flow

```
Browser
  └── Frontend (Next.js, SSR/ISR): public pages + authenticated area
        └── Backend API (Spring Boot, modular monolith)
              ├── PostgreSQL, the source of truth, including a persisted,
              │   stable copy of the external registry (not just a cache)
              ├── Daily sync job: pulls from AGROFIT, reconciles by key,
              │   never changes a record's internal identity
              └── AI assistant, only on an authenticated record page,
                    context built server-side, never by the client
```

**Hard boundary:** the external registry is only ever touched by the
backend's own client. The frontend and the AI prompt both work from the
platform's own normalized data, never the vendor's raw payload.

## Three decisions worth a closer look

Rather than passing through the source registry's categories as-is, the
platform measured them, found about 5% of records were miscategorized,
and built its own defensible taxonomy on top. See
[docs](./docs/README.md).

Data identity is persisted, not cached: a stable internal ID per record
survives the source renaming or removing things, so URLs and bookmarks
don't break when the upstream registry changes.

The AI assistant is anchored by design, not just prompted to behave well.
Regulatory numbers (dosage, pre-harvest interval) are refused before the
model ever sees the question, by a deterministic rule, not by hoping the
model declines. See [docs](./docs/README.md).

## What's deliberately not here

Admin/operational endpoint design, exact auth mechanisms for internal
tooling, deployment provider details, and pre-launch security to-do items.
See the main [README](./README.md#whats-intentionally-not-here).
