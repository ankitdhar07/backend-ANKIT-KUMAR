# Albert Heijn Delivery Service Backend

Spring Boot service implementing the assignment requirements: create deliveries, send invoices via mock API, and show yesterday's delivery summary.

## How to run

### With Docker (recommended)
```bash
docker-compose up --build
```

The stack includes:
- **API**: http://localhost:8080
- **Mock API**: http://localhost:8000 (WireMock with `/v1/invoices` endpoint)
- **Database**: PostgreSQL on port 5432
- **Prometheus**: http://localhost:9090 (metrics)
- **Grafana**: http://localhost:3000 (dashboards, admin/admin)
- **pgAdmin**: http://localhost:5050 (database UI, admin@example.com/admin)

### Local (without Docker)
```bash
docker run -d --name postgres \
  -e POSTGRES_DB=deliverydb \
  -e POSTGRES_USER=delivery_user \
  -e POSTGRES_PASSWORD=delivery_pass \
  -p 5432:5432 postgres:16.11-alpine3.23

./mvnw flyway:migrate \
  -Dflyway.url=jdbc:postgresql://localhost:5432/deliverydb \
  -Dflyway.user=delivery_user \
  -Dflyway.password=delivery_pass

./mvnw spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=local"
```

## API

### POST `/deliveries`
- `status`: `IN_PROGRESS` (requires `finishedAt` null) or `DELIVERED` (requires `finishedAt` present).
- Example request:
```json
{
  "vehicleId": "AHV-589",
  "address": "Example street 15A",
  "startedAt": "2023-10-09T12:45:34.678Z",
  "status": "IN_PROGRESS"
}
```
- Example response:
```json
{
  "id": "69201507-0ae4-4c56-ac2d-75fbe27efad8",
  "vehicleId": "AHV-589",
  "address": "Example street 15A",
  "startedAt": "2023-10-09T12:45:34.678Z",
  "finishedAt": null,
  "status": "IN_PROGRESS"
}
```

### POST `/deliveries/invoice`
- Sends invoices via the mock API endpoint `POST http://localhost:8000/v1/invoices`.
- Handles missing deliveries gracefully (skips them, returns successful ones).
- Example request:
```json
{ "deliveryIds": ["7167fc04-0625-49fc-98a9-8785a4a32b60"] }
```
- Example response:
```json
[
  { "deliveryId": "7167fc04-0625-49fc-98a9-8785a4a32b60", "invoiceId": "e891827f-487f-4884-a8c3-77316212b81b" }
]
```

### GET `/deliveries/business-summary`
- Yesterday only (Europe/Amsterdam).
- If fewer than two deliveries were started yesterday, `averageMinutesBetweenDeliveryStart` is null.
- Example response:
```json
{ "deliveries": 3, "averageMinutesBetweenDeliveryStart": 240 }
```

## Storage
- PostgreSQL with Flyway migration `V1__create_deliveries_table.sql`.
- JPA/Hibernate with UUID primary keys.

## Tests
```bash
./mvnw clean test -DskipITs
```
All 12 tests pass (4 controller tests, 8 service tests).

## Technical details
- Java 21 with virtual threads enabled
- Spring Boot 4.0, Spring Data JPA, PostgreSQL 16
- MapStruct for DTO mapping, Lombok for entities
- Resilience4j (retry + circuit breaker on external calls)
- OpenAPI/Swagger docs at http://localhost:8080/swagger-ui.html
- Health check at http://localhost:8080/actuator/health

## To-do and considerations
- Invoice endpoint uses best-effort processing: skips missing deliveries, returns successful invoices.
- Business summary calculates yesterday's data in Europe/Amsterdam timezone.
- Average minutes between delivery starts is null when fewer than 2 deliveries exist.
- Auth/rate limiting not implemented; add if required for production.
- Observability stack (Prometheus + Grafana) included for monitoring.
- Integration tests with Testcontainers would improve coverage.
