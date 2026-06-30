# API Documentation

All requests go through the API Gateway at `http://<gateway-host>:8080` (or `http://platform.local` via Ingress).

## User Service — `/api/v1/users`

| Method | Path | Body | Response |
|--------|------|------|----------|
| GET | `/api/v1/users` | — | `200` array of users |
| GET | `/api/v1/users/{id}` | — | `200` user / `404` |
| POST | `/api/v1/users` | `{"name":"string","email":"string"}` | `201` created user |
| PUT | `/api/v1/users/{id}` | `{"name":"string","email":"string"}` | `200` updated user |
| DELETE | `/api/v1/users/{id}` | — | `204` |

## Product Service — `/api/v1/products`

| Method | Path | Body | Response |
|--------|------|------|----------|
| GET | `/api/v1/products` | — | `200` array of products |
| GET | `/api/v1/products/{id}` | — | `200` product / `404` |
| POST | `/api/v1/products` | `{"name":"string","price":number,"stock":number}` | `201` created product |
| PUT | `/api/v1/products/{id}` | `{"name":"string","price":number,"stock":number}` | `200` updated product |
| DELETE | `/api/v1/products/{id}` | — | `204` |
| POST | `/api/v1/products/{id}/reserve` | `{"quantity":number}` | `200` / `409` if insufficient stock |

## Order Service — `/api/v1/orders`

| Method | Path | Body | Response |
|--------|------|------|----------|
| GET | `/api/v1/orders` | — | `200` array of orders |
| GET | `/api/v1/orders/{id}` | — | `200` order / `404` |
| POST | `/api/v1/orders` | `{"userId":number,"productId":number,"quantity":number}` | `201` order (status PENDING/CONFIRMED/FAILED) |
| POST | `/api/v1/orders/{id}/cancel` | — | `200` |

## Notification Service — `/api/v1/notifications`

| Method | Path | Body | Response |
|--------|------|------|----------|
| POST | `/api/v1/notifications` | `{"userId":number,"message":"string"}` | `201` notification |
| GET | `/api/v1/notifications` | — | `200` array of notifications |

## Health & Metrics (every service)

| Path | Description |
|------|-------------|
| `/actuator/health` | Overall health |
| `/actuator/health/readiness` | Readiness probe target |
| `/actuator/health/liveness` | Liveness probe target |
| `/actuator/prometheus` | Prometheus scrape endpoint |

## Example: Full order flow

```bash
# 1. Create a user
curl -X POST http://localhost:8080/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Agrim Sharma","email":"agrim@example.com"}'

# 2. Create a product
curl -X POST http://localhost:8080/api/v1/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Mechanical Keyboard","price":4999.00,"stock":50}'

# 3. Place an order
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"productId":1,"quantity":2}'

# 4. Check notifications were dispatched
curl http://localhost:8080/api/v1/notifications
```

## Error Response Format

All services return a consistent error shape:

```json
{
  "timestamp": "2026-06-30T10:15:30Z",
  "status": 404,
  "error": "Not Found",
  "messages": ["User not found with id: 5"],
  "path": "uri=/api/v1/users/5"
}
```
