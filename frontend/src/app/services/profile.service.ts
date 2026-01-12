import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { AuthService, User } from './auth.service';

export type Sex = 'MALE' | 'FEMALE' | 'OTHER';

export interface ProfileUpdateRequest {
  currentWeightKg: number;
  goalWeightKg: number;
  heightCm: number;
  age: number;
  sex: Sex;
}

@Injectable({
  providedIn: 'root',
})
export class ProfileService {
  private readonly API_URL = 'http://localhost:8080/api/users';

  constructor(private http: HttpClient, private authService: AuthService) {}

  getMe(): Observable<User> {
    return this.http.get<User>(`${this.API_URL}/me`).pipe(
      tap((user) => {
        this.authService.setCurrentUser(user);
      })
    );
  }

  updateMyProfile(request: ProfileUpdateRequest): Observable<User> {
    return this.http.put<User>(`${this.API_URL}/me/profile`, request).pipe(
      tap((user) => {
        this.authService.setCurrentUser(user);
      })
    );
  }
}
