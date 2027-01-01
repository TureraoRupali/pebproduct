# Session 4 — Service

**Goal:** Students move sample patient data out of the component and into a service.

**Time:** 90 minutes  
**Start from:** Session 3 models.

## Teacher steps

1. Generate `DashboardService` with `providedIn: 'root'`.
2. Service method:

```ts
getDashboard(): DashboardState {
  return { metrics: [...], patients: [...] };
}
```

3. Smart component calls the service and stores the result.
4. Dumb view stays unchanged.
5. Optional: return RxJS `of(...)` so students see Observable without HTTP yet.

## Teaching point

A service owns data access. A component should not keep the clinic’s sample patient list.

## Still no backend

Stay on sample data. The full Harborline API can wait until the class understands the layers.

## Checkpoint

- Sample patients live in the service
- Smart component asks the service
- Dumb component still only renders input

## Homework

Add one new sample patient in the service only. Confirm the table updates with no HTML change.
