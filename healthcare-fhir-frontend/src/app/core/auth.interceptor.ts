import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { from, throwError } from 'rxjs';
import { catchError, switchMap } from 'rxjs/operators';
import { AuthService } from './auth.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  if (req.url.includes('/protocol/openid-connect/')) {
    return next(req);
  }
  const token = auth.accessToken();
  const authed = token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req;
  return next(authed).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status !== 401 || req.headers.has('X-Retry')) {
        return throwError(() => error);
      }
      return from(auth.refresh()).pipe(
        switchMap((ok) => {
          if (!ok) {
            return throwError(() => error);
          }
          const retry = req.clone({
            setHeaders: {
              Authorization: `Bearer ${auth.accessToken() ?? ''}`,
              'X-Retry': '1'
            }
          });
          return next(retry);
        })
      );
    })
  );
};
