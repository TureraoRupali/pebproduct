# Session 3 — Model

**Goal:** Students replace loose sample objects with typed patient dashboard models.

**Time:** 75 minutes  
**Start from:** Session 2 smart/dumb split.

## Teacher steps

1. Create `src/app/models/dashboard.models.ts`.
2. Add small interfaces only:

```ts
export interface DashboardMetric {
  label: string;
  value: number;
  route?: string;
}

export interface PatientRow {
  mrn: string;
  name: string;
  birthDate: string;
  gender: 'female' | 'male' | 'other' | 'unknown';
}

export interface DashboardState {
  metrics: DashboardMetric[];
  patients: PatientRow[];
}
```

3. Type the smart component sample object as `DashboardState`.
4. Type the dumb component input as `DashboardState`.
5. Habit: if the template needs a field, the model must name it.

## Why this session exists

Beginners often jump from HTML to HTTP. The model is the contract between view, facade, and service.

## Checkpoint

- No `any` in dashboard files
- Template uses model fields only
- Gender is a union, not a free string

## Homework

Ask students why `loading` can wait until data is async.
