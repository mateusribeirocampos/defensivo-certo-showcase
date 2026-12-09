# External Integration Through an Owned Client

The frontend never talks to the external government registry directly.
Every access goes through a client owned by the backend. Letting the
frontend couple to an external API directly would leak the vendor's
authentication details, its error shapes, and its contract changes
straight into the UI layer, with nowhere to intercept any of it.

A few rules came out of that: never expose the external API's credentials
to the frontend, handle timeout, retry, and error translation in one
place, encapsulate token acquisition and renewal inside the client, and
keep external DTOs separate from internal ones, so a vendor contract
change can't silently reshape the platform's own data model.

That held up in practice. The external contract never leaks to the
frontend: public pages serve the platform's own typed records, documented
through its own API spec, never the vendor's raw payload. Timeouts,
retries, and errors are translated at the boundary, and external DTOs
stay separate from internal ones.

The same boundary discipline shows up again in
[the AI assistant design](./anchored-ai-assistant-design.md): an external,
less trustworthy source of data or output never gets to shape the
platform's own contracts directly.
