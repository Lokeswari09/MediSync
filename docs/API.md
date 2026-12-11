# API reference

All routes are served by the Spring Boot backend, normally at
`http://localhost:8080`. Every `/api/**` route except `/api/health` requires HTTP
Basic authentication. The local development user is `admin` with the password
set in `ADMIN_PASSWORD`.

```powershell
$pair = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes("admin:your-password"))
Invoke-RestMethod http://localhost:8080/api/patients -Headers @{Authorization="Basic $pair"}
```

## Error format

Validation and domain errors use a single envelope:

```json
{
  "timestamp": "2026-01-01T10:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/patients",
  "requestId": "6f3c1a0e-4c4f-4f4c-9a0b-1d2e3f4a5b6c",
  "fieldErrors": {
    "email": "must be a well-formed email address"
  }
}
```

| Status | Meaning |
| --- | --- |
| 400 | Invalid payload, parameter or domain input |
| 401 | Missing or wrong credentials |
| 404 | Record does not exist |
| 409 | Conflict (duplicate email, double booking, invalid state change) |

## Pagination

List endpoints that support paging accept `page` (zero-based), `size` (1-100),
`sort` (whitelisted property) and `direction` (`asc`/`desc`). They return:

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

## Session and health

| Method | Path | Description |
| --- | --- | --- |
| GET | `/api/session` | Current username |
| GET | `/api/health` | Public liveness payload with version and uptime |
| GET | `/actuator/health` | Actuator health (details hidden) |
| GET | `/api/dashboard/summary` | Record counts for every module |

## Patients

| Method | Path | Description |
| --- | --- | --- |
| GET | `/api/patients` | All patients, newest first |
| GET | `/api/patients/page` | Paginated patients |
| GET | `/api/patients/search?q=` | Search name, email or phone |
| GET | `/api/patients/{id}` | One patient |
| POST | `/api/patients` | Create |
| PUT | `/api/patients/{id}` | Update |

Email is unique and case-insensitive. A duplicate returns `409`.

```json
{"name":"Asha Rao","email":"asha@example.com","phone":"555-0100","bloodGroup":"O+"}
```

## Doctors

Same shape as patients, with `specialty` instead of `bloodGroup`. Search covers
name, specialty and email. Email is unique.

## Appointments

| Method | Path | Description |
| --- | --- | --- |
| GET | `/api/appointments` | All appointments |
| GET | `/api/appointments/page` | Paginated appointments |
| GET | `/api/appointments/on-date?date=YYYY-MM-DD` | One day's schedule |
| GET | `/api/appointments/by-status?status=SCHEDULED` | Filter by status |
| GET | `/api/appointments/{id}` | One appointment |
| POST | `/api/appointments` | Create |
| PUT | `/api/appointments/{id}` | Update |
| POST | `/api/appointments/{id}/cancel` | Cancel an active appointment |

Statuses: `SCHEDULED`, `COMPLETED`, `CANCELLED`. New `SCHEDULED` appointments
cannot be in the past, and neither a doctor nor a patient may be double-booked
at the same timestamp (`409`). Completed appointments cannot be cancelled.

```json
{"patientId":1,"doctorId":2,"scheduledAt":"2026-07-01T10:30:00","status":"SCHEDULED","reason":"Follow-up"}
```

## Invoices

| Method | Path | Description |
| --- | --- | --- |
| GET | `/api/invoices` | All invoices |
| GET | `/api/invoices/page` | Paginated invoices |
| GET | `/api/invoices/summary` | Paid/unpaid totals and counts |
| GET | `/api/invoices/{id}` | One invoice |
| POST | `/api/invoices` | Create |
| PUT | `/api/invoices/{id}` | Update |
| POST | `/api/invoices/{id}/pay` | Mark as paid |

Statuses: `UNPAID`, `PAID`, `VOID`. Paying a paid invoice is idempotent; void
invoices return `409`.

## Laboratory orders

| Method | Path | Description |
| --- | --- | --- |
| GET | `/api/lab-orders` | All orders |
| GET | `/api/lab-orders/page` | Paginated orders |
| GET | `/api/lab-orders/summary` | Pending/completed workload |
| GET | `/api/lab-orders/{id}` | One order |
| POST | `/api/lab-orders` | Create |
| PUT | `/api/lab-orders/{id}` | Update |
| PATCH | `/api/lab-orders/{id}/complete` | Record result and complete |

Statuses: `PENDING`, `COMPLETED`. Completing an already completed order returns
`409`.

```json
{"patientId":1,"testName":"Complete blood count","status":"PENDING"}
```

## Medicines

| Method | Path | Description |
| --- | --- | --- |
| GET | `/api/medicines` | All medicines |
| GET | `/api/medicines/page` | Paginated medicines |
| GET | `/api/medicines/search?q=` | Search by name |
| GET | `/api/medicines/low-stock?threshold=10` | Stock at or below threshold |
| GET | `/api/medicines/expiring?days=30` | Expiring within 1-365 days |
| GET | `/api/medicines/{id}` | One medicine |
| POST | `/api/medicines` | Create |
| PUT | `/api/medicines/{id}` | Update |
| PATCH | `/api/medicines/{id}/stock` | Apply a signed stock delta |

```json
{"name":"Amoxicillin","batch":"B-77","quantity":40,"expiryDate":"2027-03-31","unitPrice":0.35}
```

Stock adjustments reject zero deltas and any change that would make quantity
negative.

## Beds

| Method | Path | Description |
| --- | --- | --- |
| GET | `/api/beds` | All beds |
| GET | `/api/beds/page` | Paginated beds |
| GET | `/api/beds/summary` | Capacity, available, occupied and occupancy rate |
| GET | `/api/beds/{id}` | One bed |
| POST | `/api/beds` | Create |
| PUT | `/api/beds/{id}` | Update |

The `ward` + `bedNumber` pair is unique. Statuses: `AVAILABLE`, `OCCUPIED`,
`MAINTENANCE`.
