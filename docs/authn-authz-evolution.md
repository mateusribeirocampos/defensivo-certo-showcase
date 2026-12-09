# Authentication & Authorization Evolution

The original design used email/password authentication with a short-lived
JWT and a rotating refresh token, with role-based access control built on
three roles that mixed two different concerns: an administrative role, and
two tiers meant to represent a commercial plan (free vs. premium).

That mixing was the problem. "Is this user an admin" and "what plan did
this user pay for" lived in the same role enum, so promoting someone to
admin could never cleanly separate from their commercial plan, and vice
versa, even though those two things change for completely independent
reasons.

Authorization was split into three independent axes instead of one role
list: role (ordinary user or admin), plan/entitlement (commercial access
to features), and professional verification (authorization for
domain-restricted actions). Authentication accepts email/password and
federated login. Sessions use a short-lived access JWT plus an opaque,
rotating refresh token in `httpOnly` cookies, with CSRF protection
enabled.

The result: promoting an administrator no longer changes a user's plan or
professional verification status, and buying a plan never grants
administrative power. Any sensitive gate in the system now has to name
explicitly which of the three axes it's actually checking, which makes
the wrong kind of authorization check much harder to write by accident.
