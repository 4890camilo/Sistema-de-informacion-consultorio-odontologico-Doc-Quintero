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
  private static readonly CLAVE_ACTIVIDAD = 'ultimaActividad';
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
    this.registrarActividad();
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
    this.limpiarSesion();
    this.router.navigate(['/auth/login'], motivo ? { queryParams: { motivo } } : {});
  }

  saveToken(token: string): void {
    localStorage.setItem('token', token);
    this.registrarActividad(true);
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
    const token = this.getToken();
    if (!token) {
      return false;
    }
    if (this.tokenExpirado(token) || this.inactividadSuperada()) {
      this.limpiarSesion();
      return false;
    }
    return true;
  }

  private limpiarSesion(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('roles');
    localStorage.removeItem('userEmail');
    localStorage.removeItem(AuthService.CLAVE_ACTIVIDAD);
    if (this.temporizadorInactividad) {
      clearTimeout(this.temporizadorInactividad);
    }
  }

  private registrarActividad(forzar = false): void {
    const ahora = Date.now();
    const ultima = Number(localStorage.getItem(AuthService.CLAVE_ACTIVIDAD) || 0);
    if (forzar || ahora - ultima > 5000) {
      localStorage.setItem(AuthService.CLAVE_ACTIVIDAD, String(ahora));
    }
  }

  private inactividadSuperada(): boolean {
    const ultima = Number(localStorage.getItem(AuthService.CLAVE_ACTIVIDAD) || 0);
    return !ultima || Date.now() - ultima > AuthService.MINUTOS_INACTIVIDAD * 60 * 1000;
  }

  private tokenExpirado(token: string): boolean {
    try {
      const base64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
      const payload = JSON.parse(atob(base64.padEnd(base64.length + (4 - base64.length % 4) % 4, '=')));
      return typeof payload.exp !== 'number' || payload.exp * 1000 <= Date.now();
    } catch {
      return true;
    }
  }
}
