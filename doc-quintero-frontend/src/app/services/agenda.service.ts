import { environment } from '../../environments/environment';
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Odontologo {
  id: string;
  nombre: string;
}

export type DiaSemana = 'MONDAY' | 'TUESDAY' | 'WEDNESDAY' | 'THURSDAY' | 'FRIDAY' | 'SATURDAY' | 'SUNDAY';

export interface Franja {
  dia: DiaSemana;
  inicio: string;
  fin: string;
}

export interface HorarioAtencion {
  id: string | null;
  odontologoId: string;
  franjas: Franja[];
  actualizadoPor: string | null;
  updatedAt: string | null;
}

@Injectable({
  providedIn: 'root'
})
export class AgendaService {
  constructor(private http: HttpClient) {}

  listarOdontologos(): Observable<Odontologo[]> {
    return this.http.get<Odontologo[]>(`${environment.apiUrl}/odontologos`);
  }

  obtenerHorario(odontologoId: string): Observable<HorarioAtencion> {
    return this.http.get<HorarioAtencion>(`${environment.apiUrl}/horarios/${odontologoId}`);
  }

  guardarHorario(odontologoId: string, franjas: Franja[]): Observable<HorarioAtencion> {
    return this.http.put<HorarioAtencion>(`${environment.apiUrl}/horarios/${odontologoId}`, franjas);
  }

  disponibilidad(odontologoId: string, fecha: string, duracion: number): Observable<string[]> {
    return this.http.get<string[]>(`${environment.apiUrl}/citas/disponibilidad`, {
      params: { odontologoId, fecha, duracion: String(duracion) }
    });
  }
}
