# Request Rate Limiter

Related decision: [Layered Rate Limiting](../../docs/layered-rate-limiting.md).

A fixed-window rate limiter, with the window and limit decided by each
caller, not baked into this class. It complements a separate exponential
backoff guard used for credential abuse (login, registration): that one
should punish persistence; this one needs a hard, constant ceiling for
high-frequency legitimate use (autocomplete search, session refresh),
where exponential growth would punish an ordinary user typing or browsing
in several tabs.

Two details worth noting: the counter uses `ConcurrentMap.compute` so the
check-and-increment is atomic (without it, two threads hitting the same
key at once could both read "under limit" before either writes back,
defeating the limit under real concurrency). The backing cache also has a
hard maximum key count, because a naive unbounded map would let an
attacker grow memory forever just by generating new keys (for example, by
cycling through source IPs that never repeat).
