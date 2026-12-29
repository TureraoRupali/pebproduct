# Harborline Care Link — API contracts

Phase 2 implementation. The Spring Boot backend in `healthcare-fhir-backend` serves these contracts.
Swagger UI is at `/swagger-ui.html`. The generated OpenAPI document is `healthcare-fhir-backend/docs/openapi.json`. The Postman collection is `postman/harborline.postman_collection.json`.
When implementation and this document disagree, fix the code or update this document in the same module. Do not leave them drifted.

Base URLs (local). Default port is 9090 (`SERVER_PORT`).

| Surface | URL |
| --- | --- |
| Application API | `http://localhost:9090/api` |
| FHIR R4 | `http://localhost:9090/fhir` |
| SMART configuration | `http://localhost:9090/.well-known/smart-configuration` |
| OpenAPI | `http://localhost:9090/v3/api-docs` |
| Swagger UI | `http://localhost:9090/swagger-ui.html` |

Authentication: `Authorization: Bearer <access_token>` on every route except SMART configuration, actuator health, and the OpenAPI document.
Health may be opened on a management port in deployed environments. It returns no PHI.

## 1. Application response envelope

Collection:

```json
{
  "data": [],
  "meta": {
    "page": 0,
    "size": 20,
    "totalElements": 1,
    "totalPages": 1,
    "sort": ["family,asc"]
  }
}
```

Single resource: the same shape with `data` as an object and `meta` omitted.
Write responses return the representation after validation and persistence, including the server logical id.

List query parameters on every collection:

| Param | Rule |
| --- | --- |
| `page` | 0-based. Default 0. |
| `size` | Default 20. Maximum 100. |
| `sort` | Repeatable. Form `field,asc` or `field,desc`. Unknown fields return 400. |
| `patient` | FHIR logical id of the Patient, on every clinical collection except Patient, Practitioner, and Organization. |

Date filters use a single FHIR-style value: `eq`, `gt`, `ge`, `lt`, `le`, or `sa` prefix plus an ISO date. Example: `date=ge2026-01-01`.

## 2. Application errors (RFC 9457)

`Content-Type: application/problem+json`

```json
{
  "type": "https://fhir.harborline.example/problems/validation",
  "title": "Validation failed",
  "status": 400,
  "detail": "Patient.birthDate is required for US Core Patient.",
  "instance": "/api/patients",
  "correlationId": "8f0c1c3e-6b1a-4d0e-9c2a-1a9e0b7d4f11",
  "issues": [
    {
      "severity": "error",
      "code": "required",
      "expression": "Patient.birthDate"
    }
  ]
}
```

| HTTP | type slug | When |
| --- | --- | --- |
| 400 | `validation` | Bean Validation or US Core validation failed |
| 400 | `bad-request` | Malformed JSON, unknown sort field, bad date prefix |
| 401 | `unauthorized` | Missing or expired token |
| 403 | `forbidden` | Role or SMART scope does not allow the action |
| 404 | `not-found` | Logical id does not exist in the local store |
| 409 | `conflict` | Duplicate MRN on create, or version conflict on update |
| 422 | `fhir-reference` | Referenced Patient, Encounter, or Practitioner does not exist locally |
| 502 | `ehr-unavailable` | SMART token endpoint or EHR FHIR call failed. Body contains no token and no EHR payload. |

`PUT` uses FHIR versioning. The client sends the current `meta.versionId`. A mismatch returns 409.
Stack traces are not part of the body.

## 3. FHIR surface

Standard HAPI FHIR R4 REST. JSON is the default. XML is accepted and returned when `Accept` or `Content-Type` is `application/fhir+xml`.

| Operation | Method and path |
| --- | --- |
| Read | `GET /fhir/{Type}/{id}` |
| Search | `GET /fhir/{Type}?...` |
| Create | `POST /fhir/{Type}` |
| Update | `PUT /fhir/{Type}/{id}` |
| Delete | `DELETE /fhir/Patient/{id}` for `ADMIN` only. Other types reject DELETE with an OperationOutcome. |
| Transaction or batch | `POST /fhir` with a Bundle of type `transaction` or `batch` |
| Capability | `GET /fhir/metadata` |

