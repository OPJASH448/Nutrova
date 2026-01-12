import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService, isProfileComplete } from '../services/auth.service';
import { ProfileService, Sex } from '../services/profile.service';

@Component({
  selector: 'app-profile-setup',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  templateUrl: './profile-setup.component.html',
  styleUrls: ['./profile-setup.component.css'],
})
export class ProfileSetupComponent implements OnInit {
  form: FormGroup;
  loading = false;
  errorMessage = '';

  sexOptions: Array<{ value: Sex; label: string }> = [
    { value: 'MALE', label: 'Male' },
    { value: 'FEMALE', label: 'Female' },
    { value: 'OTHER', label: 'Other' },
  ];

  constructor(
    private fb: FormBuilder,
    private profileService: ProfileService,
    private authService: AuthService,
    private router: Router
  ) {
    this.form = this.fb.group({
      currentWeightKg: [null, [Validators.required, Validators.min(1), Validators.max(500)]],
      goalWeightKg: [null, [Validators.required, Validators.min(1), Validators.max(500)]],
      sex: [null, [Validators.required]],
      heightCm: [null, [Validators.required, Validators.min(50), Validators.max(250)]],
      age: [null, [Validators.required, Validators.min(5), Validators.max(120)]],
    });
  }

  ngOnInit(): void {
    const user = this.authService.getCurrentUser();
    if (isProfileComplete(user)) {
      this.router.navigate(['/dashboard']);
      return;
    }

    // Pull latest profile from backend (helps after refresh)
    this.profileService.getMe().subscribe({
      next: (freshUser) => {
        if (isProfileComplete(freshUser)) {
          this.router.navigate(['/dashboard']);
          return;
        }

        this.form.patchValue({
          currentWeightKg: freshUser.currentWeightKg ?? null,
          goalWeightKg: freshUser.goalWeightKg ?? null,
          sex: (freshUser.sex as Sex) ?? null,
          heightCm: freshUser.heightCm ?? null,
          age: freshUser.age ?? null,
        });
      },
      error: () => {
        // ignore; user might not be logged in
      },
    });
  }

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.loading = true;
    this.errorMessage = '';

    this.profileService.updateMyProfile(this.form.value).subscribe({
      next: () => {
        this.loading = false;
        this.router.navigate(['/dashboard']);
      },
      error: (error) => {
        this.errorMessage = error.error?.message || 'Could not save your profile. Please try again.';
        this.loading = false;
      },
    });
  }
}
