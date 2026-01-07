# Pricing Rules Service

Consumes PolicyUpdated events, applies config-driven pricing logic, and writes results to Postgres.

## API Endpoints

- `GET /api/pricing/policy/{policyNumber}` - Get pricing result by policy number
- `GET /api/pricing` - Get all pricing results

## Running

```bash
mvn spring-boot:run
```

Service runs on port 8082.
