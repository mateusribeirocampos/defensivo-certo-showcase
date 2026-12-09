# Domain Taxonomy Reclassification

Related decision: [Domain Taxonomy Over Source Data](../../docs/domain-taxonomy-over-source-data.md).

The official external registry classifies a pest target's biological group
inconsistently. A measured scan of the catalog found real, concrete
mistakes: nematode genera filed under "disease," mite and tick genera
filed under "insect," plus a handful of mollusks and other non-insects
also filed under "insect."

This enum is the platform's own reclassification table, keyed by
scientific genus (not common name, since common names don't reliably
signal biological group). It takes precedence over the source's own
classification field specifically because the source is sometimes
confidently wrong, and unmapped genera fall through safely to the source's
original value rather than being silently dropped.

Numbers and genus lists in the comments come directly from a real
measurement against the production catalog, not from memory, which is why
they're this specific.
