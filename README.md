# Insurance Platform - Multi-Service Demo

Enterprise-realistic platform demonstrating multi-service development in a single ephemeral environment.

## Architecture

This platform demonstrates an event-driven microservices architecture with three Spring Boot services communicating via REST APIs and Kafka events.

### Event Flow

```
1. Client creates/updates policy via REST API
   ↓
2. policy-core-service persists to PostgreSQL
   ↓
3. policy-core-service publishes PolicyUpdated event to Kafka
   ↓
4. pricing-rules-service consumes event → calculates premium → stores in PostgreSQL
   ↓
5. member-profile-service consumes event → updates profile → invalidates Redis cache
```

### Data Flow

**Write Path:**
- Client → policy-core-service REST API → PostgreSQL (policies table)
- policy-core-service → Kafka (policy-updates topic)
- Kafka → pricing-rules-service → PostgreSQL (pricing_results table)
- Kafka → member-profile-service → PostgreSQL (member_profiles table)

**Read Path:**
- Client → pricing-rules-service REST API → PostgreSQL (pricing_results table)
- Client → member-profile-service REST API → Redis cache (if hit) → PostgreSQL (if miss)

### Technology Stack

**Application Services:**
- **Spring Boot 3.2.1** - Application framework
- **Spring Data JPA** - Database access with Hibernate
- **Spring Kafka** - Kafka integration with consumer/producer support
- **Spring Cache** - Redis caching abstraction (member-profile-service)
- **Java 21** - Runtime environment

**Infrastructure:**
- **PostgreSQL 16** - Relational database for persistent storage
- **Redis 7** - In-memory cache for member profiles
- **Redpanda** - Kafka-compatible event streaming platform
- **Maven** - Build and dependency management

### Service Responsibilities

#### 1. policy-core-service (port 8091)

**Domain:** Policy management and lifecycle

**Responsibilities:**
- Create and update insurance policies
- Persist policy data to PostgreSQL
- Publish PolicyUpdated events when policies change
- Provide REST API for policy CRUD operations

**Key Components:**
- `PolicyController` - REST endpoints for policy operations
- `PolicyService` - Business logic for policy management
- `PolicyRepository` - JPA repository for database access
- `PolicyEventPublisher` - Kafka producer for publishing events

**Database Schema:**
- `policies` table: id, policy_number, member_name, coverage_type, coverage_amount, status, created_at, updated_at

#### 2. pricing-rules-service (port 8092)

**Domain:** Premium calculation and pricing rules

**Responsibilities:**
- Consume PolicyUpdated events from Kafka
- Apply configurable pricing multipliers based on coverage type
- Calculate and store premium amounts
- Provide REST API to query pricing results

**Key Components:**
- `PolicyEventListener` - Kafka consumer for policy events
- `PricingService` - Premium calculation logic with configurable rules
- `PricingController` - REST endpoints for pricing queries
- `PricingResultRepository` - JPA repository for pricing data

**Pricing Rules (configurable in application.yml):**
- Basic coverage: 1.0x multiplier
- Premium coverage: 1.5x multiplier
- Comprehensive coverage: 2.0x multiplier

**Database Schema:**
- `pricing_results` table: id, policy_id, policy_number, coverage_type, coverage_amount, calculated_premium, multiplier, calculated_at

#### 3. member-profile-service (port 8093)

**Domain:** Member profile management and caching

**Responsibilities:**
- Consume PolicyUpdated events from Kafka
- Maintain member profile information
- Cache member data in Redis for fast retrieval
- Invalidate cache when profiles are updated
- Provide REST API for member profile queries

**Key Components:**
- `PolicyEventListener` - Kafka consumer for policy events
- `MemberProfileService` - Profile management with caching logic
- `MemberProfileController` - REST endpoints for profile queries
- `MemberProfileRepository` - JPA repository for profile data

**Caching Strategy:**
- Cache key: member name or policy number
- Cache invalidation: On every profile update via Kafka event
- Cache miss: Falls back to PostgreSQL query

**Database Schema:**
- `member_profiles` table: id, member_name, policy_number, coverage_type, coverage_amount, policy_status, last_updated

### Infrastructure

All infrastructure runs automatically via Gitpod automations:

- **PostgreSQL** (port 5432) - Shared database for all services
- **Redis** (port 6379) - Caching layer for member-profile-service
- **Redpanda** (port 9092) - Kafka-compatible event broker for inter-service communication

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
curl -X POST http://localhost:8091/api/policies \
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
curl http://localhost:8092/api/pricing/policy/POL-12345
```

### Check Member Profile

```bash
curl http://localhost:8093/api/members/Jane%20Smith
```

### Verify Cache Behavior

First request (cache miss - check service logs):
```bash
curl http://localhost:8093/api/members/Jane%20Smith
```

Second request (cache hit - no database query):
```bash
curl http://localhost:8093/api/members/Jane%20Smith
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
├── .ona/
│   └── automations.yaml    # Infrastructure service definitions
├── policy-core-service/    # Policy domain service
├── pricing-rules-service/  # Pricing calculation service
├── member-profile-service/ # Member profile API service
├── validate-flow.sh        # End-to-end validation script
└── README.md              # This file
```
