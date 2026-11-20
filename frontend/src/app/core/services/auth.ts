import { Injectable, signal } from '@angular/core';
import { MOCK_CURRENT_USER, MOCK_IS_LOGGED_IN } from '../../mocks/mock-data';
import { CurrentUser } from '../../models/user';

@Injectable({
  providedIn: 'root',
})
export class Auth {
  readonly currentUser = signal<CurrentUser | null>(
    MOCK_IS_LOGGED_IN ? MOCK_CURRENT_USER : null,
  );

  readonly isLoggedIn = signal<boolean>(MOCK_IS_LOGGED_IN);

  logout(): void {
    this.currentUser.set(null);
    this.isLoggedIn.set(false);
  }
}
