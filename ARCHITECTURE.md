# Harborline Care Link — Architecture

Phase 2 backend is implemented in `healthcare-fhir-backend`. Phase 4 dashboard is implemented in `healthcare-fhir-frontend`. Decisions D1–D10 below are the approved design.

## 1. Approved decisions

These choices shape every later module. A change after Patient is implemented is expensive.

| # | Decision | Proposal |
| --- | --- | --- |
| D1 | Clinical source of truth | Embedded HAPI FHIR JPA server. Resources are stored as FHIR in PostgreSQL schema `fhir`. Application code does not map Patient onto a custom JPA entity. |
| D2 | Two HTTP surfaces | `/fhir` speaks FHIR R4 (resources, Bundles, OperationOutcome). `/api` speaks application JSON for the Angular app (DTO, page envelope, RFC 9457 errors). |
| D3 | Local reads and writes | In-process HAPI DAO. The external HAPI client is used only for Epic, Oracle Health, and other SMART servers. The app does not call itself over HTTP. |
| D4 | Identity | Keycloak is the authorization server for Harborline users. SMART on FHIR is how Harborline connects outward to an EHR, and how SMART scopes are enforced on `/fhir`. |
| D5 | US profiles | Writes are validated against US Core profiles where a profile exists. Appointment uses FHIR R4 Scheduling constraints documented in `API_DOCUMENTATION.md`. |
| D6 | PractitionerRole | Added as a supporting FHIR resource so Practitioner and Organization are linked the way US Core expects. It has no separate dashboard page in v1. |
| D7 | Patient delete | `DELETE /api/patients/{id}` is an audited administrator operation. Clinical corrections use resource status. Other resources are not hard-deleted in v1. |
| D8 | Redis | Deferred to Phase 5. Not part of the first runnable stack. |
| D9 | Layout | One workspace, two deployable projects, shared Compose file at the workspace root. |
| D10 | Secrets | Environment variables locally. AWS Secrets Manager in the Phase 6 design. No production client IDs, secrets, or token keys in source. |

If you want a different clinical store (for example a hand-built relational model that only emits FHIR), say so before Phase 2. D1 is the decision that most affects the interview story and the code.

## 2. Requirements

### 2.1 Product

Harborline Care Link is the workspace for an independent US care-coordination service.
Patients also receive care at a hospital on Epic and at an affiliated health system on Oracle Health (Cerner).
Staff need one place to find the patient, pull a scoped chart from the EHR, document a local care-management touch, and schedule follow-up.

The system is designed around HIPAA Security Rule principles: access control, audit, transmission security, and integrity.
That is an engineering posture. It is not a claim that the organization, hosting, or this software is HIPAA compliant.
Compliance still requires a BAAs, risk analysis, policies, and an assessment this repository cannot provide.

### 2.2 Users and roles

| Role | Typical person | Allowed work |
| --- | --- | --- |
| `REGISTRAR` | Front desk | Create and update Patient, Organization contact data, Appointment. Read demographics. |
| `CARE_COORDINATOR` | Care manager | Read clinical chart. Write Encounter, Observation, Appointment. Start a SMART import. |
| `CLINICIAN` | Nurse or physician | Read and write clinical resources tied to their work. |
| `AUDITOR` | Compliance | Read audit events. No clinical write. Audit payloads stay free of clinical bodies. |
| `ADMIN` | Operator | Client registration metadata, user-role mapping, audited Patient delete. |
| `PATIENT` | The person | Read resources in their own compartment when a patient-context token is present. |

Keycloak owns users and role assignments.
The application stores the Keycloak subject (`sub`) on audit rows. It does not store passwords.

### 2.3 Functional requirements

