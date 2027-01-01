# Harborline Care Classroom

Beginner Angular 19 teaching app. Teach session by session. Start with a **patient dashboard**, then the patients list. Patient rows are easy to understand: MRN, name, birth date, gender.

## Start

```powershell
cd harborline-care-classroom
npm start
```

Open http://localhost:4201

## Current classroom state

The patient dashboard is at **Session 2**. Patient search is at **Session 9**: sign-in, family-name search, and live `/api/patients` results.

## Teaching order

1. Patient dashboard layout
2. Smart component and dumb component
3. Model
4. Service
5. Facade
6. Patients list layout
7. Patients smart and dumb
8. Patients model, service, and facade
9. Patient search with the API

Read `teaching/00-course-plan.md` before the first class.

## Patient search

Start the backend and Keycloak first, then:

```powershell
cd harborline-care-classroom
npm start
```

Open http://localhost:4201/patients and sign in as `coordinator` / `change-me-local`. The classroom app calls `http://localhost:9090/api` from `src/environments/environment.ts`.
