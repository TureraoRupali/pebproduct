# Harborline Care Link frontend

Angular 19 dashboard for Harborline Care Link. Staff sign in with Keycloak using authorization code and PKCE. The app calls the backend `/api` through the dev-server proxy.

## Prerequisites

- Node 20+
- Backend running on http://localhost:9090
- Keycloak running on http://localhost:8180

## Run

```powershell
cd healthcare-fhir-frontend
npm start
```

Open http://localhost:4200 and sign in as `coordinator` / `change-me-local`.

## Tests

```powershell
npm test
```

Patient registration uses a reactive form. The audit date filter is template-driven because it is a single independent action, not a FHIR resource.
