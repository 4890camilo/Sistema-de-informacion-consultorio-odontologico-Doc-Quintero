import { environment } from '../../environments/environment';
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { EvolucionRequest, EvolucionResponse } from '../models/evolucion.model';

@Injectable({
  providedIn: 'root'
})
export class EvolucionService {
  private baseUrl = `${environment.apiUrl}/historia-clinica`;

  constructor(private http: HttpClient) {}

  listar(hcId: string): Observable<EvolucionResponse[]> {
    return this.http.get<EvolucionResponse[]>(`${this.baseUrl}/${hcId}/evoluciones`);
  }

  crear(hcId: string, evolucion: EvolucionRequest): Observable<EvolucionResponse> {
    return this.http.post<EvolucionResponse>(`${this.baseUrl}/${hcId}/evoluciones`, evolucion);
  }

  anular(hcId: string, evolucionId: string, motivo: string): Observable<EvolucionResponse> {
    return this.http.patch<EvolucionResponse>(`${this.baseUrl}/${hcId}/evoluciones/${evolucionId}/anular`, { motivo });
  }
}
