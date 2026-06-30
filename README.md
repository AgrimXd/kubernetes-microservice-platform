# Production-Grade Kubernetes Microservices Deployment Platform

A polyglot-ready, production-style microservices platform demonstrating end-to-end DevOps practice: service decomposition, containerization, orchestration, CI/CD, observability, and security hardening.

## Architecture

```
                        ┌─────────────────┐
                        │   NGINX Ingress  │
                        └────────┬─────────┘
                                 │
                        ┌────────▼─────────┐
                        │   API Gateway     │  (Spring Cloud Gateway)
                        └───┬───┬───┬───┬───┘
              ┌─────────────┘   │   │   └─────────────┐
              ▼                 ▼   ▼                  ▼
      ┌───────────────┐ ┌──────────────┐ ┌──────────────┐ ┌────────────────────┐
      │ User Service   │ │ Product Svc   │ │ Order Service │ │ Notification Service│
      └───────┬───────┘ └──────┬───────┘ └──────┬───────┘ └──────────┬──────────┘
              │                │                 │                     │
              ▼                ▼                 ▼                     │
        ┌─────────────────────────────────┐                            │
        │           PostgreSQL              │◄───────────────────────--┘
        └─────────────────────────────────┘
```

Order Service orchestrates calls to User Service (validate buyer) and Product Service (reserve stock), then fires a non-blocking call to Notification Service on success. See `docs/architecture-diagram.md` for the full Mermaid version.

## Services

| Service               | Port | Responsibility                              |
|------------------------|------|-----------------------------------------------|
| api-gateway            | 8080 | Single entry point, routing, CORS, logging     |
| user-service            | 8081 | User CRUD                                       |
| product-service         | 8082 | Product catalog + stock reservation              |
| order-service            | 8083 | Order orchestration across services               |
| notification-service     | 8084 | Notification dispatch                              |

## Tech Stack

Spring Boot 3 / Java 21 / Maven, PostgreSQL, Docker (multi-stage builds), Kubernetes (Deployments, Services, Ingress, HPA, ConfigMaps, Secrets, NetworkPolicies, PV/PVC), NGINX Ingress Controller, Prometheus + Grafana, GitHub Actions, Amazon EKS-ready.

## Repository Layout

```
kubernetes-microservices-platform/
├── api-gateway/
├── user-service/
├── product-service/
├── order-service/
├── notification-service/
├── k8s/
│   ├── namespace/
│   ├── deployments/
│   ├── services/
│   ├── configmaps/
│   ├── secrets/
│   ├── ingress/
│   ├── autoscaling/
│   ├── storage/
│   ├── network-policies/
│   └── monitoring/
├── postgres-init/
├── .github/workflows/ci-cd.yaml
├── docker-compose.yml
└── docs/
```

## Run Locally (Docker Compose)

```bash
docker compose up --build
```

Then hit everything through the gateway, e.g.:
```bash
curl -X POST http://localhost:8080/api/v1/users -H "Content-Type: application/json" \
  -d '{"name":"Agrim","email":"agrim@example.com"}'
```

## Deploy to Kubernetes

See `docs/deployment-guide.md` for the full step-by-step (EKS cluster creation, image push, manifest apply, ingress controller install, monitoring install).

## CI/CD

`.github/workflows/ci-cd.yaml` builds and tests every service on every push/PR, then (on `main`) builds & pushes Docker images, deploys to Kubernetes via `kubectl`, and waits for rollout — failing the pipeline if any rollout doesn't succeed.

Required GitHub repo secrets:
- `DOCKERHUB_USERNAME`
- `DOCKERHUB_TOKEN`
- `KUBE_CONFIG_DATA` (base64-encoded kubeconfig)

## Monitoring

```bash
helm repo add prometheus-community https://prometheus-community.github.io/helm-charts
helm install prometheus prometheus-community/kube-prometheus-stack \
  -n monitoring --create-namespace -f k8s/monitoring/prometheus-values.yaml

helm repo add grafana https://grafana.github.io/helm-charts
helm install grafana grafana/grafana -n monitoring -f k8s/monitoring/grafana-values.yaml
```

## Security Decisions

- Non-root containers (dedicated `spring` user in every Dockerfile)
- Multi-stage Docker builds (build image discarded, slim JRE Alpine runtime)
- Kubernetes Secrets for credentials, never baked into images
- Default-deny NetworkPolicy with explicit allow rules per traffic path
- Least-privilege service-to-service communication (only Order Service can call User/Product directly besides the Gateway)

## Documentation

- `docs/architecture-diagram.md` — Mermaid diagrams
- `docs/deployment-guide.md` — Step-by-step deployment to EKS
- `docs/api-documentation.md` — Full REST API reference
- `docs/interview-questions.md` — Likely interview questions + answers based on this project
- `docs/resume-bullets.md` — Resume bullet points and LinkedIn/GitHub descriptions
