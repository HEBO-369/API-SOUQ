import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { tap } from 'rxjs';
import { environment } from '../../../enviroments/enviroment';
import {AuthResponse, LoginRequest, Role, Session, SignupRequest} from '../../models/auth.model';
import { CurrentUser } from '../../models/user';
import { Router } from '@angular/router';
const TOKEN_KEY = 'apihub_token';
const SESSION_KEY = 'apihub_session';

@Injectable({
  providedIn: 'root',
})
export class Auth {
  private http = inject(HttpClient);
  private router = inject(Router);
  private base = `${environment.apiBaseUrl}/auth`;

  private _session = signal<Session | null>(this.readSession());
  readonly session = this._session.asReadonly();

  readonly isLoggedIn = computed(() => this._session() !== null);
  readonly role = computed(() => this._session()?.role ?? null);

  readonly isAdmin = computed(() => {
  const r = this._session()?.role;
  return r === 'NORMAL_ADMIN' || r === 'SUPER_ADMIN';
});
readonly isSuperAdmin = computed(() => this._session()?.role === 'SUPER_ADMIN');
  readonly currentUser = computed<CurrentUser | null>(() => {
    const session = this._session();
    const userId = this.readUserId();

    if (!session || userId === null) {
      return null;
    }

    const hasBuyerProfile = session.hasBuyerProfile ?? session.role === 'USER';
    const hasSellerProfile = session.hasSellerProfile ?? false;
     const isAdminRole = session.role === 'NORMAL_ADMIN' || session.role === 'SUPER_ADMIN';
    return {
      id: userId,
      username: session.email,
      firstName: '',
      lastName: '',
       role: isAdminRole
    ? 'admin'
    : hasSellerProfile && !hasBuyerProfile ? 'seller' : 'buyer',
      hasBuyerProfile,
      hasSellerProfile,
    };
  });


  get token(): string | null {
    return localStorage.getItem(TOKEN_KEY);
  }

  login(body:LoginRequest) {
    return this.http
      .post<AuthResponse>(`${this.base}/login`, body)
      .pipe(tap(res => this.save(res)));
  }

  register(body:SignupRequest) {
    return this.http
      .post<AuthResponse>(`${this.base}/signup`, body);
  }

  logout() {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(SESSION_KEY);
    this._session.set(null);
    this.router.navigate(['/auth/login']);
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

  homeRoute(): string {
  switch (this._session()?.role) {
    case 'SUPER_ADMIN':  return '/admin/users';
    case 'NORMAL_ADMIN': return '/admin/code-review';
    default:             return '/marketplace'; // your current USER landing page
  }
}


  
  get userId(): number | null {
  return this.readUserId();
}
}
