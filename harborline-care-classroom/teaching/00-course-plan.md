# Harborline Care Classroom — course plan

This classroom app teaches Angular with a **patient dashboard** first. Patients are easy for beginners: name, MRN, birth date, gender. Teach one session at a time.

The finished Harborline app in `healthcare-fhir-frontend` is the reference product. This classroom app starts smaller so students can see each design step.

## Teaching rule

Design the screen first. Then split smart and dumb components. Then add model, service, and facade. Repeat that same process for the patients list.

## Sessions

| Session | Topic | Students leave with |
| --- | --- | --- |
| 1 | Project, routing, shell, patient dashboard layout | A patient dashboard with sample cards and a sample table |
| 2 | Smart component and dumb component | Dashboard container + presentational view |
| 3 | Model | Typed patient dashboard state, no `any` |
| 4 | Service | A class that returns sample patient data |
| 5 | Facade | One dashboard facade the smart component talks to |
| 6 | Patients list layout | A patients table with sample rows |
| 7 | Patients smart + dumb | List container and presentational table |
| 8 | Patients model, service, facade | Same architecture as the dashboard |
| 9 | Patient search with API | Sign-in, family-name search, live `/api/patients` results |

## What this course does not cover yet

- Patient registration form
- Patient chart
- Appointments, eligibility, prior auth
- Live FHIR event stream

Those stay for a later course block, after students can already search patients.

## How to run a session

1. Open the matching `session-0N.md` file.
2. Start from the previous session’s finished code.
3. Type the new files with the class. Do not paste the whole next session at once.
4. End with the checkpoint questions.
5. Keep `healthcare-fhir-frontend` closed until Session 8 review.

## Run this classroom app

```powershell
cd harborline-care-classroom
npm start
```

Open http://localhost:4201