Search responses are Bundles of type `searchset` with `link` relations `self`, `next`, and `previous`.
Paging uses `_count` (default 20, max 100) and `_offset`. Sort uses `_sort`.

Failed FHIR calls return OperationOutcome:

```json
{
  "resourceType": "OperationOutcome",
  "issue": [
    {
      "severity": "error",
      "code": "processing",
      "diagnostics": "Patient compartment does not include Observation/55",
      "expression": ["Observation.subject"]
    }
  ]
}
```

### 3.1 Search parameters the UI relies on

| Type | Parameters |
| --- | --- |
| Patient | `name`, `family`, `given`, `birthdate`, `gender`, `identifier`, `phone`, `email`, `_id`, `_lastUpdated` |
| Practitioner | `name`, `identifier`, `_id` |
| Organization | `name`, `identifier`, `address` |
| PractitionerRole | `practitioner`, `organization` |
| Encounter | `patient`, `status`, `date`, `type`, `practitioner` |
| Observation | `patient`, `encounter`, `status`, `category`, `code`, `date` |
| Condition | `patient`, `encounter`, `clinical-status`, `code`, `onset-date` |
| MedicationRequest | `patient`, `status`, `intent`, `authoredon` |
| AllergyIntolerance | `patient`, `clinical-status` |
| DiagnosticReport | `patient`, `status`, `category`, `date`, `code` |
| Procedure | `patient`, `encounter`, `status`, `date`, `code` |
| Appointment | `patient`, `practitioner`, `status`, `date` |

## 4. Application endpoints

Common headers: `Authorization`, `Accept: application/json`, `X-Correlation-Id` optional (server generates one when absent).

### 4.1 Patient

| Method | Path | Roles |
| --- | --- | --- |
| POST | `/api/patients` | `REGISTRAR`, `CARE_COORDINATOR`, `ADMIN` |
| GET | `/api/patients` | any authenticated staff role |
| GET | `/api/patients/{id}` | staff, or `PATIENT` when `{id}` is the token patient |
| PUT | `/api/patients/{id}` | `REGISTRAR`, `CARE_COORDINATOR`, `ADMIN` |
| DELETE | `/api/patients/{id}` | `ADMIN` |

Create body:

```json
{
  "mrn": "HL-100245",
  "familyName": "Okonkwo",
  "givenName": "James",
  "birthDate": "1958-04-02",
  "gender": "male",
  "phone": "617-555-0148",
  "email": "james.okonkwo@example.com",
  "address": {
    "line": ["18 Harbor Street"],
    "city": "Boston",
    "state": "MA",
    "postalCode": "02115",
    "country": "US"
  }
}
```

`gender` is a FHIR administrative gender: `male`, `female`, `other`, `unknown`.
`mrn` is unique inside the Harborline MRN system. A duplicate returns 409.

Filters: `family`, `given`, `birthdate`, `gender`, `identifier`, `phone`, `email`, plus paging.

Sort fields: `family`, `birthdate`, `_lastUpdated`.

`data` for a patient adds server fields:

```json
{
  "id": "pat-100245",
  "versionId": "1",
  "mrn": "HL-100245",
  "familyName": "Okonkwo",
  "givenName": "James",
  "birthDate": "1958-04-02",
  "gender": "male",
  "phone": "617-555-0148",
  "email": "james.okonkwo@example.com",
  "address": {
    "line": ["18 Harbor Street"],
    "city": "Boston",
    "state": "MA",
    "postalCode": "02115",
    "country": "US"
  }
}
```

### 4.2 Observation

| Method | Path | Roles |
| --- | --- | --- |
| POST | `/api/observations` | `CLINICIAN`, `CARE_COORDINATOR` |
| GET | `/api/observations` | staff with read access |
| GET | `/api/observations/{id}` | staff with read access, compartment-checked for patient tokens |

Create body (blood pressure panel, US Core vital signs):

