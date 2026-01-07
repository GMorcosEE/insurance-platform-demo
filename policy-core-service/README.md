# Policy Core Service

Owns the Policy domain, persists data in Postgres, and publishes PolicyUpdated events to Kafka.

## API Endpoints

- `POST /api/policies` - Create a new policy
- `PUT /api/policies/{id}` - Update an existing policy
- `GET /api/policies/{id}` - Get policy by ID
- `GET /api/policies/number/{policyNumber}` - Get policy by policy number
- `GET /api/policies` - Get all policies

## Running

```bash
mvn spring-boot:run
```

Service runs on port 8081.
