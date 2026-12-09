# Modular Monolith

The project adopted a modular monolith, not microservices, as its starting
architecture. It was early: the product needed auth, authorization,
monetization, external integration, and incremental TDD-driven evolution,
and introducing microservices before any of that complexity was earned
would have raised the cost of operations, testing, deploys, and
observability for no real benefit yet.

In practice that means a single deployable artifact and a single database,
with code organized into first-level packages by business capability
(auth, user, search, admin, and so on) instead of by generic technical
layer.

This only works with real discipline. Without clear internal boundaries, a
modular monolith turns into a big ball of mud just as easily as any other
architecture does. How that boundary enforcement actually works is covered
in [Internal Module Boundaries](./internal-module-boundaries.md).

The plan is to revisit this if clear organizational bottlenecks show up
between modules, if a module needs a genuinely different operational
profile, or if the product needs isolated scaling or independent teams.
None of that existed yet when the decision was made, and solving for it
early would have meant solving a problem the product didn't have.