```json
{
  "patientId": "pat-100245",
  "encounterId": "enc-5001",
  "status": "final",
  "category": "vital-signs",
  "code": {
    "system": "http://loinc.org",
    "code": "85354-9",
    "display": "Blood pressure panel"
  },
  "effectiveDateTime": "2026-12-24T14:10:00-05:00",
  "components": [
    {
      "code": { "system": "http://loinc.org", "code": "8480-6", "display": "Systolic blood pressure" },
      "value": 138,
      "unit": "mmHg"
    },
    {
      "code": { "system": "http://loinc.org", "code": "8462-4", "display": "Diastolic blood pressure" },
      "value": 82,
      "unit": "mmHg"
    }
  ]
}
```

Filters: `patient`, `encounter`, `status`, `category`, `code`, `date`.
Sort fields: `date`, `status`, `_lastUpdated`.

### 4.3 Encounter

| Method | Path | Roles |
| --- | --- | --- |
| POST | `/api/encounters` | `CLINICIAN`, `CARE_COORDINATOR` |
| GET | `/api/encounters` | staff with read access |
| GET | `/api/encounters/{id}` | staff with read access |

Create body:

```json
{
  "patientId": "pat-100245",
  "status": "finished",
  "classCode": "AMB",
  "type": {
    "system": "http://snomed.info/sct",
    "code": "185389009",
    "display": "Follow-up visit"
  },
  "periodStart": "2026-12-24T14:00:00-05:00",
  "periodEnd": "2026-12-24T14:40:00-05:00",
  "practitionerId": "pra-42",
  "organizationId": "org-1",
  "reason": "Post-discharge care coordination"
}
```

`classCode` uses ActCode. `AMB` is ambulatory. `IMP` is inpatient. The local care-management touch uses `AMB`.
Filters: `patient`, `status`, `date`, `type`, `practitioner`.
Sort fields: `date`, `status`.

### 4.4 Remaining application resources

Same envelope, paging, and error model. Create bodies carry coded values as `{ system, code, display }` and references as logical ids.

| Method | Path | Required fields | Filters | Sort |
| --- | --- | --- | --- | --- |
| POST GET PUT | `/api/practitioners` | `familyName`, `givenName`, `npi` | `name`, `identifier` | `family` |
| GET | `/api/practitioners/{id}` | | | |
| POST GET PUT | `/api/organizations` | `name` | `name`, `identifier` | `name` |
| GET | `/api/organizations/{id}` | | | |
| POST GET PUT | `/api/practitioner-roles` | `practitionerId`, `organizationId` | `practitioner`, `organization` | `_lastUpdated` |
| GET | `/api/practitioner-roles/{id}` | | | |
| POST GET PUT | `/api/conditions` | `patientId`, `clinicalStatus`, `code` | `patient`, `clinical-status`, `code`, `onset-date` | `onset-date` |
| GET | `/api/conditions/{id}` | | | |
| POST GET PUT | `/api/medication-requests` | `patientId`, `status`, `intent`, `medication`, `requesterId` | `patient`, `status`, `intent`, `authoredon` | `authoredon` |
| GET | `/api/medication-requests/{id}` | | | |
| POST GET PUT | `/api/allergy-intolerances` | `patientId`, `clinicalStatus`, `code` | `patient`, `clinical-status` | `_lastUpdated` |
| GET | `/api/allergy-intolerances/{id}` | | | |
| POST GET | `/api/diagnostic-reports` | `patientId`, `status`, `code`, `effectiveDateTime` | `patient`, `status`, `category`, `date`, `code` | `date` |
| GET | `/api/diagnostic-reports/{id}` | | | |
| POST GET | `/api/procedures` | `patientId`, `status`, `code` | `patient`, `status`, `date`, `code` | `date` |
| GET | `/api/procedures/{id}` | | | |
| POST GET PUT | `/api/appointments` | `status`, `start`, `end`, `patientId`, `practitionerId` | `patient`, `practitioner`, `status`, `date` | `date` |
| GET | `/api/appointments/{id}` | | | |
| POST | `/api/appointments/{id}/check-in` | | | |
| POST GET | `/api/coverages` | `patientId`, `status`, `payerName`, `memberId` | `patient` | `_lastUpdated` |
| GET | `/api/coverages/{id}` | | | |
| POST GET | `/api/eligibility-checks` | `patientId` | `patient` | |
| POST GET | `/api/prior-authorizations` | `patientId`, `serviceCode`, `serviceDisplay` | `patient` | |
| GET | `/api/events` | SSE stream of FHIR writes | | |

