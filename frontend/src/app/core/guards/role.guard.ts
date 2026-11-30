import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Auth } from '../services/auth';
import { UserRole } from '../../models/user';

export function roleGuard(allowedRoles: UserRole[]): CanActivateFn {
  return () => {
    const auth = inject(Auth);
    const router = inject(Router);
    const user = auth.currentUser();

    if (!user) {
      return router.createUrlTree(['/auth/login']);
    }

    const hasAllowedProfile = allowedRoles.some(role => {
      if (role === 'buyer') {
        return user.hasBuyerProfile;
      }
      if (role === 'seller') {
        return user.hasSellerProfile;
      }
      return user.role === role;
    });

    return hasAllowedProfile
      ? true
      : router.createUrlTree(['/forbidden']);
  };
}

export const loggedInGuard: CanActivateFn = () => {
  const auth = inject(Auth);
  const router = inject(Router);
  return auth.isLoggedIn()
    ? true
    : router.createUrlTree(['/auth/login']);
};