| ID | Requirement |
| --- | --- |
| FR-1 | Register and search patients with name, birth date, gender, phone, email, address, and medical record number. |
| FR-2 | Maintain practitioners, organizations, and the PractitionerRole that links them. |
| FR-3 | Create and search encounters, observations, conditions, medication requests, allergies, diagnostic reports, procedures, and appointments. |
| FR-4 | Validate writes against FHIR R4 and US Core. Return an OperationOutcome on `/fhir` and a problem detail on `/api` when validation fails. |
| FR-5 | Accept and produce FHIR JSON and FHIR XML on `/fhir`. |
| FR-6 | Preserve references between resources (Patient, Encounter, Practitioner, Organization, Observation). |
| FR-7 | Page, sort, and filter server-side on both APIs. The browser never receives an unpaged patient table. |
| FR-8 | Process FHIR transaction and batch Bundles on `/fhir`. |
| FR-9 | Sign staff in with OAuth 2.0 authorization code, PKCE, and OpenID Connect via Keycloak. |
| FR-10 | Discover a SMART server from `.well-known/smart-configuration`, run authorization code with PKCE, and keep access and refresh tokens encrypted. |
| FR-11 | Honor SMART scopes and launch context (`patient`, `encounter`, `fhirUser`, `need_patient_banner`). |
| FR-12 | Connect to Epic, Oracle Health, or another SMART-compatible server by configuration, not by a code branch full of credentials. |
| FR-13 | Record an audit event for PHI read, write, delete, export, and SMART import. Logs contain identifiers and action codes, not names, addresses, or clinical values. |
| FR-14 | Publish OpenAPI for `/api`, a Postman collection, and sample payloads for every implemented resource. |
| FR-15 | Publish `/.well-known/smart-configuration` for this server. |

### 2.4 Non-functional requirements

| ID | Target |
| --- | --- |
| NFR-1 | Java 21, Spring Boot 3.5.15, HAPI FHIR 8.12.2, Angular 19. Patch versions are recorded in section 15. |
| NFR-2 | A patient search of the local store returns a page (default 20, maximum 100) using HAPI search parameters, not an in-memory filter. |
| NFR-3 | List endpoints use explicit search parameters and HAPI indexes. Services do not lazy-load graphs of unrelated resources. |
| NFR-4 | PostgreSQL connections use HikariCP with a bounded pool. |
| NFR-5 | TLS terminates at the edge in deployed environments. Local Compose may use HTTP and must be labeled non-production. |
| NFR-6 | Tokens at rest are encrypted with a key supplied outside the database. |
| NFR-7 | Correlation id on every request. PHI-safe structured logs. |
| NFR-8 | Unit tests for mappers, scope checks, and validators. Integration tests with Testcontainers PostgreSQL for one full Patient write and search. |
| NFR-9 | Failed validation, expired tokens, and forbidden scopes return stable error bodies. Stack traces stay off the wire. |

### 2.5 Out of scope for v1

- Production billing, remittance, and ExplanationOfBenefit. Local Coverage, eligibility, and prior-authorization simulation is included for the US visit workflow.
- ePrescribing network submission. MedicationRequest is recorded and displayed, not transmitted to a pharmacy network.
- A custom authorization server. Keycloak fills that role.
- Patient-generated data from a device vendor.
- Multi-region active-active deployment.

## 3. Use case

### 3.1 Story

Maria Alvarez is a care coordinator at Harborline.
James Okonkwo, 67, was discharged yesterday from a hospital that runs Epic.
His primary clinic runs Oracle Health.
Maria's job is to reconcile the discharge chart with what Harborline already knows and book a follow-up.

### 3.2 Main success scenario

1. Maria signs in. Angular uses authorization code and PKCE against Keycloak. The access token carries `CARE_COORDINATOR`.
2. She searches James by family name and birth date. The request is `GET /api/patients?family=Okonkwo&birthdate=1958-04-02&page=0&size=20`. The server searches FHIR Patient and returns one page.
3. She opens the chart. The server writes an audit event: actor, `Patient`, logical id, `READ`, timestamp. The log line does not contain his name.
4. She starts "Import from hospital". The connection record points at the hospital's FHIR base URL. The issuer and client id come from configuration.
5. The backend reads `/.well-known/smart-configuration`, creates a PKCE verifier, and returns the authorize URL.
6. She approves the requested patient scopes at the EHR. The callback delivers an authorization code. The backend exchanges it and stores `access_token`, optional `refresh_token`, `patient`, `encounter`, `scope`, and expiry. Tokens are encrypted.
7. The backend reads the EHR Patient, then Condition, AllergyIntolerance, MedicationRequest, Observation, Encounter, DiagnosticReport, and Procedure for that patient id, within the granted scopes.
8. It validates each resource and submits one FHIR transaction Bundle into the local HAPI store. Each imported resource keeps its source in `Resource.meta.source`. A local Provenance resource records the import. Provenance is a supporting resource, same idea as PractitionerRole.
9. Maria records today's care-management Encounter and a blood-pressure Observation that reference the local Patient and Encounter.
10. She books an Appointment with a Practitioner at the Harborline Organization.
11. An auditor later filters audit events by actor and day. The auditor cannot change the chart.

