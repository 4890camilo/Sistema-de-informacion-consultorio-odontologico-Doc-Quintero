import { environment } from '../../environments/environment';
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Router } from '@angular/router';

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  email: string;
  password: string;
  nombre?: string;
  roles: string[];
}

export interface AuthResponse {
  token: string;
  roles: string[];
  email: string;
  message: string;
}

@Injectable({
  providedIn: 'root',
})
export class AuthService {
  private apiUrl = `${environment.apiUrl}/auth`;

  static readonly MINUTOS_INACTIVIDAD = 30;
  private temporizadorInactividad?: ReturnType<typeof setTimeout>;
  private escuchandoActividad = false;

  constructor(private http: HttpClient, private router: Router) {}

  iniciarControlInactividad(): void {
    if (!this.escuchandoActividad && typeof window !== 'undefined') {
      this.escuchandoActividad = true;
      for (const evento of ['click', 'keydown', 'mousemove', 'scroll', 'touchstart']) {
        window.addEventListener(evento, () => this.reiniciarInactividad(), { passive: true });
      }
    }
    this.reiniciarInactividad();
  }

  private reiniciarInactividad(): void {
    if (this.temporizadorInactividad) {
      clearTimeout(this.temporizadorInactividad);
    }
    if (!this.isLoggedIn()) {
      return;
    }
    this.temporizadorInactividad = setTimeout(() => {
      if (this.isLoggedIn()) {
        this.logout('inactividad');
      }
    }, AuthService.MINUTOS_INACTIVIDAD * 60 * 1000);
  }

  login(credentials: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.apiUrl}/login`, credentials);
  }

  register(user: RegisterRequest): Observable<any> {
    return this.http.post(`${this.apiUrl}/register`, user);
  }

  logout(motivo?: 'inactividad' | 'expirada'): void {
    localStorage.removeItem('token');
    localStorage.removeItem('roles');
    localStorage.removeItem('userEmail');
    if (this.temporizadorInactividad) {
      clearTimeout(this.temporizadorInactividad);
    }
    this.router.navigate(['/auth/login'], motivo ? { queryParams: { motivo } } : {});
  }

  saveToken(token: string): void {
    localStorage.setItem('token', token);
    this.iniciarControlInactividad();
  }

  saveRoles(roles: string[]): void {
    if (roles && roles.length) {
      localStorage.setItem('roles', JSON.stringify(roles));
    } else {
      localStorage.removeItem('roles');
    }
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }

  getRoles(): string[] {
    const roles = localStorage.getItem('roles');
    if (!roles) {
      return [];
    }
    try {
      return JSON.parse(roles);
    } catch {
      return [];
    }
  }

  hasRole(role: string): boolean {
    const userRoles = this.getRoles();

    return userRoles.some(r => r === role || r === `ROLE_${role}` || (role === 'RECEPCIONISTA' && (r === 'AUXILIAR' || r === 'ROLE_AUXILIAR')));
  }

  hasAnyRole(requiredRoles: string[]): boolean {
    return requiredRoles.some(role => this.hasRole(role));
  }

  isLoggedIn(): boolean {
    return !!this.getToken();
  }
}
