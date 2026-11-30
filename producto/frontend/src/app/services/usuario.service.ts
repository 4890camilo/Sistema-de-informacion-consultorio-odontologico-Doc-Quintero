import { environment } from '../../environments/environment';
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export type RolUsuario = 'ADMINISTRADOR' | 'ODONTOLOGO' | 'AUXILIAR' | 'RECEPCIONISTA' | 'ADMIN' | 'ASISTENTE';

export interface Usuario {
  id: string;
  email: string;
  nombre: string;
  roles: RolUsuario[];
  active: boolean;
  createdAt: string | null;
  updatedAt: string | null;
}

export interface UsuarioUpdateRequest {
  email: string;
  nombre: string;
  roles: RolUsuario[];
  password?: string;
}

@Injectable({
  providedIn: 'root'
})
export class UsuarioService {
  private apiUrl = `${environment.apiUrl}/usuarios`;

  constructor(private http: HttpClient) {}

  listar(): Observable<Usuario[]> {
    return this.http.get<Usuario[]>(this.apiUrl);
  }

  actualizar(id: string, request: UsuarioUpdateRequest): Observable<Usuario> {
    return this.http.put<Usuario>(`${this.apiUrl}/${id}`, request);
  }

  desactivar(id: string): Observable<Usuario> {
    return this.http.patch<Usuario>(`${this.apiUrl}/${id}/desactivar`, {});
  }

  activar(id: string): Observable<Usuario> {
    return this.http.patch<Usuario>(`${this.apiUrl}/${id}/activar`, {});
  }
}