### 3.3 Alternate paths

- No local patient: Maria registers one. The server assigns the FHIR logical id and stores the MRN as `Identifier` with a Harborline system URI.
- EHR search returns a different patient id than the one in context: import stops. The UI shows the OperationOutcome. No partial chart is committed.
- Scope `patient/MedicationRequest.rs` was not granted: medications are skipped and the import job records the skipped type. Other granted types still import inside one transaction per type, so a denied type does not roll back labs.
- Refresh token is absent: the connection is marked expired when the access token lapses. Maria reconnects. The app does not invent a refresh grant the EHR did not issue.
- Validation error on a lab Observation: that transaction is rejected and the job stores the OperationOutcome issue list. Maria can retry after the source is corrected. Harborline does not silently drop required US Core elements.

## 4. System architecture

```mermaid
flowchart LR
  staff[Care team browser]
  angular[Angular 19 dashboard]
  api[Spring Boot modular monolith]
  keycloak[Keycloak]
  postgres[(PostgreSQL schemas app and fhir)]
  epic[Epic FHIR]
  oracle[Oracle Health FHIR]

  staff --> angular
  angular -->|OIDC auth code plus PKCE| keycloak
  angular -->|Bearer JWT to /api| api
  api -->|JWT validation| keycloak
  api --> postgres
  api -->|SMART auth code plus PKCE| epic
  api -->|SMART auth code plus PKCE| oracle
```

Runtime processes in local Compose: Angular dev server or nginx, one Spring Boot jar, PostgreSQL, Keycloak.
Epic and Oracle Health are external. Tests use a SMART stub or recorded HTTP fixtures, never a production tenant.

### 4.1 Trust boundaries

| Boundary | Control |
| --- | --- |
| Browser to Harborline | Authorization code + PKCE. Access token in memory. Refresh via backend token endpoint, not a long-lived token in localStorage as the design default. |
| Browser to API | Bearer JWT. Spring Security resource server. Role checks on `/api`. Scope and compartment checks on `/fhir`. |
| API to EHR | SMART bearer token, outbound TLS, tokens encrypted at rest, client secret only if the EHR requires a confidential client and only from the environment. |
| API to database | Credentials from the environment. Clinical rows and token rows in different schemas. |
| Logs | Identifiers and action codes only. No resource body, no token, no Authorization header. |

## 5. Backend architecture

One deployable Spring Boot application. Packages follow features. Each feature package owns its controller, application service, DTO, and mapper. A shared FHIR package owns the HAPI server, validator, and paging helpers. A shared security package owns JWT, scopes, and audit.

```mermaid
flowchart TB
  subgraph edge [HTTP edge]
    appApi["/api controllers"]
    fhirServlet["/fhir HAPI RestfulServer"]
    wellKnown["/.well-known/smart-configuration"]
  end

  subgraph app [Application services]
    patientSvc[Patient service]
    chartSvc[Chart services]
    importSvc[SMART import service]
    auditSvc[Audit service]
  end

  subgraph fhirLayer [FHIR integration]
    dao[HAPI DAO local store]
    validator[US Core validator]
    client[HAPI client external EHR]
  end

  subgraph sec [Security]
    jwt[Keycloak JWT]
    scopes[SMART scope and compartment]
  end

  appApi --> jwt
  fhirServlet --> jwt
  appApi --> scopes
  fhirServlet --> scopes
  appApi --> patientSvc
  appApi --> chartSvc
  appApi --> importSvc
  patientSvc --> validator
  chartSvc --> validator
  importSvc --> client
  importSvc --> validator
  patientSvc --> dao
  chartSvc --> dao
  importSvc --> dao
  patientSvc --> auditSvc
  chartSvc --> auditSvc
  importSvc --> auditSvc
  wellKnown --> scopes
```

Layer rules:

| Layer | May do | May not do |
| --- | --- | --- |
| Controller | HTTP, validation of request shape, status codes, envelope | FHIR persistence, token crypto |
| Application service | Use case, transactions, audit decision, call validator | Servlet API, SQL string building |
| FHIR integration | DAO, parser, validator, external client | Role nicknames from the UI |
| Repository | JPA for schema `app` only | FHIR resource tables |
| Security | Authenticate, authorize, compartment filter | Clinical mapping |

