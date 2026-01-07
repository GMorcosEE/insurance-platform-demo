# Insurance Platform - Multi-Service Demo

Enterprise-realistic platform demonstrating multi-service development in a single ephemeral environment.

## Architecture

Three Spring Boot microservices communicating via REST and Kafka:

1. **policy-core-service** (port 8081)
   - Owns Policy domain
   - Persists to Postgres
   - Publishes PolicyUpdated events to Kafka

2. **pricing-rules-service** (port 8082)
   - Consumes PolicyUpdated events
   - Applies config-driven pricing rules
   - Writes pricing results to Postgres

3. **member-profile-service** (port 8083)
   - REST API for member profiles
   - Redis caching with automatic invalidation
   - Consumes PolicyUpdated events

## Infrastructure

All infrastructure runs automatically via automations:

- **PostgreSQL** (port 5432) - Shared database
- **Redis** (port 6379) - Caching layer
- **Redpanda** (port 9092) - Kafka-compatible event broker

## Quick Start

### 1. Start Infrastructure Services

Infrastructure services start automatically via automations. Check status:

```bash
gitpod automations service list
```

If services aren't running, start them:

```bash
gitpod automations service start postgres
gitpod automations service start redis
gitpod automations service start redpanda
```

Wait for services to be ready (check logs if needed):

```bash
gitpod automations service logs postgres
```

### 2. Start Application Services

Open three terminals and start each service:

**Terminal 1 - Policy Core Service:**
```bash
cd policy-core-service
mvn spring-boot:run
```

**Terminal 2 - Pricing Rules Service:**
```bash
cd pricing-rules-service
mvn spring-boot:run
```

**Terminal 3 - Member Profile Service:**
```bash
cd member-profile-service
mvn spring-boot:run
```

Wait for all services to start (look for "Started *Application" in logs).

### 3. Run End-to-End Validation

```bash
./validate-flow.sh
```

This script:
1. Creates a policy via policy-core-service
2. Verifies persistence in Postgres
3. Confirms PolicyUpdated event was published
4. Validates pricing-rules-service consumed event and calculated premium
5. Confirms member-profile-service updated profile
6. Tests Redis cache behavior and invalidation
7. Updates policy and verifies full flow again

## Manual Testing

### Create a Policy

```bash
curl -X POST http://localhost:8081/api/policies \
  -H "Content-Type: application/json" \
  -d '{
    "policyNumber": "POL-12345",
    "memberName": "Jane Smith",
    "coverageType": "comprehensive",
    "coverageAmount": 200000.0,
    "status": "active"
  }'
```

### Check Pricing Result

```bash
curl http://localhost:8082/api/pricing/policy/POL-12345
```

### Check Member Profile

```bash
curl http://localhost:8083/api/members/Jane%20Smith
```

### Verify Cache Behavior

First request (cache miss - check service logs):
```bash
curl http://localhost:8083/api/members/Jane%20Smith
```

Second request (cache hit - no database query):
```bash
curl http://localhost:8083/api/members/Jane%20Smith
```

## Database Access

Connect to Postgres:

```bash
psql -h localhost -U healthinsure -d healthinsure
# Password: healthinsure
```

Useful queries:

```sql
-- View all policies
SELECT * FROM policies;

-- View pricing results
SELECT * FROM pricing_results;

-- View member profiles
SELECT * FROM member_profiles;
```

## Event Monitoring

Check Kafka topics (requires rpk CLI or Redpanda console):

```bash
docker exec -it redpanda rpk topic list
docker exec -it redpanda rpk topic consume policy-updates
```

## Development Workflow

### Making Cross-Service Changes

1. Modify event schema in policy-core-service
2. Update corresponding event classes in pricing-rules-service and member-profile-service
3. Rebuild and restart affected services
4. Run validation script to verify integration

### Adding New Pricing Rules

Edit `pricing-rules-service/src/main/resources/application.yml`:

```yaml
pricing:
  rules:
    basic-multiplier: 1.0
    premium-multiplier: 1.5
    comprehensive-multiplier: 2.0
    new-tier-multiplier: 2.5
```

Update `PricingService.java` to handle new coverage type.

## Troubleshooting

### Services won't start

Check infrastructure is running:
```bash
gitpod automations service list
docker ps
```

### Kafka events not flowing

Check Redpanda is accessible:
```bash
docker logs redpanda
```

Verify topic exists:
```bash
docker exec -it redpanda rpk topic list
```

### Database connection errors

Verify Postgres is running:
```bash
docker ps | grep postgres
psql -h localhost -U healthinsure -d healthinsure -c "SELECT 1"
```

### Cache not working

Check Redis:
```bash
docker ps | grep redis
docker exec -it redis redis-cli PING
```

## Success Criteria

✅ Developer productive within minutes  
✅ All services run together without manual setup  
✅ Cross-repo changes easy to make and verify  
✅ Reproducible environment without drift  

## Repository Structure

```
.
├── .devcontainer/          # Dev container configuration
│   ├── devcontainer.json   # Container settings, ports, extensions
│   └── Dockerfile          # Java 21, Maven, tools
├── .gitpod/
│   └── automations.yaml    # Infrastructure service definitions
├── policy-core-service/    # Policy domain service
├── pricing-rules-service/  # Pricing calculation service
├── member-profile-service/ # Member profile API service
├── validate-flow.sh        # End-to-end validation script
└── README.md              # This file
```

## Next Steps for PoV

1. Add authentication/authorization demonstration
2. Implement distributed tracing (OpenTelemetry)
3. Add service mesh (Istio/Linkerd) example
4. Demonstrate blue-green deployments
5. Add monitoring/observability stack
