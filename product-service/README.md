# Product Service

Product catalog microservice for the Kubernetes Microservices Platform.

## Responsibilities
- CRUD operations for products
- Stock reservation endpoint used by Order Service
- Exposes health/readiness/liveness via Spring Boot Actuator

## Tech Stack
Spring Boot 3, Java 21, Spring Data JPA, PostgreSQL, Maven, Docker

## Endpoints

| Method | Path                              | Description           |
|--------|------------------------------------|------------------------|
| GET    | /api/v1/products                   | List all products      |
| GET    | /api/v1/products/{id}              | Get product by ID      |
| POST   | /api/v1/products                   | Create a product       |
| PUT    | /api/v1/products/{id}              | Update a product       |
| DELETE | /api/v1/products/{id}              | Delete a product       |
| POST   | /api/v1/products/{id}/reserve      | Reserve stock for order |
| GET    | /actuator/health                    | Health check            |

## Environment Variables

| Variable      | Default     |
|---------------|-------------|
| DB_HOST       | localhost   |
| DB_PORT       | 5432        |
| DB_NAME       | productdb   |
| DB_USERNAME   | postgres    |
| DB_PASSWORD   | postgres    |

## Run Locally
```bash
mvn spring-boot:run
```

## Build Docker Image
```bash
docker build -t product-service:1.0.0 .
docker run -p 8082:8082 product-service:1.0.0
```