Why a modular monolith: one team, one database, one audit trail, and a clear package boundary if a SMART import worker is split out later. A multi-module Maven reactor would add structure without a second deployable.

### 5.1 Request paths

**Application write** (`POST /api/patients`):
DTO → Bean Validation → mapper to HAPI Patient → US Core validation → DAO create → audit → response envelope with the logical id.

**FHIR write** (`POST /fhir/Patient`):
HAPI parses JSON or XML → interceptor runs scope check and validator → DAO → OperationOutcome or the created resource. Interceptor writes the audit event.

**EHR read**:
Load connection → refresh access token when a refresh token exists and expiry is near → `IGenericClient` with bearer auth → parse Bundle → validate → local transaction.

### 5.2 Cross-cutting

- Global handler for `/api` turns exceptions into RFC 9457 `ProblemDetail`.
- FHIR errors stay OperationOutcome. They are not wrapped in the application envelope. Wrapping them would break FHIR clients.
- Correlation id filter. MDC key `correlationId`.
- Clock is injected so token expiry tests do not sleep.

## 6. Frontend architecture

Built in Phase 4 as a separate Angular 19 workspace. Standalone components, lazy routes, Angular Material, SCSS.

```mermaid
flowchart TB
  shell[App shell and nav]
  auth[Auth feature OIDC PKCE]
  dash[Dashboard feature]
  patients[Patient feature]
  clinical[Clinical features lazy]
  smartUi[SMART connect feature]
  admin[Users and audit lazy]

  shell --> auth
  shell --> dash
  shell --> patients
  shell --> clinical
  shell --> smartUi
  shell --> admin

  patients --> apiLayer[HttpClient plus interceptors]
  clinical --> apiLayer
  dash --> apiLayer
  smartUi --> apiLayer
  apiLayer --> backend[/api and SMART start endpoints]
```

Route layout:

| Path | Feature | Load |
| --- | --- | --- |
| `/dashboard` | Counts, recent activity | Lazy |
| `/patients` | Search, register, chart | Lazy |
| `/practitioners` | Directory | Lazy |
| `/organizations` | Directory | Lazy |
| `/encounters` | List and detail | Lazy |
| `/observations` | List and detail | Lazy |
| `/medications` | MedicationRequest list | Lazy |
| `/allergies` | Allergy list | Lazy |
| `/reports` | DiagnosticReport list | Lazy |
| `/appointments` | Schedule list | Lazy |
| `/connections` | SMART connections and import jobs | Lazy |
| `/admin/users` | Role visibility | Lazy |
| `/admin/audit` | Audit search | Lazy |

State rules, applied when the frontend is built:

| Need | Choice |
| --- | --- |
| Form field state, table page index, open panel | Angular Signals |
| HTTP streams, cancellation, debounce, multi-call fan-in | RxJS |
| Patient typeahead | `debounceTime` + `distinctUntilChanged` + `switchMap` so a newer query cancels the previous one |
| Dashboard cards that load together | `forkJoin` |
| Reference data reused across a chart | `shareReplay` |
| Destroy | `takeUntilDestroyed` |

Signals own synchronous view state. RxJS owns time, cancellation, and HTTP. Mixing them inside one patient-search pipeline is avoided: the search stays an Observable until the component writes the result into a signal.

Patient registration is a reactive form (nested address group, identifier FormArray, cross-field and async MRN check).
A small template-driven form is reserved for the audit date filter, where the form is a single independent action and does not map to a FHIR resource.
The write-up that explains that split ships with the form module, not before the form exists.

Tables are server-paged. Query params are `page`, `size`, `sort`, plus resource filters. Virtual scroll is used only after a paged API is in place, for panels that still render a long local list such as an import preview.

## 7. FHIR resource relationships

US Core profile names are the validation target. Cardinality below is the relationship this application enforces, which is tighter than the base specification where the use case needs it.

```mermaid
flowchart TB
  patient[Patient]
  practitioner[Practitioner]
  role[PractitionerRole]
  org[Organization]
  encounter[Encounter]
  obs[Observation]
  condition[Condition]
  med[MedicationRequest]
  allergy[AllergyIntolerance]
  report[DiagnosticReport]
  procedure[Procedure]
  appointment[Appointment]
  provenance[Provenance]

  org --> role
  practitioner --> role
  patient --> encounter
  patient --> obs
  patient --> condition
  patient --> med
  patient --> allergy
  patient --> report
  patient --> procedure
  patient --> appointment
  encounter --> obs
  encounter --> condition
  encounter --> procedure
  practitioner --> encounter
  practitioner --> med
  org --> encounter
  org --> patient
  report --> obs
  provenance --> patient
```

