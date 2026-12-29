import { Component } from '@angular/core';
import { MatTableModule } from '@angular/material/table';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-users',
  imports: [MatTableModule],
  template: `
    <h1>Users and roles</h1>
    <p>Signed in as {{ auth.username() }}. Realm roles come from the Keycloak access token.</p>
    <p>Current roles: {{ auth.roles().join(', ') || 'none' }}</p>
    <table mat-table [dataSource]="roles">
      <ng-container matColumnDef="role"><th mat-header-cell *matHeaderCellDef>Role</th><td mat-cell *matCellDef="let row">{{ row.role }}</td></ng-container>
      <ng-container matColumnDef="access"><th mat-header-cell *matHeaderCellDef>Access</th><td mat-cell *matCellDef="let row">{{ row.access }}</td></ng-container>
      <tr mat-header-row *matHeaderRowDef="columns"></tr>
      <tr mat-row *matRowDef="let row; columns: columns"></tr>
    </table>
  `
})
export class UsersComponent {
  readonly columns = ['role', 'access'];
  readonly roles = [
    { role: 'REGISTRAR', access: 'Register patients, practitioners, organizations, appointments' },
    { role: 'CARE_COORDINATOR', access: 'Coordinate care, SMART import, clinical reads' },
    { role: 'CLINICIAN', access: 'Write clinical resources' },
    { role: 'AUDITOR', access: 'Read audit events' },
    { role: 'ADMIN', access: 'All operations, including Patient delete' }
  ];

  constructor(readonly auth: AuthService) {}
}
