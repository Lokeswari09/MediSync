# Contributing to MediSync

Thanks for helping improve MediSync. This project is a hospital administration
prototype and must only ever be used with synthetic data.

## Local setup

Prerequisites:

- Java 17+
- Maven 3.9+
- Node.js 20+ and npm 10+
- MySQL 8 (or H2 for tests, which run automatically)

Create the MySQL schema with `database/setup.sql`, then export the required
environment variables before starting the backend:

```powershell
cd backend
$env:DB_USER="root"
$env:DB_PASSWORD="your-mysql-password"
$env:ADMIN_PASSWORD="choose-a-strong-local-password"
mvn spring-boot:run
```

The admin password must be at least 12 characters; the application refuses to
start with a weaker value.

Start the frontend in a second terminal:

```powershell
cd frontend
npm install
npm run dev
```

## Running the tests

```powershell
cd backend
mvn -B test

cd ../frontend
npm test
```

Backend tests use an in-memory H2 database and the `test` Spring profile. No
external services are required.

## Making a change

1. Create a short-lived branch: `feat/...`, `fix/...`, `docs/...` or `chore/...`.
2. Keep commits focused and use the imperative mood, for example
   `feat: reject duplicate patient emails`.
3. Add or update tests for behaviour changes.
4. Run both test suites.
5. Open a pull request and describe the change, the verification steps and any
   follow-up work.

## Code style

- Java: 4-space indentation, constructor injection, business logic in services.
- React: function components, hooks, no class components.
- Keep controllers thin: HTTP mapping and validation only.
- Prefer Spring Data derived queries over hand-written JPQL where practical.
- Never log patient data, passwords or full request bodies.

## Data and privacy

Never commit real patient information, credentials or production database
dumps. Use the synthetic records created through the API or the SQL seed in
`database/`.
