# Anchored AI Assistant Design

The product adds an authenticated AI assistant, anchored to a single
record the user is already viewing (a product, pest, crop, or active
ingredient), and explicitly not a free-form, multi-turn chat. That scope
was chosen on purpose: multi-turn chat increases both the injection
surface and the cost, and dilutes the anchoring that's the strongest
containment the design has.

There's a hard domain constraint behind that choice. The external registry
doesn't expose dosage or pre-harvest interval data in the structured data
the model receives, so any question about dosage, asked to a model with no
dosage data in its context, could only be answered by inventing a number.

Regulatory questions (dosage, pre-harvest interval, tank mixing, "which
product should I use") get refused before the model ever sees the
question, by a deterministic backend rule, not by hoping the model
declines. The user is pointed to the official label document and to a
licensed professional instead. Numbers that do exist in an official
document the platform has on file are still shown, with their source and
a link; what's off-limits is specifically the model generating a number,
not the platform ever displaying one that has a verifiable source.

The full response pipeline runs: input length and normalization, then
access and quota check, then deterministic classification of regulatory
requests (refused here if applicable), then a server-built context, then
the model call, then output validation (closed schema, size limit, only
references to IDs that were actually in the context), then rendering as
plain text, never raw HTML or Markdown that could be reinterpreted as
markup.

A few other constraints were deliberate. The frontend never sends context
to the model; it sends a record ID and the question, and the server alone
decides what enters the prompt, on the principle of never trusting the
frontend. A failed or slow model call degrades to the page's existing
deterministic content and doesn't consume the user's quota. The prompt
carries only the question and the record's public data, never personal
identifiers, account details, or search history, matching the same
privacy rule applied to other channels in the product. Questions and
answers aren't logged; only token counts, latency, and outcome are, for
cost and reliability tracking.

This design isn't claimed to be jailbreak-proof, and that's worth saying
plainly. What it limits the blast radius to is a generic answer from a
cheap model. What it specifically prevents is leaking another user's data,
or producing a regulatory recommendation framed as authoritative, and
that second guarantee is carried by the deterministic rule, not by the
model's own judgment.