Appointment `status` uses the FHIR value set (`proposed`, `pending`, `booked`, `arrived`, `fulfilled`, `cancelled`, `noshow`).
Check-in sets the appointment to `arrived` and opens an ambulatory Encounter.
Coverage, eligibility, and prior authorization use a local payer simulation. They write FHIR Coverage, CoverageEligibilityRequest, CoverageEligibilityResponse, Claim (`use=preauthorization`), and ClaimResponse. This is not a live X12 or Da Vinci PAS connection.
`GET /api/events` is a Server-Sent Events stream. Authenticate with a Bearer token. Browser clients should use `fetch` streaming because `EventSource` cannot send Authorization.
MedicationRequest `intent` for a local record is `order`. `status` starts at `active` or `draft`.

Write roles: clinicians and care coordinators for clinical resources. Registrars may write Practitioner, Organization, Appointment, and Coverage. Auditors read audit only.

### 4.5 SMART and audit

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/smart/connections` | List configured EHR connections for the caller |
| POST | `/api/smart/connections` | Register issuer, FHIR base, vendor profile, client id. No secret in the body. |
| POST | `/api/smart/launches` | Body `{ "connectionId", "launchStyle" }`. Returns `{ "authorizationUrl", "state" }`. |
| POST | `/api/smart/launches/callback` | Body `{ "state", "code" }`. Exchanges the code and stores the encrypted token. |
| POST | `/api/smart/imports` | Body `{ "connectionId", "localPatientId" }`. Runs a scoped import. Returns the job. |
| GET | `/api/smart/imports/{id}` | Job plus per-type outcomes |
| GET | `/api/audit-events` | Filters `actor`, `resourceType`, `resourceId`, `from`, `to`. Auditor and admin. |

`POST /api/smart/connections` example:

```json
{
  "vendor": "epic",
  "displayName": "Regional Hospital",
  "issuer": "https://fhir.epic.example/oauth2",
  "fhirBaseUrl": "https://fhir.epic.example/api/FHIR/R4",
  "clientId": "${EPIC_CLIENT_ID}"
}
```

The literal above is documentation. The running API takes the client id value. Secrets are not a field on this resource.

## 5. Sample FHIR JSON

These are the payloads `/fhir/{Type}` accepts on create, minus server-assigned `id` and `meta`.
Profiles match US Core 6.1 unless noted. Codes are illustrative and valid for the systems shown.

### 5.1 Patient

```json
{
  "resourceType": "Patient",
  "meta": { "profile": ["http://hl7.org/fhir/us/core/StructureDefinition/us-core-patient"] },
  "identifier": [
    {
      "system": "https://fhir.harborline.example/identifier/mrn",
      "value": "HL-100245"
    }
  ],
  "name": [{ "use": "official", "family": "Okonkwo", "given": ["James"] }],
  "gender": "male",
  "birthDate": "1958-04-02",
  "telecom": [
    { "system": "phone", "value": "617-555-0148", "use": "home" },
    { "system": "email", "value": "james.okonkwo@example.com" }
  ],
  "address": [
    {
      "line": ["18 Harbor Street"],
      "city": "Boston",
      "state": "MA",
      "postalCode": "02115",
      "country": "US"
    }
  ],
  "managingOrganization": { "reference": "Organization/org-1" }
}
```

### 5.2 Practitioner

```json
{
  "resourceType": "Practitioner",
  "meta": { "profile": ["http://hl7.org/fhir/us/core/StructureDefinition/us-core-practitioner"] },
  "identifier": [
    { "system": "http://hl7.org/fhir/sid/us-npi", "value": "1588667638" }
  ],
  "name": [{ "family": "Chen", "given": ["Priya"], "prefix": ["Dr."] }],
  "telecom": [{ "system": "phone", "value": "617-555-0190" }]
}
```

### 5.3 Organization

```json
{
  "resourceType": "Organization",
  "meta": { "profile": ["http://hl7.org/fhir/us/core/StructureDefinition/us-core-organization"] },
  "identifier": [
    { "system": "http://hl7.org/fhir/sid/us-npi", "value": "1497758544" }
  ],
  "active": true,
  "name": "Harborline Care Coordination",
  "telecom": [{ "system": "phone", "value": "617-555-0100" }],
  "address": [
    {
      "line": ["200 Atlantic Avenue"],
      "city": "Boston",
      "state": "MA",
      "postalCode": "02110",
      "country": "US"
    }
  ]
}
```

### 5.4 PractitionerRole (supporting)

```json
{
  "resourceType": "PractitionerRole",
  "meta": { "profile": ["http://hl7.org/fhir/us/core/StructureDefinition/us-core-practitionerrole"] },
  "practitioner": { "reference": "Practitioner/pra-42" },
  "organization": { "reference": "Organization/org-1" },
  "code": [
    {
      "coding": [
        {
          "system": "http://nucc.org/provider-taxonomy",
          "code": "163W00000X",
          "display": "Registered Nurse"
        }
      ]
    }
  ]
}
```

### 5.5 Encounter

```json
{
  "resourceType": "Encounter",
  "meta": { "profile": ["http://hl7.org/fhir/us/core/StructureDefinition/us-core-encounter"] },
  "status": "finished",
  "class": {
    "system": "http://terminology.hl7.org/CodeSystem/v3-ActCode",
    "code": "AMB",
    "display": "ambulatory"
  },
  "type": [
    {
      "coding": [
        {
          "system": "http://snomed.info/sct",
          "code": "185389009",
          "display": "Follow-up visit"
        }
      ]
    }
  ],
  "subject": { "reference": "Patient/pat-100245" },
  "participant": [
    { "individual": { "reference": "Practitioner/pra-42" } }
  ],
  "period": {
    "start": "2026-12-24T14:00:00-05:00",
    "end": "2026-12-24T14:40:00-05:00"
  },
  "reasonCode": [{ "text": "Post-discharge care coordination" }],
  "serviceProvider": { "reference": "Organization/org-1" }
}
```

### 5.6 Observation

```json
{
  "resourceType": "Observation",
  "meta": { "profile": ["http://hl7.org/fhir/us/core/StructureDefinition/us-core-blood-pressure"] },
  "status": "final",
  "category": [
    {
      "coding": [
        {
          "system": "http://terminology.hl7.org/CodeSystem/observation-category",
          "code": "vital-signs"
        }
      ]
    }
  ],
  "code": {
    "coding": [
      { "system": "http://loinc.org", "code": "85354-9", "display": "Blood pressure panel" }
    ]
  },
  "subject": { "reference": "Patient/pat-100245" },
  "encounter": { "reference": "Encounter/enc-5001" },
  "effectiveDateTime": "2026-12-24T14:10:00-05:00",
  "component": [
    {
      "code": {
        "coding": [
          { "system": "http://loinc.org", "code": "8480-6", "display": "Systolic blood pressure" }
        ]
      },
      "valueQuantity": { "value": 138, "unit": "mmHg", "system": "http://unitsofmeasure.org", "code": "mm[Hg]" }
    },
    {
      "code": {
        "coding": [
          { "system": "http://loinc.org", "code": "8462-4", "display": "Diastolic blood pressure" }
        ]
      },
      "valueQuantity": { "value": 82, "unit": "mmHg", "system": "http://unitsofmeasure.org", "code": "mm[Hg]" }
    }
  ]
}
```

### 5.7 Condition

```json
{
  "resourceType": "Condition",
  "meta": { "profile": ["http://hl7.org/fhir/us/core/StructureDefinition/us-core-condition-problems-health-concerns"] },
  "clinicalStatus": {
    "coding": [
      {
        "system": "http://terminology.hl7.org/CodeSystem/condition-clinical",
        "code": "active"
      }
    ]
  },
  "verificationStatus": {
    "coding": [
      {
        "system": "http://terminology.hl7.org/CodeSystem/condition-ver-status",
        "code": "confirmed"
      }
    ]
  },
  "category": [
    {
      "coding": [
        {
          "system": "http://terminology.hl7.org/CodeSystem/condition-category",
          "code": "problem-list-item"
        }
      ]
    }
  ],
  "code": {
    "coding": [
      {
        "system": "http://snomed.info/sct",
        "code": "38341003",
        "display": "Hypertensive disorder"
      }
    ]
  },
  "subject": { "reference": "Patient/pat-100245" },
  "onsetDateTime": "2019-06-01"
}
```

### 5.8 MedicationRequest

```json
{
  "resourceType": "MedicationRequest",
  "meta": { "profile": ["http://hl7.org/fhir/us/core/StructureDefinition/us-core-medicationrequest"] },
  "status": "active",
  "intent": "order",
  "medicationCodeableConcept": {
    "coding": [
      {
        "system": "http://www.nlm.nih.gov/research/umls/rxnorm",
        "code": "197361",
        "display": "lisinopril 10 MG Oral Tablet"
      }
    ]
  },
  "subject": { "reference": "Patient/pat-100245" },
  "authoredOn": "2026-12-20",
  "requester": { "reference": "Practitioner/pra-42" },
  "dosageInstruction": [{ "text": "Take one tablet by mouth daily" }]
}
```

### 5.9 AllergyIntolerance

```json
{
  "resourceType": "AllergyIntolerance",
  "meta": { "profile": ["http://hl7.org/fhir/us/core/StructureDefinition/us-core-allergyintolerance"] },
  "clinicalStatus": {
    "coding": [
      {
        "system": "http://terminology.hl7.org/CodeSystem/allergyintolerance-clinical",
        "code": "active"
      }
    ]
  },
  "verificationStatus": {
    "coding": [
      {
        "system": "http://terminology.hl7.org/CodeSystem/allergyintolerance-verification",
        "code": "confirmed"
      }
    ]
  },
  "code": {
    "coding": [
      {
        "system": "http://www.nlm.nih.gov/research/umls/rxnorm",
        "code": "7980",
        "display": "Penicillin G"
      }
    ]
  },
  "patient": { "reference": "Patient/pat-100245" },
  "reaction": [{ "manifestation": [{ "text": "Rash" }] }]
}
```

### 5.10 DiagnosticReport

```json
{
  "resourceType": "DiagnosticReport",
  "meta": { "profile": ["http://hl7.org/fhir/us/core/StructureDefinition/us-core-diagnosticreport-lab"] },
  "status": "final",
  "category": [
    {
      "coding": [
        {
          "system": "http://terminology.hl7.org/CodeSystem/v2-0074",
          "code": "LAB"
        }
      ]
    }
  ],
  "code": {
    "coding": [
      { "system": "http://loinc.org", "code": "24356-8", "display": "Urinalysis complete" }
    ]
  },
  "subject": { "reference": "Patient/pat-100245" },
  "encounter": { "reference": "Encounter/enc-5001" },
  "effectiveDateTime": "2026-12-23T09:12:00-05:00",
  "issued": "2026-12-23T11:05:00-05:00",
  "result": [{ "reference": "Observation/obs-ua-1" }]
}
```

### 5.11 Procedure

```json
{
  "resourceType": "Procedure",
  "meta": { "profile": ["http://hl7.org/fhir/us/core/StructureDefinition/us-core-procedure"] },
  "status": "completed",
  "code": {
    "coding": [
      {
        "system": "http://www.ama-assn.org/go/cpt",
        "code": "93000",
        "display": "Electrocardiogram, complete"
      }
    ]
  },
  "subject": { "reference": "Patient/pat-100245" },
  "encounter": { "reference": "Encounter/enc-5001" },
  "performedDateTime": "2026-12-20T08:30:00-05:00"
}
```

### 5.12 Appointment

Appointment has no US Core 6.1 profile. This payload follows FHIR R4 Appointment. Local rules: status required, start and end required, at least one participant with actor Patient.

```json
{
  "resourceType": "Appointment",
  "status": "booked",
  "serviceType": [
    {
      "coding": [
        {
          "system": "http://snomed.info/sct",
          "code": "185389009",
          "display": "Follow-up visit"
        }
      ]
    }
  ],
  "description": "Post-discharge follow-up",
  "start": "2026-12-30T10:00:00-05:00",
  "end": "2026-12-30T10:30:00-05:00",
  "participant": [
    {
      "actor": { "reference": "Patient/pat-100245" },
      "status": "accepted"
    },
    {
      "actor": { "reference": "Practitioner/pra-42" },
      "status": "accepted"
    }
  ]
}
```

### 5.13 Transaction Bundle

`POST /fhir` with `Content-Type: application/fhir+json`.
The snippet shows the shape. A real import repeats `entry` for each granted resource type.

```json
{
  "resourceType": "Bundle",
  "type": "transaction",
  "entry": [
    {
      "fullUrl": "urn:uuid:0b1c2d3e-4f50-4611-9a72-111111111111",
      "resource": { "resourceType": "Patient" },
      "request": { "method": "POST", "url": "Patient" }
    },
    {
      "resource": { "resourceType": "Observation" },
      "request": {
        "method": "POST",
        "url": "Observation",
        "ifNoneExist": "identifier=https://hospital.example/fhir/Observation|lab-88"
      }
    }
  ]
}
```

`ifNoneExist` makes a retry of the same import update-or-skip instead of duplicating the lab.
Batch Bundles use `"type": "batch"`. Entries succeed or fail independently. Transaction entries commit or roll back together.
The import service uses transaction per resource type, as described in the use case.

### 5.14 Provenance written by import

```json
{
  "resourceType": "Provenance",
  "target": [{ "reference": "Observation/obs-ua-1" }],
  "recorded": "2026-12-24T15:02:00-05:00",
  "agent": [
    {
      "type": {
        "coding": [
          {
            "system": "http://terminology.hl7.org/CodeSystem/provenance-participant-type",
            "code": "assembler"
          }
        ]
      },
      "who": { "display": "Harborline SMART import" }
    }
  ],
  "entity": [
    {
      "role": "source",
      "what": { "uri": "https://fhir.epic.example/api/FHIR/R4/Observation/e123" }
    }
  ]
}
```

## 6. SMART configuration response

`GET /.well-known/smart-configuration`

```json
{
  "issuer": "https://auth.harborline.example/realms/harborline",
  "authorization_endpoint": "https://auth.harborline.example/realms/harborline/protocol/openid-connect/auth",
  "token_endpoint": "https://auth.harborline.example/realms/harborline/protocol/openid-connect/token",
  "jwks_uri": "https://auth.harborline.example/realms/harborline/protocol/openid-connect/certs",
  "scopes_supported": [
    "openid",
    "fhirUser",
    "launch",
    "launch/patient",
    "patient/Patient.rs",
    "patient/Observation.rs",
    "user/Patient.rs",
    "user/Observation.cruds"
  ],
  "response_types_supported": ["code"],
  "code_challenge_methods_supported": ["S256"],
  "capabilities": [
    "launch-standalone",
    "client-public",
    "permission-patient",
    "permission-user",
    "sso-openid-connect"
  ]
}
```

The live document lists every scope from the architecture section, not the shortened sample above.
Issuer values are configuration. The sample host `auth.harborline.example` is documentation only.

## 7. Documentation still to generate in Phase 2

| Artifact | Produced when |
| --- | --- |
| Swagger UI from springdoc | First `/api` controller is merged |
| OpenAPI 3 JSON committed under `healthcare-fhir-backend/docs` | Patient module, then updated each module |
| Postman collection and local environment | Patient module, then updated each module |
| Backend README with run and test steps | First module that boots |

Environment file keys, values supplied by the developer, never committed with real secrets:

```text
BASE_URL=http://localhost:9090
KEYCLOAK_URL=http://localhost:8180
KEYCLOAK_REALM=harborline
KEYCLOAK_CLIENT_ID=harborline-spa
EPIC_ISSUER=
EPIC_FHIR_BASE=
EPIC_CLIENT_ID=
ORACLE_HEALTH_ISSUER=
ORACLE_HEALTH_FHIR_BASE=
ORACLE_HEALTH_CLIENT_ID=
TOKEN_ENCRYPTION_KEY=
```
