# Order Service

Order orchestration microservice. Coordinates User Service and Product Service to fulfill orders, and triggers Notification Service.

## Responsibilities
- Validates the requesting user via User Service
- Reserves stock via Product Service
- Persists order with status (PENDING / CONFIRMED / FAILED / CANCELLED)
- Triggers a notification on successful confirmation (non-blocking)

## Tech Stack
Spring Boot 3, Java 21, Spring Data JPA, PostgreSQL, RestTemplate, Maven, Docker

## Endpoints

| Method | Path                        | Description          |
|--------|------------------------------|------------------------|
| GET    | /api/v1/orders                | List all orders        |
| GET    | /api/v1/orders/{id}           | Get order by ID        |
| POST   | /api/v1/orders                | Create an order         |
| POST   | /api/v1/orders/{id}/cancel    | Cancel an order          |
| GET    | /actuator/health                | Health check              |

## Environment Variables

| Variable                  | Default                          |
|----------------------------|-----------------------------------|
| DB_HOST                    | localhost                         |
| DB_PORT                    | 5432                               |
| DB_NAME                    | orderdb                            |
| DB_USERNAME                | postgres                           |
| DB_PASSWORD                | postgres                           |
| USER_SERVICE_URL           | http://user-service:8081           |
| PRODUCT_SERVICE_URL        | http://product-service:8082        |
| NOTIFICATION_SERVICE_URL   | http://notification-service:8084   |

## Run Locally
```bash
mvn spring-boot:run
```

## Build Docker Image
```bash
docker build -t order-service:1.0.0 .
docker run -p 8083:8083 order-service:1.0.0
```
