# Session 8 — Patients model, service, facade

**Goal:** Finish the patients list with the same layers as the dashboard.

**Time:** 90 minutes

## Target files

```
models/patient.models.ts
services/patient.service.ts
facades/patient.facade.ts
features/patients/patients.component.ts
features/patients/patients-view.component.ts
```

## Teacher steps

1. Model: `PatientRow` can be reused from the dashboard model or moved to a shared patient model.
2. Service returns the sample list.
3. Facade loads the list.
4. Smart component talks only to the facade.
5. Review the full path with the class:

```
Layout → Smart/Dumb → Model → Service → Facade
```

## Optional stretch

If the Harborline backend is running, replace sample service data with `GET /api/patients`. Keep that as a demo, not a beginner requirement.

## Final checkpoint

- Patient dashboard and Patients list both use model, service, facade, smart, dumb
- Students can rebuild one small list using the eight-session order

## After this course block

Next block can add search, registration, and HTTP, using the same five design steps.
