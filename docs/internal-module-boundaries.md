# Internal Module Boundaries

Package-by-feature, layered architecture, and ports-and-adapters each solve
a different problem. Applying one of them uniformly to every package
either creates artificial abstractions where a simple CRUD would do, or
ignores real boundaries and lets hidden cycles and N+1 query patterns
creep in across modules.

The project uses a hybrid set of rules instead of one blanket pattern.
Modules talk to each other only through a module's own public services
and DTOs. Entities and repositories never cross a package boundary. Simple
CRUD can use a plain controller/service/repository chain. External
integrations go through ports and adapters. References between modules in
the shared database can, and should, use real foreign keys. Java package
dependencies stay acyclic, always pointing toward more fundamental
capabilities, never circular.

That hybrid means the architecture ends up modular by business capability,
layered in the ordinary HTTP/persistence flow, and hexagonal specifically
at external boundaries. It keeps a future extraction of any single module
into its own service possible, without paying the operational cost of
microservices upfront for capabilities that don't need it yet.

Module boundaries were audited and hardened after a real reorganization
that touched dozens of files in one module. Foreign-key semantics between
modules are explicit and deliberate rather than incidental: data that must
disappear with its owner uses a cascading foreign key, while data that
references an external, unreliable resource deliberately has no foreign
key at all, so an orphaned reference is simply omitted from a read instead
of breaking it.
