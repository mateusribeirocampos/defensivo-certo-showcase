# Code Samples

Self-contained excerpts adapted from the real Defensivo Certo backend, not
copy-pasted wholesale. Each folder has its own short README with context
and a link to the related [architecture decision](../docs/README.md).

1. [`domain-taxonomy-reclassification/`](./domain-taxonomy-reclassification)
   (verbatim from the real codebase): correcting a measured data-quality
   problem in an external registry instead of passing it through.
2. [`request-rate-limiter/`](./request-rate-limiter) (verbatim from the
   real codebase): a bounded, atomic, in-memory fixed-window rate limiter.
3. [`trusted-proxy-ip-resolution/`](./trusted-proxy-ip-resolution)
   (rewritten for this showcase, generic names and no real infrastructure
   details): the algorithm and reasoning behind safely resolving a
   client's real IP behind proxies, without trusting a spoofable header.
