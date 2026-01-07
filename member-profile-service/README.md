# Member Profile Service

Exposes REST API, reads from Postgres, uses Redis for caching, and reacts to PolicyUpdated events for cache invalidation.

## API Endpoints

- `GET /api/members/{memberName}` - Get member profile by name (cached)
- `GET /api/members/policy/{policyNumber}` - Get member profile by policy number (cached)
- `GET /api/members` - Get all member profiles

## Running

```bash
mvn spring-boot:run
```

Service runs on port 8083.
