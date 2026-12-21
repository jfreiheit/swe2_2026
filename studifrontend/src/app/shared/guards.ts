import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth/auth';

/** Lässt nur eingeloggte Nutzer durch, alle anderen landen beim Login. */
export const authGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  return authService.isLoggedIn() || inject(Router).createUrlTree(['/login']);
};

/** Lässt nur Nutzer in der Rolle ADMIN durch, alle anderen landen auf der Startseite. */
export const adminGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  return authService.isAdmin() || inject(Router).createUrlTree(['/']);
};
