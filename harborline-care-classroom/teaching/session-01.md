# Session 1 — Design the patient dashboard layout

**Goal:** Students can create a standalone Angular screen and lay out a simple patient dashboard.

**Time:** 90 minutes  
**Start from:** empty Angular 19 app, or this repo at Session 1.

## Why patients first

A patient row is easy to explain: MRN, name, birth date, gender. Students can see the screen without learning appointments, billing, or login.

## Teacher script

1. Draw four boxes on the board: totals, patient table, side notes, nav.
2. Say: “Today we only draw the patient dashboard.”
3. Create the app, or open `harborline-care-classroom`.
4. Explain three folders:
   - `layout` = frame of the clinic app
   - `features/dashboard` = patient dashboard
   - `features/patients` = placeholder for the patients list
5. Build the shell: top bar, side nav, content area.
6. Build the dashboard: heading, four cards, recent patients table, help panel.
7. Use sample names. Do not call HTTP. Do not create a service.

## What to type with the class

### 1. Root component

`AppComponent` only hosts `<router-outlet />`.

### 2. Routes

```ts
{ path: '', component: ShellComponent, children: [
  { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
  { path: 'dashboard', component: DashboardComponent },
  { path: 'patients', component: PatientsComponent }
]}
```

### 3. Shell

Teach `routerLink`, `routerLinkActive`, and nested `router-outlet`.

Nav items:

- Patient dashboard
- Patients

### 4. Patient dashboard layout

Draw these regions first:

1. Heading + Refresh button
2. Four cards: Total patients, Female, Male, New this week
3. Recent patients table
4. Side panel that explains the screen

Then write the HTML. CSS comes after the HTML is visible.

## Sample data rule

Hard-code names such as Asha Rao and James Okonkwo in the template. Tell students this is a paper prototype inside Angular.

## Checkpoint

- `/` redirects to `/dashboard`
- Side nav opens Patient dashboard and Patients
- Dashboard shows 4 cards and 4 sample patients
- No service, no model, no HTTP

## Homework

Change one card label and one patient name. Sketch Session 2: which file should own the sample rows?
