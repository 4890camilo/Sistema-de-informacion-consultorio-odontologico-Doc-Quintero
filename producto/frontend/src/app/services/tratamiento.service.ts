import { environment } from '../../environments/environment';
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { EstadoPlan, PlanTratamiento, PlanTratamientoRequest } from '../models/tratamiento.model';

@Injectable({
  providedIn: 'root'
})
export class TratamientoService {
  private apiUrl = `${environment.apiUrl}/planes-tratamiento`;

  constructor(private http: HttpClient) {}

  listarPorPaciente(pacienteId: string): Observable<PlanTratamiento[]> {
    return this.http.get<PlanTratamiento[]>(`${this.apiUrl}/paciente/${pacienteId}`);
  }

  crear(plan: PlanTratamientoRequest): Observable<PlanTratamiento> {
    return this.http.post<PlanTratamiento>(this.apiUrl, plan);
  }

  cambiarEstado(id: string, estado: EstadoPlan): Observable<PlanTratamiento> {
    return this.http.patch<PlanTratamiento>(`${this.apiUrl}/${id}/estado`, { estado });
  }

  marcarRealizada(id: string, indice: number): Observable<PlanTratamiento> {
    return this.http.patch<PlanTratamiento>(`${this.apiUrl}/${id}/prestaciones/${indice}/realizar`, {});
  }
}
