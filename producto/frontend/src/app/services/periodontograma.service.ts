import { environment } from '../../environments/environment';
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PeriodontogramaRequest, PeriodontogramaResponse } from '../models/periodontograma.model';

@Injectable({
  providedIn: 'root'
})
export class PeriodontogramaService {
  private baseUrl = `${environment.apiUrl}/historia-clinica`;

  constructor(private http: HttpClient) {}

  getPeriodontograma(hcId: string): Observable<PeriodontogramaResponse | null> {
    return this.http.get<PeriodontogramaResponse | null>(`${this.baseUrl}/${hcId}/periodontograma/actual`);
  }

  createPeriodontograma(hcId: string, periodontograma: PeriodontogramaRequest): Observable<PeriodontogramaResponse> {
    return this.http.post<PeriodontogramaResponse>(`${this.baseUrl}/${hcId}/periodontograma`, periodontograma);
  }

  updatePeriodontograma(hcId: string, periodontograma: PeriodontogramaRequest): Observable<PeriodontogramaResponse> {

    return this.http.post<PeriodontogramaResponse>(`${this.baseUrl}/${hcId}/periodontograma`, periodontograma);
  }

  deletePeriodontograma(hcId: string, pid: string): Observable<void> {
    return this.http.patch<void>(`${this.baseUrl}/${hcId}/periodontograma/${pid}/anular`, {});
  }
}
