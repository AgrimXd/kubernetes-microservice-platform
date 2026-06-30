# Architecture Diagrams

## System Architecture

```mermaid
graph TD
    Client[Client / Browser] --> Ingress[NGINX Ingress Controller]
    Ingress --> Gateway[API Gateway<br/>Spring Cloud Gateway :8080]

    Gateway --> UserSvc[User Service :8081]
    Gateway --> ProductSvc[Product Service :8082]
    Gateway --> OrderSvc[Order Service :8083]
    Gateway --> NotifSvc[Notification Service :8084]

    OrderSvc -->|validate user| UserSvc
    OrderSvc -->|reserve stock| ProductSvc
    OrderSvc -->|notify on success| NotifSvc

    UserSvc --> DB[(PostgreSQL<br/>userdb)]
    ProductSvc --> DB2[(PostgreSQL<br/>productdb)]
    OrderSvc --> DB3[(PostgreSQL<br/>orderdb)]

    subgraph Observability
        Prom[Prometheus]
        Graf[Grafana]
    end

    UserSvc -.metrics.-> Prom
    ProductSvc -.metrics.-> Prom
    OrderSvc -.metrics.-> Prom
    NotifSvc -.metrics.-> Prom
    Gateway -.metrics.-> Prom
    Prom --> Graf
```

## Order Creation Sequence

```mermaid
sequenceDiagram
    participant C as Client
    participant G as API Gateway
    participant O as Order Service
    participant U as User Service
    participant P as Product Service
    participant N as Notification Service

    C->>G: POST /api/v1/orders
    G->>O: forward request
    O->>U: GET /api/v1/users/{userId}
    U-->>O: 200 OK (user exists)
    O->>P: POST /api/v1/products/{productId}/reserve
    P-->>O: 200 OK (stock reserved)
    O->>O: persist order (status=CONFIRMED)
    O-->>G: 201 Created
    G-->>C: 201 Created
    O--)N: POST /api/v1/notifications (async, fire-and-forget)
```

## CI/CD Pipeline

```mermaid
flowchart LR
    A[Push to main] --> B[Build & Test all services]
    B --> C[Build Docker images]
    C --> D[Push to Docker Hub]
    D --> E[kubectl apply manifests]
    E --> F[Rolling update via kubectl set image]
    F --> G[Wait for rollout status]
    G -->|success| H[Deployment complete]
    G -->|failure| I[Pipeline fails, rollback manually or via kubectl rollout undo]
```

## Kubernetes Resource Topology

```mermaid
graph TD
    NS[Namespace: microservices-platform]
    NS --> CM[ConfigMap: platform-config]
    NS --> SEC[Secret: platform-secrets]
    NS --> PV[PersistentVolume + PVC]
    NS --> DEP1[Deployment: api-gateway x2]
    NS --> DEP2[Deployment: user-service x2]
    NS --> DEP3[Deployment: product-service x2]
    NS --> DEP4[Deployment: order-service x2]
    NS --> DEP5[Deployment: notification-service x2]
    NS --> DEP6[Deployment: postgres x1]
    DEP1 --> HPA1[HPA: 2-6 replicas, CPU 70% / Mem 80%]
    DEP2 --> HPA2[HPA: 2-6 replicas]
    DEP3 --> HPA3[HPA: 2-6 replicas]
    DEP4 --> HPA4[HPA: 2-6 replicas]
    DEP5 --> HPA5[HPA: 2-6 replicas]
    NS --> ING[Ingress: platform-ingress]
    NS --> NP[NetworkPolicies: default-deny + explicit allow]
```
