import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

export function roleGuard(...roles: string[]): CanActivateFn {
  return () => {
    const auth = inject(AuthService);
    const router = inject(Router);
    if (!auth.signedIn()) {
      return router.createUrlTree(['/login']);
    }
    if (roles.length === 0 || auth.hasAnyRole(...roles)) {
      return true;
    }
    return router.createUrlTree(['/dashboard']);
  };
}
