import { Component, OnDestroy, OnInit } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatListModule } from '@angular/material/list';
import { MatButtonModule } from '@angular/material/button';
import { AuthService } from '../../core/auth.service';
import { RealtimeService } from '../../core/realtime.service';

@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, MatToolbarModule, MatSidenavModule, MatListModule, MatButtonModule],
  template: `
    <mat-toolbar color="primary">
      <span>Harborline Care Link</span>
      <span class="spacer"></span>
      <span class="live">{{ realtime.connected() ? 'Live FHIR' : 'Offline' }}</span>
      <span class="user">{{ auth.username() }}</span>
      <button mat-button type="button" (click)="auth.logout()">Sign out</button>
    </mat-toolbar>
    <mat-sidenav-container class="shell">
      <mat-sidenav mode="side" opened>
        <mat-nav-list>
          @for (item of nav; track item.path) {
            <a mat-list-item [routerLink]="item.path" routerLinkActive="active">{{ item.label }}</a>
          }
        </mat-nav-list>
      </mat-sidenav>
      <mat-sidenav-content class="content">
        <router-outlet />
      </mat-sidenav-content>
    </mat-sidenav-container>
  `,
  styles: [`
    .spacer { flex: 1; }
    .live { margin-right: 1rem; font-size: 0.85rem; }
    .user { margin-right: 1rem; font-size: 0.9rem; }
    .shell { height: calc(100vh - 64px); }
    mat-sidenav { width: 220px; }
    .content { padding: 1.25rem; }
    .active { font-weight: 600; }
  `]
})
export class ShellComponent implements OnInit, OnDestroy {
  readonly nav = [
    { path: '/dashboard', label: 'Dashboard' },
    { path: '/patients', label: 'Patients' },
    { path: '/practitioners', label: 'Practitioners' },
    { path: '/organizations', label: 'Organizations' },
    { path: '/encounters', label: 'Encounters' },
    { path: '/observations', label: 'Observations' },
    { path: '/medications', label: 'Medications' },
    { path: '/allergies', label: 'Allergies' },
    { path: '/reports', label: 'Reports' },
    { path: '/appointments', label: 'Appointments' },
    { path: '/workflow', label: 'Care workflow' },
    { path: '/eligibility', label: 'Eligibility' },
    { path: '/prior-auth', label: 'Prior auth' },
    { path: '/connections', label: 'Connections' },
    { path: '/admin/users', label: 'Users' },
    { path: '/admin/audit', label: 'Audit' }
  ];

  constructor(readonly auth: AuthService, readonly realtime: RealtimeService) {}

  ngOnInit(): void {
    this.realtime.start();
  }

  ngOnDestroy(): void {
    this.realtime.stop();
  }
}
