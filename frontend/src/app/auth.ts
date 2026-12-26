import { HttpClient, HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, tap, throwError } from 'rxjs';

export interface Session {
  token: string;
  fullName: string;
  username: string;
  role: 'RMG' | 'PM';
}

@Injectable({ providedIn: 'root' })
export class Auth {
  private http = inject(HttpClient);
  private router = inject(Router);

  readonly session = signal<Session | null>(this.load());
  readonly homePage = computed(() => (this.session()?.role === 'RMG' ? '/rmg' : '/pm'));

  login(username: string, password: string) {
    return this.http
      .post<Omit<Session, 'username'>>('/api/auth/login', { username, password })
      .pipe(tap((response) => {
        const session = { ...response, username };
        sessionStorage.setItem('session', JSON.stringify(session));
        this.session.set(session);
      }));
  }

  logout() {
    sessionStorage.removeItem('session');
    this.session.set(null);
    this.router.navigateByUrl('/login');
  }

  private load(): Session | null {
    const saved = sessionStorage.getItem('session');
    return saved ? JSON.parse(saved) : null;
  }
}

/** Adds the token to every request, and logs out when the token has expired. */
export const authInterceptor: HttpInterceptorFn = (request, next) => {
  if (request.url.endsWith('/auth/login')) {
    return next(request);
  }
  const auth = inject(Auth);
  const token = auth.session()?.token;
  const withToken = token
    ? request.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : request;
  return next(withToken).pipe(
    catchError((e: HttpErrorResponse) => {
      if (e.status === 401) {
        auth.logout();
      }
      return throwError(() => e);
    }),
  );
};

/** Lets a page open only for the right role. */
export function roleGuard(role: 'RMG' | 'PM'): CanActivateFn {
  return () => {
    const auth = inject(Auth);
    const router = inject(Router);
    if (!auth.session()) {
      return router.parseUrl('/login');
    }
    return auth.session()!.role === role ? true : router.parseUrl(auth.homePage());
  };
}