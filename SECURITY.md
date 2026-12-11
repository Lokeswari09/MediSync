# Security policy

MediSync is a prototype for hospital administration. It is **not** certified for
clinical use and must not store real patient data.

## Reporting a vulnerability

Please do not open a public issue for security problems. Report them privately
to the repository owner through GitHub's security advisory feature:

<https://github.com/Lokeswari09/MediSync/security/advisories/new>

Include:

- the affected endpoint or component,
- reproduction steps,
- the impact you believe it has,
- any suggested mitigation.

Expect an initial response within a few days. This is a volunteer-run project,
so timelines are best-effort.

## Supported versions

Only the `main` branch receives fixes. There are no long-lived release branches.

## Built-in security posture

- HTTP Basic authentication with a single in-memory admin user for local use.
- Admin password length is validated at startup (minimum 12 characters).
- All `/api/**` routes require authentication; only health endpoints are public.
- CORS origins are restricted through `medisync.cors.allowed-origins`.
- Request bodies are validated with Jakarta Bean Validation.
- The `prod` profile disables schema auto-updates and hides exception details.

## Known limitations

- No per-user accounts, roles or JWT tokens yet.
- No audit trail for record changes.
- No rate limiting or account lockout.
- HTTP Basic credentials must be protected by HTTPS in any shared environment.

Do not deploy this project to a public network without adding HTTPS, proper user
management, rate limiting and a privacy review.
