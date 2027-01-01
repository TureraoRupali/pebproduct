import { Component } from '@angular/core';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-login',
  template: `
    <div class="login">
      <section>
        <h1>Harborline Care Classroom</h1>
        <p>Sign in to search patients from the clinic API.</p>
        <p class="hint">Local user: coordinator / change-me-local</p>
        <button type="button" (click)="signIn()">Sign in</button>
      </section>
    </div>
  `,
  styles: [`
    .login { min-height: 100vh; display: grid; place-items: center; background: #f4f7fb; }
    section { width: min(420px, 92vw); background: #fff; border: 1px solid #d8e2eb; border-radius: 10px; padding: 1.5rem; }
    h1 { margin: 0 0 0.6rem; font-size: 1.4rem; }
    p { color: #475569; }
    .hint { font-size: 0.85rem; }
    button { border: 0; background: #075e7c; color: #fff; border-radius: 6px; padding: 0.6rem 1rem; cursor: pointer; }
  `]
})
export class LoginComponent {
  constructor(private readonly auth: AuthService) {}

  signIn(): void {
    void this.auth.login();
  }
}
