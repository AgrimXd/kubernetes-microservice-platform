# User Service

User management microservice for the Kubernetes Microservices Platform.

## Responsibilities
- CRUD operations for users
- Email uniqueness validation
- Exposes health/readiness/liveness via Spring Boot Actuator

## Tech Stack
Spring Boot 3, Java 21, Spring Data JPA, PostgreSQL, Maven, Docker

## Endpoints

| Method | Path                   | Description       |
|--------|-------------------------|--------------------|
| GET    | /api/v1/users           | List all users     |
| GET    | /api/v1/users/{id}      | Get user by ID     |
| POST   | /api/v1/users           | Create a user      |
| PUT    | /api/v1/users/{id}      | Update a user      |
| DELETE | /api/v1/users/{id}      | Delete a user       |
| GET    | /actuator/health         | Health check        |

## Environment Variables

| Variable      | Default     |
|---------------|-------------|
| DB_HOST       | localhost   |
| DB_PORT       | 5432        |
| DB_NAME       | userdb      |
| DB_USERNAME   | postgres    |
| DB_PASSWORD   | postgres    |

## Run Locally
```bash
mvn spring-boot:run
```

## Build Docker Image
```bash
docker build -t user-service:1.0.0 .
docker run -p 8081:8081 user-service:1.0.0
```
