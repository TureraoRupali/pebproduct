import { Component } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-login',
  imports: [MatButtonModule, MatCardModule],
  template: `
    <div class="login">
      <mat-card>
        <mat-card-header>
          <mat-card-title>Harborline Care Link</mat-card-title>
          <mat-card-subtitle>Staff sign-in with Keycloak</mat-card-subtitle>
        </mat-card-header>
        <mat-card-content>
          <p>Use authorization code and PKCE. Local users include coordinator, clinician, registrar, auditor, and admin.</p>
        </mat-card-content>
        <mat-card-actions>
          <button mat-flat-button color="primary" type="button" (click)="signIn()">Sign in</button>
        </mat-card-actions>
      </mat-card>
    </div>
  `,
  styles: [`.login { min-height: 100vh; display: grid; place-items: center; background: #f4f7fb; } mat-card { width: min(420px, 92vw); }`]
})
export class LoginComponent {
  constructor(private readonly auth: AuthService) {}

  signIn(): void {
    void this.auth.login();
  }
}
