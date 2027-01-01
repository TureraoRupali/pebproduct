# Session 5 — Facade

**Goal:** Students add a dashboard facade so the smart component does not talk to the service directly.

**Time:** 90 minutes  
**Start from:** Session 4 service.

## Idea to teach

The facade is the one door for the screen:

- load patient dashboard
- refresh

The smart component calls the facade. The facade calls the service. The dumb view still only receives state.

## Target files

```
models/dashboard.models.ts
services/dashboard.service.ts
facades/dashboard.facade.ts
features/dashboard/dashboard.component.ts
features/dashboard/dashboard-view.component.ts
```

## Teacher steps

1. Create `DashboardFacade`.
2. Facade holds the current `DashboardState`.
3. `load()` asks the service and saves state.
4. Smart component uses facade methods and passes `facade.state` to the view.

For beginners, a simple class field is enough. Signals can be a stretch goal.

## Checkpoint

- Smart component has no sample arrays
- View still has no service injection
- Refresh reloads sample patients through the facade

## Homework

Draw the five boxes: View → Smart → Facade → Service → Model. Label each arrow with one method name.

This finishes the patient dashboard process. Session 6 repeats it for the patients list.
