# Backend Stack: Java + Spring Boot

The backend is Java 21 with Spring Boot, later upgraded to Spring Boot 4.x
while staying on Java 21. It needed to be robust enough for
authentication, authorization, validation, external integration, and
observability, with strong testing support built in. Spring's own
ecosystem (Web, Validation, Data JPA, Security, Cache, Actuator) covered
all of that without stitching together separate libraries by hand.

That comes with more boilerplate and a steeper initial configuration curve
than a leaner stack would have, but it paid off in maturity and
first-class security support from day one.

The framework version was revisited once, cleanly, as a narrow amendment:
moving from Spring Boot 3.x to 4.x without touching the original reasoning
for choosing Java and Spring Boot in the first place. Minor and patch
upgrades follow the normal flow; a future major-version change would need
its own decision and a full test pass, the same way this one did.
