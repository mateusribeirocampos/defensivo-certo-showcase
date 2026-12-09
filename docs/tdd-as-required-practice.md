# TDD as a Required Practice

Every relevant feature starts with a failing test. Not as an aspiration,
as a project rule. The project needed to sustain security rules, access
control, external integration, and continuous evolution without quality
decaying release over release, and that bar is hard to hold by discipline
alone across a long timeline. It needed to be a rule, not a reminder.

A few things followed from that: unit tests for pure rules and services,
integration tests for web, persistence, and security, external API
failure scenarios tested rather than assumed away, and every bug fix
producing a regression test.

The cost is real: higher upfront effort per story, and a constant need for
discipline. The project's own review rule for this is explicit, too: if
tests start feeling frivolous, the fix is to revisit the layering and
responsibilities, not to drop the practice.