| From | Reference | Meaning in Harborline |
| --- | --- | --- |
| Encounter.subject | Patient | The person this visit is about. Required on create. |
| Encounter.participant | Practitioner | Who attended. |
| Encounter.serviceProvider | Organization | Harborline site or the source facility. |
| Observation.subject | Patient | Required. |
| Observation.encounter | Encounter | Set when the value was taken during a Harborline encounter. |
| Condition.subject | Patient | Problem or diagnosis. |
| Condition.encounter | Encounter | Set for encounter diagnoses. |
| MedicationRequest.subject | Patient | Required. |
| MedicationRequest.requester | Practitioner | Required for locally authored orders. |
| AllergyIntolerance.patient | Patient | Required. |
| DiagnosticReport.subject | Patient | Required. |
| DiagnosticReport.result | Observation | Lab or note results already stored. |
| Procedure.subject | Patient | Required. |
| Procedure.encounter | Encounter | Optional. |
| Appointment.participant | Patient, Practitioner | At least one Patient actor. |
| PractitionerRole | Practitioner, Organization | Supporting. Required before a practitioner is scheduled at a site. |
| Provenance.target | Any imported resource | Written by the SMART import service. |
| Patient.managingOrganization | Organization | Optional. |
| Patient.generalPractitioner | Practitioner or Organization | Optional. |

Identifier systems (logical ids are server-assigned and are not MRNs):

| Identifier | System URI |
| --- | --- |
| Harborline MRN | `https://fhir.harborline.example/identifier/mrn` |
| National provider identifier | `http://hl7.org/fhir/sid/us-npi` |
| Organization NPI or tax id | NPI uses the same NPI system. Tax id uses `urn:oid:2.16.840.1.113883.4.4` only when a registrar enters one. |

Imported EHR identifiers stay on the resource with the source system URI. Harborline does not rewrite them into its MRN system.

## 8. SMART on FHIR

### 8.1 Two different OAuth conversations

| Conversation | User | Authorization server | Audience |
| --- | --- | --- | --- |
| Staff login | Maria | Keycloak | Harborline `/api` and `/fhir` |
| Chart import or EHR launch | Maria, at the EHR | Epic, Oracle Health, or another SMART server | That EHR's FHIR base |

Putting both behind one authorize URL would hide the EHR's consent screen and would break SMART discovery. They stay separate.

### 8.2 Staff login

1. Angular generates PKCE `code_verifier` and `code_challenge` (S256).
2. Browser goes to Keycloak authorize with `response_type=code`, `scope=openid profile`, and the Harborline client id.
3. Keycloak redirects to the Angular callback with `code`.
4. Angular exchanges the code at Keycloak with the verifier. A public client is the default so the SPA holds no secret.
5. Angular calls `/api` with the access token. An interceptor attaches it. On 401, one refresh attempt runs, then the user returns to sign-in.

### 8.3 Outbound SMART (Harborline as the client)

```mermaid
sequenceDiagram
  participant UI as Angular
  participant API as Harborline API
  participant EHR as EHR authorization server
  participant FHIR as EHR FHIR

  UI->>API: POST /api/smart/launches
  API->>EHR: GET .well-known/smart-configuration
  API-->>UI: authorize URL and state
  UI->>EHR: authorization code plus PKCE
  EHR-->>UI: redirect with code
  UI->>API: POST /api/smart/launches/callback
  API->>EHR: token request with code_verifier
  EHR-->>API: access_token, optional refresh_token, patient, scope
  API->>FHIR: GET resources with Bearer token
  FHIR-->>API: Bundles
  API->>API: validate and transaction import
  API-->>UI: import job result
```

Supported launch styles:

| Style | When |
| --- | --- |
| Standalone launch | Maria starts the connection from Harborline. Scopes include `launch/patient` when the EHR must let her pick the patient. |
| EHR launch | The EHR opens Harborline with `iss` and `launch`. The token request sends the launch id. Context comes back as `patient` and optional `encounter`. |

Connection profiles are data, not vendor `if` blocks scattered through services:

