# Deployment Guide

This guide takes the platform from local code to a running cluster on Amazon EKS. Each step lists exactly what you need to do.

## Prerequisites

- AWS CLI configured (`aws configure`) with an IAM user/role that can create EKS clusters
- `eksctl`, `kubectl`, `helm`, and `docker` installed locally
- A Docker Hub account (free tier works)
- A GitHub repository to host this code

## 1. Push the code to GitHub

```bash
cd kubernetes-microservices-platform
git init
git add .
git commit -m "Initial commit: production-grade microservices platform"
git branch -M main
git remote add origin https://github.com/<your-username>/<your-repo>.git
git push -u origin main
```

## 2. Create an EKS cluster

```bash
eksctl create cluster \
  --name microservices-platform \
  --region ap-south-1 \
  --nodegroup-name standard-workers \
  --node-type t3.medium \
  --nodes 3 \
  --nodes-min 2 \
  --nodes-max 4 \
  --managed
```

This takes 15-20 minutes. `eksctl` will also update your local `~/.kube/config`.

## 3. Install the NGINX Ingress Controller

```bash
helm repo add ingress-nginx https://kubernetes.github.io/ingress-nginx
helm repo update
helm install ingress-nginx ingress-nginx/ingress-nginx \
  --namespace ingress-nginx --create-namespace
```

Wait for the LoadBalancer's external IP:
```bash
kubectl get svc -n ingress-nginx ingress-nginx-controller -w
```

## 4. Install the Metrics Server (required for HPA)

```bash
kubectl apply -f https://github.com/kubernetes-sigs/metrics-server/releases/latest/download/components.yaml
```

## 5. Build and push images manually (first run, before CI/CD takes over)

```bash
DOCKERHUB_USERNAME=your-dockerhub-username

for svc in api-gateway user-service product-service order-service notification-service; do
  docker build -t $DOCKERHUB_USERNAME/$svc:latest ./$svc
  docker push $DOCKERHUB_USERNAME/$svc:latest
done
```

Then update the `image:` field in each file under `k8s/deployments/` to use your actual Docker Hub username instead of `YOUR_DOCKERHUB_USERNAME`.

## 6. Apply the Kubernetes manifests

```bash
kubectl apply -f k8s/namespace/
kubectl apply -f k8s/configmaps/
kubectl apply -f k8s/secrets/
kubectl apply -f k8s/storage/
kubectl apply -f k8s/deployments/postgres-deployment.yaml
kubectl apply -f k8s/services/postgres-service.yaml
kubectl rollout status deployment/postgres -n microservices-platform

kubectl apply -f k8s/deployments/
kubectl apply -f k8s/services/
kubectl apply -f k8s/ingress/
kubectl apply -f k8s/autoscaling/
kubectl apply -f k8s/network-policies/
```

## 7. Verify

```bash
kubectl get pods -n microservices-platform
kubectl get svc -n microservices-platform
kubectl get ingress -n microservices-platform
```

Point `platform.local` (in `/etc/hosts` for local testing) at the Ingress LoadBalancer IP, or use the LoadBalancer's DNS/IP directly in production.

## 8. Install monitoring

```bash
helm repo add prometheus-community https://prometheus-community.github.io/helm-charts
helm repo add grafana https://grafana.github.io/helm-charts
helm repo update

helm install prometheus prometheus-community/kube-prometheus-stack \
  -n monitoring --create-namespace -f k8s/monitoring/prometheus-values.yaml

helm install grafana grafana/grafana \
  -n monitoring -f k8s/monitoring/grafana-values.yaml
```

Access Grafana:
```bash
kubectl port-forward svc/grafana -n monitoring 3000:80
```
Then open `http://localhost:3000` (login: `admin` / the password from `grafana-values.yaml`).

## 9. Set up CI/CD secrets in GitHub

In your repo: **Settings → Secrets and variables → Actions**, add:
- `DOCKERHUB_USERNAME`
- `DOCKERHUB_TOKEN` (create at hub.docker.com → Account Settings → Security)
- `KUBE_CONFIG_DATA` → run `cat ~/.kube/config | base64` and paste the output

From here on, every push to `main` builds, tests, pushes images, and deploys automatically.

## 10. Tear down (avoid AWS charges)

```bash
helm uninstall prometheus -n monitoring
helm uninstall grafana -n monitoring
helm uninstall ingress-nginx -n ingress-nginx
kubectl delete namespace microservices-platform
eksctl delete cluster --name microservices-platform --region ap-south-1
```

**Important:** EKS clusters and their LoadBalancers cost money every hour they run. Always delete them when you're done demoing for interviews.
