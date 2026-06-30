# Notification Service

Lightweight notification dispatch microservice, called by Order Service after a confirmed order.

## Responsibilities
- Accepts notification requests (userId + message)
- Logs/dispatches notifications (stubbed in-memory store, ready to be swapped for SES/SNS/Twilio)
- Exposes health via Spring Boot Actuator

## Tech Stack
Spring Boot 3, Java 21, Maven, Docker

## Endpoints

| Method | Path                   | Description           |
|--------|-------------------------|-------------------------|
| POST   | /api/v1/notifications    | Send a notification      |
| GET    | /api/v1/notifications    | List sent notifications  |
| GET    | /actuator/health          | Health check               |

## Run Locally
```bash
mvn spring-boot:run
```

## Build Docker Image
```bash
docker build -t notification-service:1.0.0 .
docker run -p 8084:8084 notification-service:1.0.0
```
