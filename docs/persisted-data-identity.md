# From TTL Cache to Persisted Data Identity

The original design was a local, time-to-live cache in front of the
external registry, for data that tends to stay stable and gets reused a
lot (crops, active ingredients, classifications).

That fell apart in practice. A TTL cache can't give stable URLs,
favorites, or history. If the external registry renames a resource or
goes temporarily unavailable, anything built on top of an expired cache
entry breaks or disappears, and search pages end up depending on IO
against a vendor the platform doesn't control.

So the platform persists a full copy of the external registry's resources
in PostgreSQL instead. Each item gets a stable internal identifier and a
natural key per resource type. A weekly sync updates the payload without
ever changing that internal identifier. Product detail pages are
materialized and revalidated by controlled background jobs, and public
search and content pages only ever read the local, persisted copy. A
caching layer like Redis was deliberately left out at this stage; adding
one would need a measured bottleneck that PostgreSQL alone can't absorb,
not just a hunch that it might help.

Internal URLs and references no longer depend on the vendor's naming. If
the external source goes down temporarily, previously synced data keeps
serving normally. What actually matters now, operationally, is the weekly
sync process, its reconciliation logic, and how observable its freshness
is, since that's the entire guarantee the system makes to its users.

In practice, the sync reconciles removed or renamed upstream resources
without ever changing the stable internal identifier, no public request
performs an uncontrolled call to the external registry, and freshness is
observable rather than assumed.
