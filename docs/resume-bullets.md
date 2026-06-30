# Resume & Profile Copy

## Resume Bullet Points (Projects section)

**Production-Grade Kubernetes Microservices Platform** | Spring Boot, Docker, Kubernetes, AWS EKS, GitHub Actions
- Designed and deployed a 5-service microservices platform (API Gateway, User, Product, Order, Notification) using Spring Boot 3 and Java 21, with the Order Service orchestrating synchronous calls across 3 downstream services
- Containerized all services with multi-stage Docker builds, reducing final image size by running on Alpine-based JRE runtimes with non-root users
- Authored 25+ Kubernetes manifests (Deployments, Services, Ingress, HPA, ConfigMaps, Secrets, NetworkPolicies, PV/PVC) implementing default-deny network policies and least-privilege service-to-service communication
- Built a GitHub Actions CI/CD pipeline with a build matrix across 5 services that runs Maven tests, builds and pushes Docker images, and performs rolling Kubernetes deployments with automated rollout verification
- Configured Horizontal Pod Autoscaling (CPU 70% / memory 80% thresholds, 2-6 replicas) and integrated Prometheus + Grafana for metrics scraping and dashboarding via Spring Boot Actuator endpoints
- Deployed end-to-end on Amazon EKS behind an NGINX Ingress Controller, with PostgreSQL persistence backed by PersistentVolumeClaims

**Tech Stack:** Java 21, Spring Boot 3, Spring Cloud Gateway, PostgreSQL, Docker, Kubernetes, NGINX Ingress, Prometheus, Grafana, GitHub Actions, AWS EKS, Terraform-ready

*(Trim to 3-4 bullets to fit a single-page resume — keep the ones with concrete numbers: 5 services, 25+ manifests, 2-6 replica autoscaling.)*

## GitHub Repository Description (short, one line)

> Production-grade microservices platform on Kubernetes: 5 Spring Boot services, full CI/CD via GitHub Actions, Prometheus/Grafana monitoring, deployed on AWS EKS with HPA, NetworkPolicies, and Ingress.

## GitHub README Tagline

> A resume-worthy, production-style microservices reference implementation — not a tutorial. Real service-to-service orchestration, real security hardening, real CI/CD, deployable to a real EKS cluster.

## LinkedIn Project Description (longer)

Built a production-grade microservices deployment platform from scratch to deepen my Cloud/DevOps skill set beyond tutorials. The platform consists of 5 Spring Boot 3 / Java 21 services (API Gateway, User, Product, Order, Notification) that communicate over REST, backed by PostgreSQL, fully containerized with multi-stage Docker builds, and orchestrated on Kubernetes.

Key engineering decisions:
- Order Service orchestrates calls to User Service (validation) and Product Service (stock reservation) synchronously, then fires a non-blocking notification — a realistic distributed-transaction tradeoff
- Default-deny NetworkPolicies with explicit allow rules per traffic path, rather than relying on namespace isolation alone
- Horizontal Pod Autoscaling on both CPU and memory, tuned per service
- A GitHub Actions pipeline with a build matrix that tests, containerizes, and deploys all 5 services independently, waiting on rollout status before marking the pipeline green
- Prometheus scraping Spring Boot Actuator metrics, visualized in Grafana

Deployed end-to-end on Amazon EKS with an NGINX Ingress Controller as the entry point. Full source, manifests, and deployment guide on GitHub: [link]

#Kubernetes #DevOps #SpringBoot #AWS #CloudEngineering

## Interview Talking Points (quick reference — see interview-questions.md for the full Q&A)

- Why microservices over a monolith here: independent scaling/deployment of Order vs. Notification, clear bounded contexts, fault isolation (Notification Service going down doesn't block order creation since the call is fire-and-forget)
- Why Spring Cloud Gateway over a plain reverse proxy: programmable routing, easy to add cross-cutting filters (the logging GlobalFilter), CORS centralization
- Why SSM-style env-based DB credentials via Secrets, not hardcoded: separates config from code, lets you rotate credentials without rebuilding images
- Trade-off acknowledged: Order Service calling User/Product synchronously creates temporal coupling; a message queue (SQS/Kafka) would decouple this further — noted as a "next iteration" if asked about future improvements
