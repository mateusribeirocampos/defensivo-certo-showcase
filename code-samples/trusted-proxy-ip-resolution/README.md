# Trusted Proxy IP Resolution

Related decision: [Layered Rate Limiting](../../docs/layered-rate-limiting.md).

**Rewritten for this showcase: generic class, package, and header names,
no real deployment topology or real incident history.** The algorithm and
the reasoning are real.

The problem: a rate limiter keyed by "client IP" is only as good as its IP
resolution. The `X-Forwarded-For` header is attacker-controlled; any client
can send it with any value they like. Trusting it blindly means an
attacker can simply forge the header and pick their own rate-limit bucket.

The fix has two layers:

1. **Chain peeling from a trusted anchor.** The immediate TCP peer
   (`getRemoteAddr()`) must itself be a configured, trusted proxy, or the
   whole header is ignored and the raw peer address is used instead. If
   the peer is trusted, the forwarded-for chain is walked from right to
   left, peeling off entries that are *also* trusted proxies (multi-hop),
   until the first untrusted entry is found. That's treated as the real
   client, but only if it's actually a well-formed IP address; a malformed
   or forged value falls back to the trusted peer address instead of
   becoming the rate-limit key.

2. **A second, authenticated path for a gateway that sits in front of
   everything else** (e.g. a BFF that already resolved the real client IP
   itself, in a topology where the untrusted-entry heuristic above can't
   reach it because of how many hops exist). Rather than trusting an
   address range (which is shared, multi-tenant infrastructure and would
   let any other tenant of that same platform forge the chain too), this
   gateway proves its identity with a shared secret compared in constant
   time, and only then is its asserted client IP accepted. Three
   independent fail-safes here: an unset secret disables this path
   entirely, a secret mismatch is treated as "not the gateway," and the
   asserted value still has to be a syntactically valid IP.
