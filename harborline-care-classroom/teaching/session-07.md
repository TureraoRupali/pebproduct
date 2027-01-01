# Session 7 — Patients smart and dumb

**Goal:** Apply Session 2 to the patients list.

**Time:** 75 minutes

## Target files

```
features/patients/
  patients.component.ts         smart
  patients-view.component.ts    dumb
  patients-view.component.html
```

## Teacher steps

1. Smart component owns the sample array for now.
2. Dumb view receives `patients`.
3. Keep the dashboard architecture untouched. Students should see the same pattern twice.

## Checkpoint

- Patients route loads the smart component
- View draws the table from input
- Students can point to the matching dashboard files

## Homework

Write a 5-line comparison: dashboard smart/dumb vs patients smart/dumb.
