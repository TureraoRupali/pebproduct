# Harborline Care Link — Project Progress

Status: **Realtime US care workflow added: live FHIR events, coverage, eligibility, appointment check-in, and prior authorization. Phase 5 remains next for query, caching, and security hardening.**

Product: Harborline Care Link, a US ambulatory care-coordination application.
Workspace: `D:\Rupali\p`
Backend project: `healthcare-fhir-backend`
Frontend project: `healthcare-fhir-frontend`

This file is the running record of what is decided, what is open, and what is done.
Update it at the end of every module.

## How we work

1. Finish one phase before starting the next.
2. Backend is built and validated before Angular starts.
3. Each module is explained, compiled, and tested before the next module starts.
4. Credentials live in environment variables or a secret store. Nothing secret is committed.
5. Major architecture changes wait for approval. The open decisions are listed in `ARCHITECTURE.md`.

## Phase checklist

| Phase | Scope | Status |
| --- | --- | --- |
| 1 | Requirements, use case, architecture, FHIR workflows, database strategy, API contracts | Approved (D1–D10) |
| 2 | Spring Boot backend, FHIR resources, REST APIs, validation, security, SMART, Swagger, Postman, tests | Implemented |
| 3 | Run the backend, exercise APIs, validate FHIR, verify auth, Swagger, and Postman | Done on port 9090 |
| 4 | Angular 19 dashboard, auth, forms, RxJS, tables, SMART connectivity | Done |
| 5 | Query, caching, bundle, and security hardening | Not started |
| 6 | Docker Compose, Jenkins pipeline, AWS deployment notes, environment config | Not started |

## Phase 2 module order

1. Maven project, package layout, configuration, PostgreSQL, Docker Compose for Postgres and Keycloak. **Done.**
2. HAPI FHIR R4 JPA server on schema `fhir`, US Core validation, `/fhir` servlet. **Done.**
3. Application schema `app`: audit, SMART connection, encrypted token store. **Done.**
4. Security: Keycloak JWT resource server, role mapping, PHI-safe logging. **Done.**
5. Patient vertical slice: FHIR CRUD/search, `/api/patients`, pagination, audit, tests. **Done.**
6. Practitioner, Organization, and PractitionerRole. **Done.**
7. Encounter, Appointment. **Done.**
8. Observation, Condition, AllergyIntolerance, MedicationRequest. **Done.**
9. DiagnosticReport, Procedure, references, Bundle transaction and batch. **Done.**
10. SMART on FHIR client: discovery, authorization code + PKCE, launch context, Epic and Oracle Health connection profiles. **Done.**
11. SMART scope enforcement and patient-compartment checks on `/fhir`. **Done.**
12. Swagger / OpenAPI for `/api`, Postman collection and environment, setup notes. **Done.**

FHIR endpoints for every resource ship with the HAPI server in step 2.
Application REST endpoints are added with each clinical module.

## Phase 2 artifacts

| Artifact | Path |
| --- | --- |
| Backend | `healthcare-fhir-backend` |
| Compose (Postgres 5433, Keycloak 8180) | `docker-compose.yml` |
| Keycloak realm | `keycloak/harborline-realm.json` |
| Setup notes | `healthcare-fhir-backend/README.md` |
| OpenAPI | `healthcare-fhir-backend/docs/openapi.json` |
| Postman | `postman/harborline.postman_collection.json` |
| Architecture | `ARCHITECTURE.md` |
| API contracts | `API_DOCUMENTATION.md` |

Pinned stack: Java 21, Spring Boot 3.5.15, HAPI FHIR 8.12.2, PostgreSQL 16, Keycloak 26.2, US Core 6.1.0, springdoc 2.8.9, Angular 19.2.25, Angular Material 19.2.19.

Local run: `mvn test` in `healthcare-fhir-backend` (15 tests). Start with `mvn spring-boot:run`. Default port is **9090** because 8080 is occupied on this machine. Angular: `npm start` in `healthcare-fhir-frontend` (http://localhost:4200). Frontend tests: `npm test` (8 tests).

## Phase 3 and 4 notes

- Backend health, FHIR metadata, SMART configuration, Swagger UI, and OpenAPI were exercised on `http://localhost:9090`.
- Coordinator searches return stored patients, practitioners, organizations, encounters, observations, appointments, conditions, allergies, medications, reports, procedures, and practitioner roles.
- Unauthenticated `/api` and `/fhir` calls return 401. A valid auditor patient create returns 403. Auditor audit search returns 200.
- Application search now loads HAPI results synchronously and pages with `getResources`. `sort=family,asc` is accepted when Spring splits the comma into two query values.
- Dashboard counts, patient search, registration, chart, directories, encounter filter, SMART connection registration, users, and audit were checked in the browser as `coordinator`.
- Realtime workflow: `GET /api/events` publishes FHIR writes. Coverage, local eligibility/benefits, appointment check-in, and prior authorization are available on `/api` and in the Angular screens Care workflow, Eligibility, Appointments, and Prior auth.

## Phase 1 artifacts

| Artifact | Path |
| --- | --- |
| Architecture, requirements, diagrams, data design, folder structure | `ARCHITECTURE.md` |
| API contracts, errors, sample FHIR payloads | `API_DOCUMENTATION.md` |
| This checklist | `PROJECT_PROGRESS.md` |

## Explicitly deferred (not skipped)

| Item | When | Why |
| --- | --- | --- |
| Redis | Phase 5 | Add it only if dashboard aggregates or token caching show a measured need. PostgreSQL and HAPI search indexes come first. |
| Angular | Phase 4 | Implemented in `healthcare-fhir-frontend`. |
| Jenkins and AWS | Phase 6 | Local Docker Compose is the first runnable environment. |
| Full SMART authorization server replacing Keycloak | Out of scope unless approved | Keycloak is the authorization server. Launch context is stored by this application. |

## Interview narrative (one paragraph)

Harborline Care Link is a modular monolith. Clinicians sign in with Keycloak (OIDC, authorization code, PKCE). Clinical data is stored as FHIR R4 resources through an embedded HAPI JPA server, validated against US Core. A second API, `/api`, exposes task-shaped endpoints with pagination and a stable response envelope for the Angular app. A SMART on FHIR client discovers an EHR, runs authorization code with PKCE, and imports a patient chart in a FHIR transaction. Every PHI read and write is audited without writing clinical content into logs.
