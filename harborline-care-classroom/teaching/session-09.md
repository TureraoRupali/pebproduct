# Session 9 — Patient search with the API

**Goal:** Students search real patients end to end: screen → smart → facade → service → `GET /api/patients`.

**Time:** 90 minutes  
**Start from:** Session 2 dashboard, plus the patients placeholder.

## Before class

- Backend on http://localhost:9090
- Keycloak on http://localhost:8180
- Classroom app on http://localhost:4201
- Sign in as `coordinator` / `change-me-local`

The classroom app calls `http://localhost:9090/api` from `src/environments/environment.ts`. The Network tab shows the backend URL.

## Teaching order in this session

Keep the same five steps, then connect HTTP.

1. Layout: heading, family-name box, Search button, results table
2. Smart + dumb: `PatientsComponent` and `PatientsViewComponent`
3. Model: `Patient`, `PatientSearchState`
4. Service: `PatientService.search()` calls `/api/patients`
5. Facade: `PatientFacade.search()` stores rows, loading, and error
6. Sign-in: the API needs a token, so the route uses `authGuard`

## API to show on the board

```
GET /api/patients?family=Okonkwo&page=0&size=20&sort=family,asc
```

Response:

```json
{
  "data": [
    { "mrn": "HL-1002", "familyName": "Okonkwo", "givenName": "James", "birthDate": "1958-04-02", "gender": "male" }
  ],
  "meta": { "page": 0, "size": 20, "totalElements": 1, "totalPages": 1 }
}
```

Empty family name loads the first page of all patients.

## Teacher steps

1. Draw the search screen first. No HTTP yet.
2. Split smart and dumb. The view emits the typed family name.
3. Add the patient model. Name the fields the table needs.
4. Add the service with `HttpClient`. Show the request in the Network tab.
5. Add the facade. The smart component only calls `facade.search()`.
6. Sign in, search `Okonkwo`, then search a name that does not exist.

## Checkpoint

- `/patients` asks for sign-in when the student is signed out
- Search returns API rows, not the Session 1 sample names
- Empty search shows “No patients match this search.”
- A stopped backend shows the error message
- Students can point to model, service, facade, smart, and dumb files

## Homework

Add given-name search as a second box. Keep the same five layers.
