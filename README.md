# FirstClub Membership Program

Spring Boot in-memory LLD implementation for a tiered membership program.

## Features

- Membership plans: Monthly, Quarterly, Yearly
- Membership tiers: Silver, Gold, Platinum
- Config-driven plan and tier setup
- Tier benefits: free delivery, discount, exclusive deals, priority support
- Subscribe to a plan and tier
- Upgrade or downgrade membership tier
- Cancel subscription
- Track current membership and expiry
- Eligibility strategies based on:
  - Monthly order count
  - Monthly order value
  - User cohort
- Global exception handling
- DTO validation
- Per-user locking for concurrency safety
- Lombok `@Builder` for clean object creation

## Patterns Used

- Strategy Pattern for tier eligibility rules
- Repository Pattern for data access abstraction
- Builder Pattern using Lombok
- Configuration-based object setup
- Per-user locking for concurrency control

## Run

```bash
mvn spring-boot:run
```

Application starts on:

```text
http://localhost:8080
```

## APIs

### Create user

```bash
curl -X POST http://localhost:8080/v1/users \
-H "Content-Type: application/json" \
-d '{
  "name": "Aman",
  "email": "aman@test.com",
  "cohort": "VIP"
}'
```

### Get plans

```bash
curl http://localhost:8080/v1/membership/plans
```

### Get tiers

```bash
curl http://localhost:8080/v1/membership/tiers
```

### Add order

```bash
curl -X POST http://localhost:8080/v1/users/{userId}/orders \
-H "Content-Type: application/json" \
-d '{
  "amount": 20000
}'
```

### Get eligible tiers

```bash
curl http://localhost:8080/v1/users/{userId}/membership/eligible-tiers
```

### Subscribe

```bash
curl -X POST http://localhost:8080/v1/users/{userId}/membership/subscribe \
-H "Content-Type: application/json" \
-d '{
  "planType": "YEARLY",
  "tierName": "PLATINUM"
}'
```

### Change tier

```bash
curl -X PATCH http://localhost:8080/v1/users/{userId}/membership/tier \
-H "Content-Type: application/json" \
-d '{
  "tierName": "GOLD"
}'
```

### Get current membership

```bash
curl http://localhost:8080/v1/users/{userId}/membership
```

### Cancel membership

```bash
curl -X DELETE http://localhost:8080/v1/users/{userId}/membership
```
