# Session 2 — Smart component and dumb component

**Goal:** Students split the patient dashboard into a smart container and a dumb view.

**Time:** 90 minutes  
**Start from:** Session 1 layout.

## Idea to teach

- **Smart component** knows where data comes from and handles clicks.
- **Dumb component** only receives data and draws it. It talks back with events.

For Session 2 the smart component still holds sample patients in the class. The service comes later.

## Target files

```
features/dashboard/
  dashboard.component.ts          smart
  dashboard-view.component.ts     dumb
  dashboard-view.component.html
  dashboard-view.component.scss
```

## Teacher steps

1. Keep `DashboardComponent` as the route component.
2. Move the Session 1 HTML into `dashboard-view.component.html`.
3. Replace hard-coded rows with `@for` so the view draws `state`.
4. Give the view an input for the sample patient dashboard state.
5. Give the view an output for Refresh. The button still does not call a server.
6. Smart template becomes:

```html
<app-dashboard-view
  [state]="state"
  (refreshRequested)="onRefresh()" />
```

7. In the smart class, keep the four sample patients. On Refresh, set a short status message so students can see the event arrive.

## What stays out

- No `HttpClient`
- No facade
- No registration form

## Checkpoint

- Route still loads `DashboardComponent`
- View draws cards and the patient table from input
- Students can explain smart vs dumb in one sentence each

## Homework

Write the two sentences. List every value the dumb view needs as input.
