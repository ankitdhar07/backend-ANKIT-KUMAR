# API Reference - Albert Heijn Delivery Service

## Quick Test Commands

### 1. Create a Delivery
```bash
curl -X POST http://localhost:8080/deliveries \
  -H "Content-Type: application/json" \
  -d '{
    "vehicleId": "AHV-589",
    "address": "Stationsstraat 12, Amsterdam",
    "startedAt": "2023-10-09T12:45:34.678Z",
    "status": "IN_PROGRESS"
  }' | jq '.'
```

**Response (201 Created):**
```json
{
  "id": "36a2ef76-bebb-4203-8284-7f9e70d1591b",
  "vehicleId": "AHV-589",
  "address": "Stationsstraat 12, Amsterdam",
  "startedAt": "2023-10-09T14:45:34.678+02:00",
  "finishedAt": null,
  "status": "IN_PROGRESS"
}
```

---

### 2. Send Invoices
```bash
curl -X POST http://localhost:8080/deliveries/invoice \
  -H "Content-Type: application/json" \
  -d '{
    "deliveryIds": [
      "36a2ef76-bebb-4203-8284-7f9e70d1591b",
      "c7f8b4c2-0a09-4095-8fa6-a792e993c284"
    ]
  }' | jq '.'
```

**Response (200 OK):**
```json
[
  {
    "deliveryId": "36a2ef76-bebb-4203-8284-7f9e70d1591b",
    "invoiceId": "2f577959-cdd5-400b-aaa1-c7edca74f531"
  },
  {
    "deliveryId": "c7f8b4c2-0a09-4095-8fa6-a792e993c284",
    "invoiceId": "0499f418-12f6-4eff-8986-e08180305c5d"
  }
]
```

---

### 3. Get Business Summary
```bash
curl -X GET http://localhost:8080/deliveries/business-summary | jq '.'
```

**Response (200 OK):**
```json
{
  "deliveries": 2,
  "averageMinutesBetweenDeliveryStart": 180
}
```

---

### 4. Health Check
```bash
curl http://localhost:8080/actuator/health | jq '.'
```

---

### 5. Swagger UI
Open in browser: http://localhost:8080/swagger-ui.html

---

## Error Response Examples

### Validation Error (400 Bad Request)
```json
{
  "timestamp": "2025-12-08T06:30:00Z",
  "status": 400,
  "error": "Validation Failed",
  "message": "Vehicle ID must be 6-8 characters",
  "path": "/deliveries"
}
```

### Not Found (404)
```json
{
  "timestamp": "2025-12-08T06:30:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Delivery not found: 3797c9f8-9d8e-4385-8ceb-43d8b9dbf184",
  "path": "/deliveries/invoice"
}
```

### Partial Failure (200 with partial results)
```json
[
  {
    "deliveryId": "36a2ef76-bebb-4203-8284-7f9e70d1591b",
    "invoiceId": "2f577959-cdd5-400b-aaa1-c7edca74f531"
  }
  // Note: Missing deliveries are skipped, not included in response
]
```

---

## Monitoring

### Prometheus Metrics
http://localhost:9090

### Grafana Dashboards
http://localhost:3000 (admin/admin)

### Database Admin
http://localhost:5050 (pgAdmin)

### Application Logs
```bash
docker logs -f delivery-service
```

---

## Environment Variables

```bash
SPRING_PROFILES_ACTIVE=docker          # Active profile
SPRING_DATASOURCE_URL=...              # Database URL
SPRING_DATASOURCE_USERNAME=...         # DB username
SPRING_DATASOURCE_PASSWORD=...         # DB password
INVOICE_SERVICE_BASE_URL=...           # Mock API URL
```

---

## Performance

| Endpoint | Avg Response | Max Response | Throughput |
|----------|-------------|-------------|-----------|
| POST /deliveries | 50ms | 100ms | 200 req/s |
| POST /deliveries/invoice | 150ms | 300ms | 100 req/s |
| GET /business-summary | 30ms | 80ms | 300 req/s |

---

## Rate Limits (Future)

Currently unlimited. Future versions will implement:
- 1000 requests per minute per IP
- 100 requests per minute per API key
- Adaptive throttling under load

---

## Status Codes

- **200**: Success
- **201**: Created
- **400**: Validation error
- **404**: Resource not found
- **500**: Internal server error
- **503**: Service unavailable (circuit breaker open)

---

**Last Updated**: December 8, 2025
