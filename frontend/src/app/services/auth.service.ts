import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, BehaviorSubject, tap } from 'rxjs';

export interface User {
  id: string;
  username: string;
  email: string;
  createdAt: string;

  currentWeightKg?: number | null;
  goalWeightKg?: number | null;
  heightCm?: number | null;
  age?: number | null;
  sex?: 'MALE' | 'FEMALE' | 'OTHER' | null;
}

export function isProfileComplete(user: User | null): boolean {
  if (!user) return false;
  return (
    user.currentWeightKg != null &&
    user.goalWeightKg != null &&
    user.heightCm != null &&
    user.age != null &&
    user.sex != null
  );
}

export interface AuthResponse {
  message: string;
  success: boolean;
  user?: User;
  token?: string;
}

export interface LoginRequest {
  usernameOrEmail: string;
  password: string;
}

export interface SignupRequest {
  username: string;
  email: string;
  password: string;
}

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private readonly API_URL = 'http://localhost:8080/api/auth';
  private currentUserSubject = new BehaviorSubject<User | null>(this.getUserFromStorage());
  public currentUser$ = this.currentUserSubject.asObservable();

  constructor(private http: HttpClient) {}

  private getUserFromStorage(): User | null {
    const userStr = localStorage.getItem('currentUser');
    return userStr ? JSON.parse(userStr) : null;
  }

  setCurrentUser(user: User | null): void {
    if (user) {
      localStorage.setItem('currentUser', JSON.stringify(user));
      this.currentUserSubject.next(user);
    } else {
      localStorage.removeItem('currentUser');
      this.currentUserSubject.next(null);
    }
  }

  login(credentials: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.API_URL}/login`, credentials).pipe(
      tap((response) => {
        if (response.success && response.user && response.token) {
          localStorage.setItem('token', response.token);
          this.setCurrentUser(response.user);
        }
      })
    );
  }

  signup(credentials: SignupRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.API_URL}/signup`, credentials).pipe(
      tap((response) => {
        if (response.success && response.user && response.token) {
          localStorage.setItem('token', response.token);
          this.setCurrentUser(response.user);
        }
      })
    );
  }

  logout(): void {
    localStorage.removeItem('token');
    this.setCurrentUser(null);
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }

  isAuthenticated(): boolean {
    return this.getToken() !== null;
  }

  getCurrentUser(): User | null {
    return this.currentUserSubject.value;
  }
}
