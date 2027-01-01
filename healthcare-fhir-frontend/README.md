# Harborline Care Link frontend

Angular 19 dashboard for Harborline Care Link. Staff sign in with Keycloak using authorization code and PKCE. Local debugging calls the backend API directly. `src/environments/environment.ts` sets `apiBase` to `http://localhost:9090`.

## Dashboard architecture

The existing Angular project is organized into four dashboard layers:

- `src/app/domain/dashboard.models.ts`: typed dashboard read models and view state.
- `src/app/infra/dashboard-api.service.ts`: `GET /api/dashboard/overview` and appointment check-in.
- `src/app/application/dashboard.store.ts`: route-scoped loading, refresh and check-in state. It starts with the dashboard, stops on leave, refreshes after FHIR events (debounced) and every 30 seconds.
- `src/app/features/dashboard/dashboard.component.ts`: smart container; `dashboard-view.component.*`: presentational view with input state and output actions.

Appointments use the same slice: `domain/appointment.models.ts`, `infra/appointment-api.service.ts`, and `application/appointments.store.ts`. List screens page on the server. The view uses backend data only. It shows an unavailable total as a dash, keeps empty states explicit, and displays the actual event connection status. Run with `npm start`; use `npm run build` for a production build.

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