| Profile | What differs |
| --- | --- |
| `epic` | Issuer and FHIR base from configuration. Epic's standalone and EHR-launch URLs come from discovery, with an optional override when a tenant publishes a non-standard base. |
| `oracle-health` | Same discovery path. Oracle Health tenant id is configuration. |
| `generic-smart` | Any server that publishes SMART configuration and accepts authorization code + PKCE. |

Requested scopes for a full chart import (sent only if the discovered server advertises them):

```text
launch/patient openid fhirUser offline_access
patient/Patient.rs
patient/Observation.rs
patient/Condition.rs
patient/MedicationRequest.rs
patient/AllergyIntolerance.rs
patient/Encounter.rs
patient/DiagnosticReport.rs
patient/Procedure.rs
patient/Appointment.rs
```

`offline_access` is requested and ignored when the server does not issue a refresh token.
User-level scopes (`user/Patient.rs` and the matching clinical types) are used when a clinician searches across patients at the EHR rather than inside one launch patient.
The import service refuses a search that is wider than the granted scope.

### 8.4 Harborline as a SMART resource server

`GET /.well-known/smart-configuration` publishes:

- `authorization_endpoint` and `token_endpoint` from the configured Keycloak realm
- `issuer`
- `jwks_uri`
- `scopes_supported` for the patient and user scopes listed above, plus `openid`, `fhirUser`, `launch`, `launch/patient`
- `response_types_supported`: `code`
- `code_challenge_methods_supported`: `S256`
- `capabilities`: `launch-standalone`, `client-public`, `permission-patient`, `permission-user`, `sso-openid-connect`

Patient compartment: a token whose scope is `patient/*.rs` and whose `patient` claim is `123` may read and search only resources in that compartment.
A `user/*.rs` or `user/*.cruds` scope is further limited by the Keycloak role. A registrar with a user scope still cannot write MedicationRequest.

Launch context for apps that launch against Harborline is stored in schema `app` and returned from the token custom claim mapper (`patient`, `encounter`). The mapper is configuration in Keycloak, documented in the backend setup notes when security is implemented.

## 9. Database design

PostgreSQL 16. One instance, two schemas.

| Schema | Owner | Contents |
| --- | --- | --- |
| `fhir` | HAPI FHIR JPA | Resource tables, indexes, search params, tags. Generated and migrated by HAPI. Application code does not add columns here. |
| `app` | Harborline Flyway | Users mirror, audit, SMART connections, tokens, import jobs. |

HAPI's schema is the FHIR persistence strategy. Hand-maintained copies of Patient columns would drift from the resources the validator accepts.

### 9.1 Application schema

```mermaid
erDiagram
  APP_USER ||--o{ AUDIT_EVENT : performs
  APP_USER ||--o{ SMART_CONNECTION : owns
  SMART_CONNECTION ||--o{ SMART_TOKEN : issues
  SMART_CONNECTION ||--o{ IMPORT_JOB : runs
  IMPORT_JOB ||--o{ IMPORT_JOB_ITEM : contains

  APP_USER {
    uuid id
    string keycloak_sub
    string display_name
    timestamptz created_at
  }
  AUDIT_EVENT {
    uuid id
    uuid actor_id
    string action
    string resource_type
    string resource_id
    string outcome
    string correlation_id
    timestamptz occurred_at
  }
  SMART_CONNECTION {
    uuid id
    uuid owner_id
    string vendor
    string issuer
    string fhir_base_url
    string client_id
    string status
  }
  SMART_TOKEN {
    uuid id
    uuid connection_id
    bytea access_token_cipher
    bytea refresh_token_cipher
    string scope
    string patient_context
    string encounter_context
    timestamptz access_expires_at
  }
  IMPORT_JOB {
    uuid id
    uuid connection_id
    string local_patient_id
    string remote_patient_id
    string status
    timestamptz started_at
  }
  IMPORT_JOB_ITEM {
    uuid id
    uuid job_id
    string resource_type
    string outcome
    string diagnostics
  }
```

`display_name` on `APP_USER` is the Keycloak preferred username for the admin screen, not a copy of the FHIR Patient.
`SMART_CONNECTION.client_id` is an identifier, not a secret. Confidential-client secrets stay in the environment, keyed by connection id.
`diagnostics` on an import item may contain an OperationOutcome issue code and expression. It must not contain the resource body.

Indexes:

