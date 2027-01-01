import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';
import { roleGuard } from './core/role.guard';

export const routes: Routes = [
  { path: 'login', loadComponent: () => import('./features/auth/login.component').then((m) => m.LoginComponent) },
  { path: 'auth/callback', loadComponent: () => import('./features/auth/callback.component').then((m) => m.CallbackComponent) },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () => import('./features/shell/shell.component').then((m) => m.ShellComponent),
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
      { path: 'dashboard', loadComponent: () => import('./features/dashboard/dashboard.component').then((m) => m.DashboardComponent) },
      { path: 'patients', loadComponent: () => import('./features/patients/patients.component').then((m) => m.PatientsComponent) },
      { path: 'patients/new', canActivate: [roleGuard('REGISTRAR', 'CARE_COORDINATOR', 'ADMIN')], loadComponent: () => import('./features/patients/patient-form.component').then((m) => m.PatientFormComponent) },
      { path: 'patients/:id', loadComponent: () => import('./features/patients/patient-chart.component').then((m) => m.PatientChartComponent) },
      { path: 'practitioners', loadComponent: () => import('./features/directory/directory.component').then((m) => m.DirectoryComponent), data: { kind: 'practitioners' } },
      { path: 'organizations', loadComponent: () => import('./features/directory/directory.component').then((m) => m.DirectoryComponent), data: { kind: 'organizations' } },
      { path: 'encounters', loadComponent: () => import('./features/clinical/clinical-list.component').then((m) => m.ClinicalListComponent), data: { path: '/api/encounters', title: 'Encounters', columns: ['id', 'patientId', 'status', 'classCode', 'periodStart'] } },
      { path: 'observations', loadComponent: () => import('./features/clinical/clinical-list.component').then((m) => m.ClinicalListComponent), data: { path: '/api/observations', title: 'Observations', columns: ['id', 'patientId', 'status', 'category', 'effectiveDateTime'] } },
      { path: 'medications', loadComponent: () => import('./features/clinical/clinical-list.component').then((m) => m.ClinicalListComponent), data: { path: '/api/medication-requests', title: 'Medications', columns: ['id', 'patientId', 'status', 'intent', 'authoredOn'] } },
      { path: 'allergies', loadComponent: () => import('./features/clinical/clinical-list.component').then((m) => m.ClinicalListComponent), data: { path: '/api/allergy-intolerances', title: 'Allergies', columns: ['id', 'patientId', 'clinicalStatus', 'reaction'] } },
      { path: 'reports', loadComponent: () => import('./features/clinical/clinical-list.component').then((m) => m.ClinicalListComponent), data: { path: '/api/diagnostic-reports', title: 'Reports', columns: ['id', 'patientId', 'status', 'category', 'effectiveDateTime'] } },
      { path: 'appointments', loadComponent: () => import('./features/appointments/appointments.component').then((m) => m.AppointmentsComponent) },
      { path: 'encounters/new', canActivate: [roleGuard('CLINICIAN', 'CARE_COORDINATOR', 'ADMIN')], loadComponent: () => import('./features/encounters/encounter-form.component').then((m) => m.EncounterFormComponent) },
      { path: 'workflow', loadComponent: () => import('./features/workflow/workflow.component').then((m) => m.WorkflowComponent) },
      { path: 'eligibility', canActivate: [roleGuard('REGISTRAR', 'CARE_COORDINATOR', 'CLINICIAN', 'AUDITOR', 'ADMIN')], loadComponent: () => import('./features/eligibility/eligibility.component').then((m) => m.EligibilityComponent) },
      { path: 'prior-auth', canActivate: [roleGuard('CARE_COORDINATOR', 'CLINICIAN', 'AUDITOR', 'ADMIN')], loadComponent: () => import('./features/priorauth/prior-auth.component').then((m) => m.PriorAuthComponent) },
      { path: 'connections', canActivate: [roleGuard('CARE_COORDINATOR', 'CLINICIAN', 'ADMIN')], loadComponent: () => import('./features/connections/connections.component').then((m) => m.ConnectionsComponent) },
      { path: 'admin/users', loadComponent: () => import('./features/admin/users.component').then((m) => m.UsersComponent) },
      { path: 'admin/audit', canActivate: [roleGuard('AUDITOR', 'ADMIN')], loadComponent: () => import('./features/admin/audit.component').then((m) => m.AuditComponent) }
    ]
  },
  { path: '**', redirectTo: 'dashboard' }
];
