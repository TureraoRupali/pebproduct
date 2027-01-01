# Harborline Care Link backend

Spring Boot modular monolith. Clinical data is stored as FHIR R4 in PostgreSQL schema `fhir` through an embedded HAPI JPA server. Application tables live in schema `app`.

This local stack is non-production. Compose passwords are local-only (`change-me-local`).

## Prerequisites

- Java 21
- Maven 3.9+
- Docker Compose

## Start dependencies

From the workspace root:

```powershell
docker compose up -d
```



PostgreSQL is published on host port **5433** because 5432 is commonly already in use. Keycloak is on **8180**.

The default port is **9090**. Override it with `SERVER_PORT` when another process already uses that port. In cmd, set the variable before Maven:

```cmd
set SPRING_PROFILES_ACTIVE=local
set SERVER_PORT=9090
mvn spring-boot:run
```

## Run

```powershell
cd healthcare-fhir-backend
mvn spring-boot:run
```



## Local users

| Username | Password | Role |
| --- | --- | --- |
| registrar | change-me-local | REGISTRAR |
| coordinator | change-me-local | CARE_COORDINATOR |
| clinician | change-me-local | CLINICIAN |
| auditor | change-me-local | AUDITOR |
| admin | change-me-local | ADMIN |

Token (local only):

```powershell
curl -X POST "http://localhost:8180/realms/harborline/protocol/openid-connect/token" `
  -d "grant_type=password" `
  -d "client_id=harborline-spa" `
  -d "username=coordinator" `
  -d "password=change-me-local"
```

## Surfaces

| Surface | URL |
| --- | --- |
| Application API | http://localhost:9090/api |
| FHIR R4 | http://localhost:9090/fhir |
| SMART configuration | http://localhost:9090/.well-known/smart-configuration |
| Swagger UI | http://localhost:9090/swagger-ui.html |
| Health | http://localhost:9090/actuator/health |

If the process was started with a different `SERVER_PORT`, use that port in those URLs.

## Tests

```powershell
mvn test
```

Integration tests use Testcontainers PostgreSQL and need Docker.

## Environment

`DB_URL`, `DB_USER`, `DB_PASSWORD`, `KEYCLOAK_ISSUER`, `TOKEN_ENCRYPTION_KEY`, `EPIC_CLIENT_ID`, `ORACLE_HEALTH_CLIENT_ID`, `CORS_ALLOWED_ORIGINS`. Secrets stay in the environment.

Local browser apps call this API directly. `CORS_ALLOWED_ORIGINS` is a comma-separated list of frontend origins. The default allows `http://localhost:4200`, `http://localhost:4201`, and the matching `127.0.0.1` origins.
