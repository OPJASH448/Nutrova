import { Routes } from '@angular/router';
import { LoginComponent } from './login/login.component';
import { SignupComponent } from './signup/signup.component';
import { DashboardComponent } from './dashboard/dashboard.component';
import { ProfileSetupComponent } from './profile-setup/profile-setup.component';
import { authGuard } from './guards/auth.guard';
import { profileCompleteGuard } from './guards/profile-complete.guard';

export const routes: Routes = [
  { path: '', redirectTo: '/dashboard', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'signup', component: SignupComponent },
  { path: 'profile-setup', component: ProfileSetupComponent, canActivate: [authGuard] },
  { path: 'dashboard', component: DashboardComponent, canActivate: [authGuard, profileCompleteGuard] },
  { path: '**', redirectTo: '/login' }
];
