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
    <mat-toolbar class="topbar">
      <span class="brand-small">Harborline Care Link</span>
      <span class="spacer"></span>
      <span class="live">{{ realtime.connected() ? 'Live FHIR' : 'Offline' }}</span>
      <span class="user">{{ auth.username() }}</span>
      <button mat-button type="button" (click)="auth.logout()">Sign out</button>
    </mat-toolbar>
    <mat-sidenav-container class="shell">
      <mat-sidenav mode="side" opened>
        <div class="brand"><strong>Harborline<br>Care Link</strong><small>FHIR R4 Care Coordination</small></div>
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
    .topbar { background:#fff; color:#10213b; border-bottom:1px solid #d8e2eb; }
    .brand-small { font-weight:700; }
    .spacer { flex: 1; }
    .live { margin-right: 1rem; font-size: 0.85rem; color:#087344; }
    .user { margin-right: 1rem; font-size: 0.9rem; }
    .shell { height: calc(100vh - 64px); }
    mat-sidenav { width: 245px; background:#062346; color:white; }
    .brand { padding:1.5rem 1.25rem 1rem; display:flex; flex-direction:column; gap:.7rem; }
    .brand strong { font-size:1.5rem; line-height:1.05; }.brand small { color:#c3d9ea; }
    mat-nav-list a { color:#e7f2fb !important; margin:.1rem .4rem; width:calc(100% - .8rem); border-radius:7px; }
    mat-nav-list a.active { background:#075e7c; font-weight:600; }
    .content { padding:1.25rem; background:#f7fafc; min-height:100%; box-sizing:border-box; }
    @media(max-width:750px) { mat-sidenav { width:170px; } .brand { padding:1rem .7rem; } .brand strong { font-size:1.1rem; } .content { padding:.75rem; } }
  `]
})
export class ShellComponent implements OnInit, OnDestroy {
  get nav() {
    return [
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
      { path: '/eligibility', label: 'Eligibility', roles: ['REGISTRAR', 'CARE_COORDINATOR', 'CLINICIAN', 'AUDITOR', 'ADMIN'] },
      { path: '/prior-auth', label: 'Prior auth', roles: ['CARE_COORDINATOR', 'CLINICIAN', 'AUDITOR', 'ADMIN'] },
      { path: '/connections', label: 'Connections', roles: ['CARE_COORDINATOR', 'CLINICIAN', 'ADMIN'] },
      { path: '/admin/users', label: 'Users' },
      { path: '/admin/audit', label: 'Audit', roles: ['AUDITOR', 'ADMIN'] }
    ].filter((item) => !item.roles || this.auth.hasAnyRole(...item.roles));
  }

  constructor(readonly auth: AuthService, readonly realtime: RealtimeService) {}

  ngOnInit(): void {
    this.realtime.start();
  }

  ngOnDestroy(): void {
    this.realtime.stop();
  }
}
