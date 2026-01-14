import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { AuthService, User } from '../services/auth.service';
import { AiService, NutritionPlanApiResponse } from '../services/ai.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css'],
})
export class DashboardComponent implements OnInit {
  currentUser: User | null = null;
  nutritionPlan: any = null;
  planLoading = false;
  planError = '';

  constructor(private authService: AuthService, private aiService: AiService, private router: Router) {}

  ngOnInit(): void {
    this.authService.currentUser$.subscribe((user) => {
      if (!user) {
        this.router.navigate(['/login']);
      } else {
        this.currentUser = user;
        this.loadCachedPlanOrGenerate();
      }
    });
  }

  private loadCachedPlanOrGenerate(): void {
    // Check if cached plan belongs to current user
    const cachedUserId = localStorage.getItem('nutritionPlanUserId');
    const cached = localStorage.getItem('nutritionPlan');
    
    if (cached && cachedUserId === this.currentUser?.id) {
      try {
        this.nutritionPlan = JSON.parse(cached);
        return;
      } catch {
        localStorage.removeItem('nutritionPlan');
        localStorage.removeItem('nutritionPlanUserId');
      }
    }

    // Clear old plan if it belongs to different user
    if (cachedUserId !== this.currentUser?.id) {
      localStorage.removeItem('nutritionPlan');
      localStorage.removeItem('nutritionPlanUserId');
      localStorage.removeItem('nutritionPlanGeneratedAt');
    }

    this.generatePlan();
  }

  generatePlan(): void {
    if (!this.currentUser) return;
    if (
      this.currentUser.currentWeightKg == null ||
      this.currentUser.goalWeightKg == null ||
      this.currentUser.heightCm == null ||
      this.currentUser.age == null ||
      this.currentUser.sex == null
    ) {
      this.planError = 'Profile is incomplete. Please complete your profile first.';
      return;
    }

    this.planLoading = true;
    this.planError = '';

    this.aiService
      .nutritionPlan({
        currentWeightKg: this.currentUser.currentWeightKg,
        goalWeightKg: this.currentUser.goalWeightKg,
        heightCm: this.currentUser.heightCm,
        age: this.currentUser.age,
        sex: this.currentUser.sex,
      })
      .subscribe({
        next: (resp: NutritionPlanApiResponse) => {
          this.planLoading = false;
          if (resp.success && resp.plan) {
            this.nutritionPlan = resp.plan;
            localStorage.setItem('nutritionPlan', JSON.stringify(resp.plan));
            localStorage.setItem('nutritionPlanUserId', this.currentUser?.id || '');
            localStorage.setItem('nutritionPlanGeneratedAt', new Date().toISOString());
          } else {
            this.planError = resp.message || 'Could not generate your plan.';
          }
        },
        error: (err) => {
          this.planLoading = false;
          this.planError = err?.error?.message || 'Could not generate your plan.';
        },
      });
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