| Table | Index | Purpose |
| --- | --- | --- |
| `audit_event` | `(occurred_at desc)`, `(actor_id, occurred_at desc)`, `(resource_type, resource_id)` | Auditor screens and chart access history |
| `smart_token` | unique `(connection_id)` | One active token row per connection |
| `import_job` | `(connection_id, started_at desc)` | Connection history |
| `app_user` | unique `(keycloak_sub)` | Resolve the actor on each request |

HAPI search indexes cover Patient `family`, `birthdate`, `identifier`, and the standard search params for the other types. Extra custom search params are added only when a screen cannot be served by a standard param.

### 9.2 What is not stored

- Passwords.
- Raw access or refresh tokens.
- EHR client secrets.
- Clinical values in `app` tables or in application logs.
- Social Security numbers. The registration form does not ask for one.

## 10. API design summary

Full contracts, status codes, and sample payloads are in `API_DOCUMENTATION.md`.

| Surface | Base | Success body | Error body |
| --- | --- | --- | --- |
| Application | `/api` | `{ "data", "meta" }` | RFC 9457 ProblemDetail |
| FHIR | `/fhir` | Resource or Bundle | OperationOutcome |
| Discovery | `/.well-known/smart-configuration` | SMART configuration JSON | ProblemDetail |

Application list query: `page` (0-based), `size` (default 20, max 100), `sort` (repeatable `field,asc|desc`).
FHIR list query: `_count`, `_sort`, Bundle `link` entries, plus each resource's search parameters.

Application endpoints requested for the first slice, plus the rest of the resources so the contract is complete:

| Resource | Application API | FHIR API |
| --- | --- | --- |
| Patient | `POST GET PUT DELETE /api/patients` | `/fhir/Patient` |
| Observation | `POST GET /api/observations` | `/fhir/Observation` |
| Encounter | `POST GET /api/encounters` | `/fhir/Encounter` |
| Practitioner | `POST GET PUT /api/practitioners` | `/fhir/Practitioner` |
| Organization | `POST GET PUT /api/organizations` | `/fhir/Organization` |
| Condition | `POST GET PUT /api/conditions` | `/fhir/Condition` |
| MedicationRequest | `POST GET PUT /api/medication-requests` | `/fhir/MedicationRequest` |
| AllergyIntolerance | `POST GET PUT /api/allergy-intolerances` | `/fhir/AllergyIntolerance` |
| DiagnosticReport | `POST GET /api/diagnostic-reports` | `/fhir/DiagnosticReport` |
| Procedure | `POST GET /api/procedures` | `/fhir/Procedure` |
| Appointment | `POST GET PUT /api/appointments` | `/fhir/Appointment` |

`GET` on a collection and `GET` on `/{id}` exist for every application resource above.
`PUT` is included where the resource is corrected in place.
`DELETE` is only Patient, and only for `ADMIN`.

Filters shared by the clinical lists: `patient` (logical id), `status` where the resource has a status, `date` or a resource-specific date param (`date`, `authoredon`, `onset-date`). Exact names are in the API document and match FHIR search param names so the mapper stays thin.

## 11. Security design

| Control | Implementation |
| --- | --- |
| Authentication | OAuth 2.0 / OIDC, authorization code, PKCE, Keycloak JWKS validation |
| Authorization | Keycloak roles on `/api`. SMART scopes plus patient compartment on `/fhir` |
| Audit | `audit_event` row and a PHI-safe log line on read and write of every clinical resource |
| Transport | TLS at the reverse proxy in the AWS design. HSTS on that proxy. |
| Secrets | Env vars locally, Secrets Manager in AWS. Token encryption key rotated by replacing the key id; cipher text stores the key id. |
| Input | Bean Validation on DTOs. HAPI parser limits. US Core validator on write. |
| Session | Access token lifetime follows Keycloak (target 5 to 15 minutes). Refresh rotation follows the IdP. |
| Logging | Token and Authorization header filters. Body logging disabled on clinical routes. |
| Dependencies | Maven and npm lockfiles. No credential defaults in Compose beyond local-only dev passwords that are obviously local (`change-me-local`). |

Local dev passwords are allowed only in `docker-compose.yml` for Keycloak and PostgreSQL, with a comment that they are local. They are not reused in any other profile.

## 12. Testing strategy (executed in Phase 2, defined now)

