# Relational Data: PostgreSQL + Flyway

PostgreSQL is the primary relational store, with Flyway managing schema
versioning. The platform needed to persist users, plans, subscriptions,
refresh tokens, favorites, history, and eventually audit data, all
relational by nature, with real referential integrity between users and
their own data.

Two rules came with that: no manual schema changes in production, ever,
and every schema change is a versioned migration, full stop. Integration
tests also prefer a real PostgreSQL instance (via Testcontainers) over an
in-memory substitute, so the tests exercise the same database engine that
runs in production.

Migrations take ongoing upkeep, but the alternative, schema drift between
environments, or production quietly diverging from what's in source
control, is a far more expensive problem to debug later.
