import { Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-callback',
  template: `<p class="pad">{{ message() }}</p>`,
  styles: [`.pad { padding: 2rem; }`]
})
export class CallbackComponent implements OnInit {
  readonly message = signal('Completing sign-in…');

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly auth: AuthService
  ) {}

  ngOnInit(): void {
    const code = this.route.snapshot.queryParamMap.get('code');
    const state = this.route.snapshot.queryParamMap.get('state');
    if (!code || !state) {
      this.message.set('Sign-in callback is missing code or state.');
      return;
    }
    this.auth.completeLogin(code, state)
      .then(() => this.router.navigateByUrl('/dashboard'))
      .catch(() => this.message.set('Sign-in could not be completed.'));
  }
}
