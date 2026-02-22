# CICD / Helm deployment (AKS)

This folder contains a Helm chart to deploy `kafka2activemq` to AKS with profile-specific configuration.

## Structure

- `helm/kafka2activemq/Chart.yaml`: chart metadata
- `helm/kafka2activemq/values.yaml`: common defaults
- `helm/kafka2activemq/values-<profile>.yaml`: profile-specific overrides
  - `values-dev.yaml`
  - `values-sit.yaml`
  - `values-uat.yaml`
  - `values-prod.yaml`

## How profile-specific configuration works

Each environment/profile has its own values file with:

1. `profile.name` (e.g., `dev`, `uat`, `sit`, `prod`)
2. `profile.version` (config/release version for that profile)
3. `image.tag` (application image version for that profile)
4. `appConfig` values (Kafka/ActiveMQ endpoints and integration pipeline settings)

The chart renders an `application-<profile>.yml` config file into a ConfigMap and mounts it at runtime.
`SPRING_PROFILES_ACTIVE` is set from `profile.name`.

## Versioning strategy per profile

To ensure every profile has its **own version**, keep versions in each values file:

- `values-dev.yaml` → `profile.version: dev-1.0.0`, `image.tag: dev-1.0.0`
- `values-sit.yaml` → `profile.version: sit-1.0.0`, `image.tag: sit-1.0.0`
- `values-uat.yaml` → `profile.version: uat-1.0.0`, `image.tag: uat-1.0.0`
- `values-prod.yaml` → `profile.version: prod-1.0.0`, `image.tag: prod-1.0.0`

`profile.version` is injected as a pod label/annotation/env var (`PROFILE_VERSION`) so you can track deployed profile versions directly in Kubernetes.

## Example deployments

```bash
helm upgrade --install kafka2activemq-dev CICD/helm/kafka2activemq \
  -f CICD/helm/kafka2activemq/values-dev.yaml \
  -n integration-dev --create-namespace

helm upgrade --install kafka2activemq-sit CICD/helm/kafka2activemq \
  -f CICD/helm/kafka2activemq/values-sit.yaml \
  -n integration-sit --create-namespace

helm upgrade --install kafka2activemq-uat CICD/helm/kafka2activemq \
  -f CICD/helm/kafka2activemq/values-uat.yaml \
  -n integration-uat --create-namespace

helm upgrade --install kafka2activemq-prod CICD/helm/kafka2activemq \
  -f CICD/helm/kafka2activemq/values-prod.yaml \
  -n integration-prod --create-namespace
```

## CI/CD recommendation

- Build/push image tagged per profile/version.
- Run `helm lint` + `helm template` validation in CI.
- Promote by updating only target profile values file (`image.tag`, `profile.version`), then deploy that environment.
