import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface AiGenerateRequest {
  prompt: string;
  temperature?: number;
  maxOutputTokens?: number;
}

export interface AiGenerateResponse {
  success: boolean;
  text?: string;
  message?: string;
}

export type Sex = 'MALE' | 'FEMALE' | 'OTHER';

export interface NutritionPlanRequest {
  currentWeightKg: number;
  goalWeightKg: number;
  heightCm: number;
  age: number;
  sex: Sex;
  activityLevel?: 'SEDENTARY' | 'LIGHT' | 'MODERATE' | 'VERY_ACTIVE' | 'ATHLETE';
}

export interface NutritionPlanApiResponse {
  success: boolean;
  aiUsed: boolean;
  plan?: any;
  message?: string;
}

@Injectable({
  providedIn: 'root',
})
export class AiService {
  private readonly API_URL = 'http://localhost:8080/api/ai';

  constructor(private http: HttpClient) {}

  generate(request: AiGenerateRequest): Observable<AiGenerateResponse> {
    return this.http.post<AiGenerateResponse>(`${this.API_URL}/generate`, request);
  }

  nutritionPlan(request: NutritionPlanRequest): Observable<NutritionPlanApiResponse> {
    return this.http.post<NutritionPlanApiResponse>(`${this.API_URL}/nutrition-plan`, request);
  }
}
