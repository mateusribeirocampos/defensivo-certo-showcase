# Decoupled Frontend with SSR/ISR

The frontend is fully decoupled from the backend: it consumes only the
platform's own internal API, built in Next.js with SSR and ISR for public
pages. Organic acquisition depends on pages that are actually indexable,
for products, crops, pests, active ingredients, and especially crop-by-pest
intersections, which are the platform's main bet for programmatic SEO.
Public pages use SSR/ISR with revalidation aligned to the daily data sync;
authenticated areas consume the same internal API.

Keeping the frontend a separate deployable means the frontend-backend
contracts cost real coordination to keep stable. In return, the product
gets independent UX evolution, a clean authentication and authorization
boundary, and public contracts that stay cacheable and SEO-friendly
without ever depending on the external registry's own shape or
availability.

One thing it deliberately doesn't do: not every crop-and-pest combination
gets pre-built at deploy time. Pages are materialized on demand instead,
so the build stays bounded no matter how many combinations the registry
eventually contains.
