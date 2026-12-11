# Architecture

MediSync is a small two-tier application: a Spring Boot REST API and a React
single-page client.

## Repository layout

```
backend/    Spring Boot 3.4 application (Java 17)
frontend/   React 18 + Vite client
database/   MySQL bootstrap script
```

## Backend

The backend is organised by feature. Each module follows the same shape:

| Layer | Responsibility |
| --- | --- |
| Entity | JPA mapping, column constraints and Bean Validation |
| Repository | Spring Data JPA access, derived queries and aggregate queries |
| Service | Business rules, reference checks, transactional boundaries |
| Controller | HTTP mapping, request validation and status codes |

Shared infrastructure:

- `BaseEntity` supplies `createdAt`, `updatedAt` and an optimistic-lock
  `version` column.
- `GlobalExceptionHandler` converts validation, deserialization and domain
  exceptions into the `ApiError` envelope.
- `PageRequests` and `PageResponse` provide safe, whitelisted pagination.
- `RequestIdFilter` accepts or generates `X-Request-Id` and puts it in the MDC.

### Domain modules

| Module | Key rules |
| --- | --- |
| Patients | Unique, case-insensitive email; normalised phone/blood group |
| Doctors | Unique, case-insensitive email |
| Appointments | Patient/doctor must exist; no double booking; no new past slots |
| Invoices | Patient must exist; payment and void transitions guarded |
| Lab orders | Patient must exist; completion requires a result |
| Medicines | Non-negative stock; signed stock adjustments |
| Beds | Unique ward/bed number pair; occupancy summary |
| Prescriptions | Patient and doctor references; active/completed states |

### Persistence

Hibernate creates or validates the schema depending on the profile. MySQL is
used in normal development, H2 in tests. Enum values are persisted as strings so
the JSON contract and the database stay readable and stable.

### Security

A single in-memory admin user is configured from `ADMIN_PASSWORD`. HTTP Basic
protects everything except `/api/health`, `/actuator/health` and build info.
CORS origins are configurable per environment.

## Frontend

The client is a Vite-built React application:

- `src/api.js` — authenticated fetch wrapper and row filtering helpers.
- `src/modules.js` — declarative module and form-field definitions.
- `src/components/` — login, dashboard, records, tables and shared UI.
- `src/style.css` — the complete visual design (no CSS framework).

The dashboard calls a single aggregate endpoint instead of one request per
module. Record screens are generated from `modules.js`, so adding a field is a
data change rather than a new component.

## Request flow

```
Browser -> Vite dev server -> Spring Boot /api/** -> Security -> Controller
        -> Service -> Repository -> MySQL/H2
```

Responses use either a plain JSON array, a single resource, or the paginated
envelope:

```json
{
  "content": [],
  "page": 0,
  "size": 20,
  "totalElements": 0,
  "totalPages": 0,
  "first": true,
  "last": true
}
```

## Testing strategy

- Unit tests for service rules with Mockito.
- `@SpringBootTest` + MockMvc integration tests for HTTP contracts.
- H2-backed tests for schema constraints and repositories.
- Node's built-in test runner for dependency-free frontend helpers.

## Known gaps

- Single shared admin account, no role model.
- Schema evolution relies on Hibernate; production should adopt Flyway or
  Liquibase before `ddl-auto=validate` is enforced.
- No background jobs, notifications or audit log.
