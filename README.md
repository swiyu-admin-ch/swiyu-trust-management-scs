# SWIYU Trust Management SCS

The service contains the business logic to do the onboardings to the trust registry.

## Getting Started

Before using the service make sure the following services are running:

- [swiu-core-business-service](https://github.com/swiyu-admin-ch/swiyu-core-business-service) for the kafka container
  setup

For local development, the service can be started with the following command:

### Backend with bundled UI

```shell
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

### Backend with extra served UI

```shell
mvn spring-boot:run -Dspring-boot.run.profiles=local,local-ui

```

### Backend with extra served UI and local shared services

```shell
./mvnw spring-boot:run -Dspring-boot.run.profiles=local,shared
```

### Backend with extra served UI and shared services from DEV

```shell
./mvnw spring-boot:run -Dspring-boot.run.profiles=local,shared,shared-dev
```

## Configuration

The service is configured through environment variables. A value without a default must be provided per stage, by
the GitOps helm values or by the Vault-backed secret.

### Runtime and authentication

| Variable                      | Description                                                                           | Default        |
| ----------------------------- | ------------------------------------------------------------------------------------- | -------------- |
| `AUTH_RESOURCE_ID`            | The resource ID for the OAuth2 resource server.                                       | `BJ-swiyu-tms` |
| `AUTH_ISSUER_URI`             | The issuer URI for the OAuth2 authorization server.                                   |                |
| `AUTH_JWK_SET_URI`            | The JWK set URI for the OAuth2 authorization server.                                  |                |
| `ENVIRONMENT`                 | The environment name exposed to the frontend (e.g. `dev`, `ref`, `prod`).             |                |
| `IS_INIT_CONTAINER_EXECUTION` | Set by the BIT application helm chart when the pod runs as the Flyway init container. | `false`        |
| `PROMETHEUS_USER`             | The username for accessing the /actuator/prometheus endpoint.                         |                |
| `PROMETHEUS_PASSWORD`         | The password for accessing the /actuator/prometheus endpoint.                         |                |

### OAuth2 clients

| Variable                                           | Description                                                                                                                       | Default |
| -------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------- | ------- |
| `AUTH_SWIYU_KEYCLOAK_REALM_ECOSYSTEM_ISSUER_URI`   | The issuer URI of the Keycloak ecosystem realm (used for OAuth2 client token retrieval).                                          |         |
| `AUTH_SWIYU_KEYCLOAK_REALM_ECOSYSTEM_JWK_SET_URI`  | The JWK set URI of the Keycloak ecosystem realm.                                                                                  |         |
| `AUTH_CORE_BUSINESS_SERVICE_CLIENT_SECRET`         | The OAuth2 client secret used to obtain tokens for the core-business-service REST client.                                         |         |
| `AUTH_SWIYU_STATUS_REGISTRY_API_CUSTOMER_ID`       | The API-GW customer id used to obtain tokens for the status registry API.                                                         |         |
| `AUTH_SWIYU_STATUS_REGISTRY_API_CUSTOMER_SECRET`   | The API-GW customer secret used to obtain tokens for the status registry API.                                                     |         |
| `AUTH_SWIYU_STATUS_REGISTRY_API_JWK_SET_URI`       | The JWK set URI of the API-GW Keycloak. An issuer URI cannot be used here, the discovery document of that realm is misconfigured. |         |
| `AUTH_SWIYU_STATUS_REGISTRY_API_AUTHORIZATION_URI` | The authorization endpoint of the API-GW Keycloak.                                                                                |         |
| `AUTH_SWIYU_STATUS_REGISTRY_API_TOKEN_URI`         | The token endpoint of the API-GW Keycloak.                                                                                        |         |

### Databases

The service uses two datasources and does not read them from plain environment variables: the helm database-binding
injects them with `secretFormat: springboot`, i.e. as `SPRING_DATASOURCE_MANAGEMENT_DB_URL`, `_USERNAME`, `_PASSWORD`
and `SPRING_DATASOURCE_REGISTRY_DB_URL`, `_USERNAME`, `_PASSWORD`. The `local` profile points both at the databases
from `docker-compose.yml`.

### External services

| Variable                            | Description                                                                                | Default                                      |
| ----------------------------------- | ------------------------------------------------------------------------------------------ | -------------------------------------------- |
| `TRUST_REGISTRY_DATA_URL`           | The public endpoint of the trust data registry.                                            |                                              |
| `TRUST_REGISTRY_VC_SCHEMA_ENDPOINT` | The path to the VC schema endpoint on the trust registry.                                  | `/api/v1/vc-schema`                          |
| `CORE_BUSINESS_SERVICE_BASE_URL`    | The base URL of the core business service REST API.                                        |                                              |
| `STATUS_REGISTRY_WRITE_BASE_URL`    | The base URL of the status registry write API, where the status list tokens are published. |                                              |
| `ZAS_SBN_BASE_URL`                  | The base URL of the ZAS SBN API used by the protected verification flow.                   | `https://usntools.zas.admin.ch/usntools-svc` |

### JWT signing

Trust statements are signed by two issuers, each configured under `app.issuer.jwt.*`: the `trust-issuer` signs the
identity, verification query and protected statements, the `public-transparency-issuer` signs the non-compliance and
protected issuance trust lists. The `*_JWT_TYPE` selects where the key lives: `HSM` (default, the key never leaves
the HSM), `SOFTWARE_KEY` (PEM key from the environment) or `TEMPORARY` (the application generates a throwaway key;
local development only, the key is never published in the identifier registry).

| Variable                                               | Description                                                                                                                                                           | Default |
| ------------------------------------------------------ | --------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------- |
| `TRUST_ROOT_BUSINESS_PARTNER_ID`                       | The business partner id of the government trust issuer and public transparency issuer.                                                                                |         |
| `TRUST_ISSUER_JWT_TYPE`                                | `HSM`, `SOFTWARE_KEY` or `TEMPORARY`.                                                                                                                                 | `HSM`   |
| `TRUST_ISSUER_JWT_SOFTWARE_PRIVATE_KEY`                | The PEM private key, used only with `SOFTWARE_KEY`.                                                                                                                   |         |
| `TRUST_ISSUER_DID_WITH_KEY_FRAGMENT`                   | The DID with key fragment the trust issuer signs with.                                                                                                                |         |
| `TRUST_ISSUER_HSM_KEY_ID`                              | The key id inside the HSM.                                                                                                                                            |         |
| `TRUST_ISSUER_HSM_USER_PIN`                            | The HSM user PIN.                                                                                                                                                     |         |
| `TRUST_ISSUER_HSM_HOST`                                | The HSM host, falls back to `HSM_HOST`.                                                                                                                               |         |
| `TRUST_ISSUER_HSM_PORT`                                | The HSM port, falls back to `HSM_PORT`.                                                                                                                               |         |
| `TRUST_ISSUER_HSM_USER`                                | The HSM user, falls back to `HSM_USER`.                                                                                                                               |         |
| `TRUST_ISSUER_HSM_PASSWORD`                            | The HSM password, falls back to `HSM_PASSWORD`.                                                                                                                       |         |
| `PUBLIC_TRANSPARENCY_ISSUER_JWT_TYPE`                  | `HSM`, `SOFTWARE_KEY` or `TEMPORARY`.                                                                                                                                 | `HSM`   |
| `PUBLIC_TRANSPARENCY_ISSUER_JWT_SOFTWARE_PRIVATE__KEY` | The PEM private key, used only with `SOFTWARE_KEY`. The name carries a double underscore today; that is the variable the application reads, not a typo in this table. |         |
| `PUBLIC_TRANSPARENCY_ISSUER_DID_WITH_KEY_FRAGMENT`     | The DID with key fragment the public transparency issuer signs with.                                                                                                  |         |
| `PUBLIC_TRANSPARENCY_ISSUER_HSM_KEY_ID`                | The key id inside the HSM.                                                                                                                                            |         |
| `PUBLIC_TRANSPARENCY_ISSUER_HSM_USER_PIN`              | The HSM user PIN.                                                                                                                                                     |         |
| `PUBLIC_TRANSPARENCY_ISSUER_HSM_HOST`                  | The HSM host, falls back to `HSM_HOST`.                                                                                                                               |         |
| `PUBLIC_TRANSPARENCY_ISSUER_HSM_PORT`                  | The HSM port, falls back to `HSM_PORT`.                                                                                                                               |         |
| `PUBLIC_TRANSPARENCY_ISSUER_HSM_USER`                  | The HSM user, falls back to `HSM_USER`.                                                                                                                               |         |
| `PUBLIC_TRANSPARENCY_ISSUER_HSM_PASSWORD`              | The HSM password, falls back to `HSM_PASSWORD`.                                                                                                                       |         |
| `HSM_HOST`, `HSM_PORT`, `HSM_USER`, `HSM_PASSWORD`     | Shared fallbacks for both issuers, so an HSM serving both needs its coordinates only once.                                                                            |         |

### Application

| Variable                                   | Description                                                                           | Default |
| ------------------------------------------ | ------------------------------------------------------------------------------------- | ------- |
| `FUNCTIONALITY_AUTOMATIC_APPROVAL_ENABLED` | Functionality flag to enable or disable automatic approval of onboarding submissions. |         |
| `OFFBOARDING_HARD_DELETE_DELAY`            | Waiting period between requesting and scheduling an irreversible deletion.            | `2d`    |

`OFFBOARDING_HARD_DELETE_DELAY` accepts any duration unit; a value without one
is read as days, so `2` means two days and `5m` five minutes. The same duration
is displayed in the confirmation dialog and used to calculate the task's
persistent deletion deadline. Automatic execution is provided by the separate
hard-delete job.

### Functionality flags and feature toggles

The service separates the two the same way swiyu-core-business-service and
swiyu-ecosystem-portal-scs do:

- **Functionality flags** (`app.functionality.*`, env `FUNCTIONALITY_*`) are part
  of the product. They are named after what they do and stay.
- **Feature toggles** (`features.*`, env `FEATURES_*`) are named after their Jira
  issue, gate work in progress, and are removed again once the story is rolled
  out. Every toggle must be listed on
  [Feature Flags](https://confluence.bit.admin.ch/spaces/EIDTGM/pages/982856284/Feature+Flags).

| Variable                                         | Description                                                                  | Default |
| ------------------------------------------------ | ---------------------------------------------------------------------------- | ------- |
| `FEATURES_EIDARTFE_1571_COMPLETE_BP_OFFBOARDING` | Gates the complete business partner offboarding, i.e. the deletion requests. | `false` |

### Secrets config

Due to the necessity of local secrets for development there might be profiles used in the run configurations
which are not part of this repository. Those profiles are generated outside of this repository and provided
to the application als `application-*.yaml` files in the root `/config` directory or directly via environment
variables.

## Signing keys

As described under [JWT signing](#jwt-signing), each of the two issuers is either backed by the HSM (default, the
private key never leaves the HSM) or by a software key. In the HSM case the service only needs the DID with key
fragment, the HSM coordinates and the key id; in the software case the PEM key is passed in through the
`*_JWT_SOFTWARE_PRIVATE_KEY` variable. The `TEMPORARY` type generates a throwaway key and is not usable outside local
development because the key is never published in the identifier registry.
