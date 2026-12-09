# Domain Taxonomy Over Source Data

The official external registry classifies a pest target into one of two
categories within a single resource type ("insect" or "disease"), plus a
separate category for weeds. Measuring the actual data showed that a
meaningful share of records, roughly 5%, are misfiled at the source:
nematodes filed as "disease," and mites filed as "insect." That's not
cosmetic. Someone searching for a miticide doesn't think "insect," and
nematode management doesn't resemble disease management at all.

The platform classifies the target by biological group instead (insect,
mite, nematode, disease, or weed), not by the source's categories, and not
by habit (soil pest vs. above-ground pest, which was considered and
rejected). Habit cuts across biological group: a soil-dwelling insect and
a soil-dwelling nematode would both be "soil pest," so the same organism
could land in two categories at once. Once a category stops being a clean
partition, "how many categories exist" no longer has a stable answer, and
any future category-based navigation or URL scheme becomes ambiguous.
Biological group, by contrast, partitions cleanly: every target has
exactly one category.

The platform now asserts something the source data doesn't assert, and
maintains its own reclassification table on top of the vendor's
categories. That's a real divergence from the source, justified because
the claim is agronomically verifiable rather than invented, but it has to
stay visible on the page, never silent. The table also needs an explicit
mechanism to flag any new, unmapped target from the source, instead of
quietly falling back to the source's own label.

It's a case of refusing to just pass through an external vendor's data
model when that model is measurably wrong for the platform's own users,
and building the fix into the domain layer instead of papering over it in
the UI.
