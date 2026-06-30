# Interview Questions & Answers

Based directly on decisions made in this project — be ready to defend each one in your own words.

## Architecture

**Q: Why did you split this into 5 services instead of a monolith?**
A: Each service owns a distinct bounded context (users, products, orders, notifications, routing) and can be deployed, scaled, and rolled back independently. Order volume might spike independently of user signups, so I wanted to scale Order Service without over-provisioning User Service.

**Q: Walk me through what happens when a client creates an order.**
A: The request hits the Ingress, gets routed by the API Gateway to Order Service. Order Service calls User Service synchronously to confirm the user exists, then calls Product Service to reserve stock. If both succeed, the order is persisted as CONFIRMED and a fire-and-forget call goes to Notification Service. If Product Service reports a conflict (insufficient stock), the order is saved as FAILED rather than thrown away — so there's an audit trail.

**Q: Why is the notification call fire-and-forget but the stock reservation isn't?**
A: Stock reservation is a correctness requirement — the order shouldn't be CONFIRMED if we didn't actually reserve inventory. A failed notification, on the other hand, shouldn't block or fail the order itself; it's best-effort. This is a deliberate distinction between work that must succeed and work that can degrade gracefully.

**Q: What's the biggest weakness in this design?**
A: Synchronous REST calls between Order, User, and Product create temporal coupling and a cascading-failure risk — if Product Service is slow, Order Service requests pile up. In production I'd add circuit breakers (Resilience4j) and likely move to an event-driven model (SQS/Kafka) for the notification step, and possibly the whole order-confirmation flow via the Saga pattern.

## Kubernetes

**Q: How do readiness and liveness probes differ here, and why do both matter?**
A: Readiness gates whether a pod receives traffic from the Service — if dependencies aren't up yet, kubelet keeps it out of the load balancer. Liveness restarts a pod if it's stuck (deadlocked, OOM-adjacent). I gave liveness a longer initial delay than readiness so a temporarily-slow pod isn't killed before it's even had a chance to become ready.

**Q: Explain your NetworkPolicy setup.**
A: Default-deny on ingress for the whole namespace, then explicit allow rules: API Gateway and Order Service can reach the other backend services, only the Ingress controller can reach the Gateway, and only User/Product/Order can reach Postgres. Notification Service and Product Service can't talk to each other directly, which matches the actual call graph and limits blast radius.

**Q: Why HPA on both CPU and memory rather than just CPU?**
A: Spring Boot services on the JVM can be memory-bound under load (especially with connection pools, caches) even when CPU looks fine. Scaling on both metrics catches more real-world bottlenecks.

**Q: Why a PV/PVC for Postgres instead of running it as a StatefulSet?**
A: For a single-replica demo database this PV/PVC setup is simpler and sufficient. In a real production system with HA requirements I'd either use a StatefulSet with a headless Service for a multi-replica Postgres setup (or, more realistically, use a managed RDS instance and skip running Postgres in-cluster entirely).

## Docker

**Q: Why multi-stage builds?**
A: The build stage needs the full Maven + JDK toolchain (~700MB+), but the runtime only needs a JRE and the built JAR. Multi-stage builds let the final image discard all build tooling, source code, and Maven cache — smaller image, smaller attack surface, faster pulls.

**Q: Why run containers as non-root?**
A: If a service is compromised via a dependency vulnerability, a non-root process limits what an attacker can do inside the container (no writing to system paths, can't bind to privileged ports, etc.) — basic defense in depth.

## CI/CD

**Q: What happens if Maven tests fail in your pipeline?**
A: The `build-and-test` job fails, which blocks the `docker-build-push` and `deploy` jobs entirely since they declare `needs: build-and-test`. No image gets built or pushed from broken code.

**Q: How does the pipeline know a Kubernetes rollout actually succeeded, not just that `kubectl apply` ran?**
A: `kubectl rollout status deployment/$svc --timeout=180s` blocks until the deployment's new ReplicaSet is fully available, or it errors out and fails the GitHub Actions job — so a crash-looping pod after deploy fails the pipeline rather than silently leaving you on broken code.

## General DevOps Judgment

**Q: How would you reduce AWS costs for this project as a portfolio piece?**
A: Tear down the EKS cluster with `eksctl delete cluster` after each demo session since it (and its LoadBalancer) bills hourly; for ongoing availability without the cost, I'd either keep manifests ready to redeploy in minutes or use a cheaper local cluster (kind/minikube) for day-to-day iteration and only spin up EKS when showing it live.

**Q: If this needed to handle 10x traffic tomorrow, what's your first move?**
A: Check HPA metrics first to confirm pods are actually scaling as expected, then look at the database — Postgres in a single pod is the most likely bottleneck before any application code is. I'd move to managed RDS with read replicas before tuning anything else.
