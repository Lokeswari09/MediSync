# MediSync

Hospital administration prototype built with React, Spring Boot and MySQL. Use
synthetic records only: the project is not certified for clinical use and must
not store real patient data.

## Features

- Patient, doctor, appointment, invoice, laboratory, pharmacy, prescription and
  bed modules.
- Create, read and update flows with Bean Validation and structured errors.
- Paged listing, server-side search and whitelisted sorting.
- Appointment double-booking and past-slot protection.
- Inventory alerts (low stock, expiring and expired batches) plus atomic stock
  changes.
- Invoice payment and summary endpoints; laboratory completion workflow.
- Dashboard aggregate, bed occupancy, staffing and workload summaries.
- CSV exports, OpenAPI/Swagger documentation and patient clinical history.
- HTTP Basic authentication, request IDs, response-time headers, health probes
  and a hardened `prod` profile.

## Requirements

- Java 17+
- Maven 3.9+
- Node.js 20+ and npm 10+
- MySQL 8 (tests use in-memory H2 and need no database)

## Setup

1. Create the schema by running `database/setup.sql` in MySQL Workbench.
2. Start the backend:

```powershell
cd backend
$env:DB_USER="root"
$env:DB_PASSWORD="your-mysql-password"
$env:ADMIN_PASSWORD="choose-a-strong-local-password"
mvn spring-boot:run
```

`ADMIN_PASSWORD` must be at least 12 characters. The API listens on
`http://localhost:8080`.

3. Start the frontend:

```powershell
cd frontend
npm install
npm run dev
```

Open the Vite URL (normally `http://localhost:5173`) and sign in with the admin
password. Add patients and doctors before appointments; linked records use the
IDs shown in each table.

## Configuration

| Variable | Default | Purpose |
| --- | --- | --- |
| `DB_URL` | `jdbc:mysql://localhost:3306/medisync` | JDBC URL |
| `DB_USER` | `root` | Database user |
| `DB_PASSWORD` | empty | Database password |
| `ADMIN_PASSWORD` | none (required) | Admin password, min 12 characters |
| `CORS_ALLOWED_ORIGINS` | local Vite origins | Comma-separated allowed origins |

Use `SPRING_PROFILES_ACTIVE=prod` for deployments. That profile validates the
schema instead of updating it, hides exception details and enables graceful
shutdown.

## Tests

```powershell
cd backend
mvn -B test

cd ../frontend
npm test
```

The backend suite covers service rules, HTTP contracts, schema constraints,
security and actuator health using H2. The frontend suite uses Node's built-in
test runner.

## Documentation

- [API reference](docs/API.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Contributing](CONTRIBUTING.md)
- [Security policy](SECURITY.md)

## Limitations

- Single in-memory admin account; no per-user roles or JWT.
- No record deletion, audit trail, notifications or background jobs.
- Hibernate manages the schema; adopt Flyway/Liquibase before production.
- No real payments, prescriptions dispensing or clinical decision support.

The starter is intentionally small. Before any shared deployment add HTTPS,
proper user management, rate limiting and a privacy review.
