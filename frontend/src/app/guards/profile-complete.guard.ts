import { inject } from '@angular/core';
import { Router, CanActivateFn } from '@angular/router';
import { AuthService, isProfileComplete } from '../services/auth.service';

export const profileCompleteGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  const user = authService.getCurrentUser();
  if (isProfileComplete(user)) {
    return true;
  }

  router.navigate(['/profile-setup']);
  return false;
};
