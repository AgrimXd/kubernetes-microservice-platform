# API Gateway

Edge gateway built on Spring Cloud Gateway. Single entry point for all client traffic into the platform.

## Responsibilities
- Path-based routing to User, Product, Order, and Notification services
- Centralized CORS handling
- Request/response logging filter with latency tracking
- Health/metrics exposure for Prometheus scraping

## Tech Stack
Spring Boot 3, Spring Cloud Gateway, Java 21, Maven, Docker

## Routes

| Path                          | Routed To             |
|--------------------------------|--------------------------|
| /api/v1/users/**               | user-service              |
| /api/v1/products/**            | product-service           |
| /api/v1/orders/**              | order-service              |
| /api/v1/notifications/**       | notification-service        |

## Environment Variables

| Variable                  | Default                          |
|----------------------------|-----------------------------------|
| USER_SERVICE_URL           | http://user-service:8081           |
| PRODUCT_SERVICE_URL        | http://product-service:8082        |
| ORDER_SERVICE_URL          | http://order-service:8083          |
| NOTIFICATION_SERVICE_URL   | http://notification-service:8084   |

## Run Locally
```bash
mvn spring-boot:run
```

## Build Docker Image
```bash
docker build -t api-gateway:1.0.0 .
docker run -p 8080:8080 api-gateway:1.0.0
```
