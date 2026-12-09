# Layered Rate Limiting

Rate limiting applies by IP and by authenticated user, with specific rules
for the endpoints most exposed to abuse: login, registration, token
refresh, password reset, search, and any premium endpoint with higher
computational cost. The application exposes all of these, and each one can
be targeted for brute force or plain resource exhaustion.

Rate limiting always risks false positives for legitimate users under
unusual-but-valid traffic, and limits need calibration per environment and
usage profile. The project treats it as one layer, not a substitute for
edge protection like a reverse proxy, CDN, or WAF.

In practice, exponential backoff is applied per identity on sensitive
flows, with an atomic, concurrency-safe counter backing the fixed-window
limits on other endpoints, returning a standard rate-limit response with a
retry hint. The client identity used for IP-based limits is only trusted
after being resolved through a validated chain of trusted proxies,
specifically so a spoofed header can't be used to dodge the limit. The
concurrency safety of that counter was proven under a real
concurrent-load test, not just assumed.