| Test | Proves |
| --- | --- |
| Mapper unit tests | A registration DTO becomes a US Core Patient with MRN, name, birth date, address |
| Validator tests | A Patient missing a required US Core element fails with a stable issue code |
| Scope unit tests | `patient/Observation.rs` cannot create an Observation and cannot read another patient's data |
| `@WebMvcTest` | `/api/patients` envelope, 400, 401, 403 |
| Testcontainers | Create Patient, search by family and birth date, audit row written |
| SMART client test | Discovery document parsed. Token response with and without refresh token handled. HTTP fixture, not a live EHR |
| FHIR Bundle test | Transaction with Patient and Observation commits together; a bad Observation rolls the transaction back |

Frontend tests are defined in Phase 4: component, service, reactive form, interceptor, and a RxJS marble test for the patient search pipeline.

## 13. Deployment shape (designed now, built in Phase 6)

| Environment | Shape |
| --- | --- |
| Local | Docker Compose: PostgreSQL, Keycloak, backend, optional frontend nginx. HTTP. |
| CI | Jenkins pipeline: backend test with Testcontainers, frontend unit tests, image build. No deploy to a hospital network from this repo's first pipeline. |
| AWS | VPC, private subnets for PostgreSQL and the jar (ECS or Elastic Beanstalk — pick one at Phase 6, default ECS Fargate). Public ALB with TLS. Keycloak on ECS or a managed IdP if one is introduced. Secrets Manager. CloudWatch logs with the same PHI filter. No public database. |

Redis, if Phase 5 justifies it, sits in the private subnet as ElastiCache.

## 14. Folder structure

```text
D:\Rupali\p
  ARCHITECTURE.md
  API_DOCUMENTATION.md
  PROJECT_PROGRESS.md
  docker-compose.yml                 Phase 2
  postman\
    harborline.postman_collection.json
    harborline.local.postman_environment.json
  healthcare-fhir-backend\
    pom.xml
    Dockerfile
    src\main\java\com\harborline\carelink\
      CarelinkApplication.java
      common\                        envelope, errors, correlation id
      security\                      JWT, method security, PHI log filter
      audit\
      fhir\                          HAPI server, validator, paging, parsers
      smart\                         discovery, PKCE, token store, import
      patient\
      practitioner\
      organization\
      encounter\
      observation\
      condition\
      medicationrequest\
      allergyintolerance\
      diagnosticreport\
      procedure\
      appointment\
    src\main\resources\
      application.yml
      application-local.yml          placeholders only
      db\migration\                  Flyway for schema app
    src\test\java\...
  healthcare-fhir-frontend\          Phase 4
    src\app\
      core\                          interceptors, auth, error, api types
      shared\                        data table, validators
      features\
        dashboard\
        patients\
        practitioners\
        organizations\
        encounters\
        observations\
        medications\
        allergies\
        reports\
        appointments\
        connections\
        admin\
  jenkins\Jenkinsfile                 Phase 6
  deploy\aws\                        Phase 6 notes and task definitions
```

Each backend feature package, once created, contains only the types that feature needs:

```text
patient\
  PatientController.java
  PatientApplicationService.java
  PatientDto.java
  PatientMapper.java
```

JPA entities appear under `audit` and `smart`, not under `patient`.

## 15. Backend stack pins (confirmed at generation time)

| Piece | Pin |
| --- | --- |
| Java | 21 |
| Spring Boot | 3.5.15 |
| HAPI FHIR | 8.12.2 R4 (JPA server, structures-r4, validation, client) |
| US Core | 6.1.0 package loaded by the validator |
| Keycloak | 26.2 |
| PostgreSQL | 16 |
| Flyway | Spring Boot managed (`app` schema). HAPI uses `hbm2ddl=update` on `fhir`. |
| springdoc-openapi | 2.8.9, documenting `/api` only |
| Tests | JUnit 5, Mockito, Testcontainers, MockMvc |

## 15.1 Frontend stack pins (confirmed at Phase 4)

| Piece | Pin |
| --- | --- |
| Angular | 19.2.25 |
| Angular Material / CDK | 19.2.19 |
| Angular CLI (project) | 19.2.27 |
| RxJS | 7.8 |

## 16. Approval

D1–D10 are approved. Phase 2 implements this architecture in `healthcare-fhir-backend`. Phase 4 implements the Angular dashboard in `healthcare-fhir-frontend`.
Local Compose publishes PostgreSQL on 5433 and Keycloak on 8180. The application default port is 9090.
