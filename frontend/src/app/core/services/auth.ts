import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { AuthService as Auth0Service } from '@auth0/auth0-angular';
import { filter, switchMap, take, tap } from 'rxjs';
import { environment } from '../../../enviroments/enviroment';
import { AuthResponse, LoginRequest, Role, Session, SignupRequest } from '../../models/auth.model';
import { CurrentUser } from '../../models/user';

const TOKEN_KEY = 'apihub_token';
const SESSION_KEY = 'apihub_session';

@Injectable({
  providedIn: 'root',
})
export class Auth {
  private http = inject(HttpClient);
  private auth0 = inject(Auth0Service);
  private router = inject(Router);
  private base = `${environment.apiBaseUrl}/auth`;

  private _session = signal<Session | null>(this.readSession());
  readonly session = this._session.asReadonly();

  readonly isLoggedIn = computed(() => this._session() !== null);
  readonly role = computed(() => this._session()?.role ?? null);
  readonly isAdmin = computed(() => this._session()?.role === 'ADMIN');
  readonly currentUser = computed<CurrentUser | null>(() => {
    const session = this._session();
    const userId = this.readUserId();

    if (!session || userId === null) {
      return null;
    }

    const hasBuyerProfile = session.hasBuyerProfile ?? session.role === 'USER';
    const hasSellerProfile = session.hasSellerProfile ?? false;

    return {
      id: userId,
      username: session.email,
      firstName: '',
      lastName: '',
      role: session.role === 'ADMIN'
        ? 'admin'
        : hasSellerProfile && !hasBuyerProfile ? 'seller' : 'buyer',
      hasBuyerProfile,
      hasSellerProfile,
    };
  });

  constructor() {
    this.syncAuth0Session();
  }

  private syncAuth0Session() {
    this.auth0.isAuthenticated$
      .pipe(
        filter(isAuth => isAuth && !this.isLoggedIn()),
        take(1),
        switchMap(() => this.auth0.getAccessTokenSilently()),
        switchMap(accessToken =>
          this.http.post<AuthResponse>(`${this.base}/auth0`, { accessToken })
        ),
        tap(res => this.save(res))
      )
      .subscribe({
        next: () => this.router.navigate(['/marketplace']),
        error: err => console.error('Auth0 session sync failed', err),
      });
  }

  get token(): string | null {
    return localStorage.getItem(TOKEN_KEY);
  }

  login(body: LoginRequest) {
    return this.http
      .post<AuthResponse>(`${this.base}/login`, body)
      .pipe(tap(res => this.save(res)));
  }

  register(body: SignupRequest) {
    return this.http
      .post<AuthResponse>(`${this.base}/signup`, body);
  }

  logout() {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(SESSION_KEY);
    this._session.set(null);

    this.auth0.isAuthenticated$.pipe(take(1)).subscribe(isAuth0 => {
      if (isAuth0) {
        this.auth0.logout({
          logoutParams: { returnTo: window.location.origin },
        });
      }
    });
  }

  private save(res: AuthResponse) {
    const role = res.role.replace(/^ROLE_/, '') as Role;
    const session: Session = {
      email: res.email,
      role,
      hasBuyerProfile: res.hasBuyerProfile,
      hasSellerProfile: res.hasSellerProfile,
    };
    localStorage.setItem(TOKEN_KEY, res.token);
    localStorage.setItem(SESSION_KEY, JSON.stringify(session));
    this._session.set(session);
  }

  private readSession(): Session | null {
    try {
      const raw = localStorage.getItem(SESSION_KEY);
      return raw ? (JSON.parse(raw) as Session) : null;
    } catch {
      return null;
    }
  }

  private readUserId(): number | null {
    const token = this.token;
    if (!token) {
      return null;
    }

    try {
      const encodedPayload = token.split('.')[1]
        .replace(/-/g, '+')
        .replace(/_/g, '/');
      const payload = JSON.parse(atob(encodedPayload)) as { userId?: number };
      return typeof payload.userId === 'number' ? payload.userId : null;
    } catch {
      return null;
    }
  }

  get userId(): number | null {
    return this.readUserId();
  }
}