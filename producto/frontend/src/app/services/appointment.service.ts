import { environment } from '../../environments/environment';
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AppointmentRequest, AppointmentResponse, AvailabilitySlot, AppointmentListItem } from '../models/appointment.model';

@Injectable({
  providedIn: 'root'
})
export class AppointmentService {
  private apiUrl = `${environment.apiUrl}/citas`;

  constructor(private http: HttpClient) {}

  getAllAppointments(startDate?: string, endDate?: string): Observable<AppointmentResponse[]> {
    let url = this.apiUrl;
    if (startDate && endDate) {
      url += `?start=${startDate}&end=${endDate}`;
    }
    return this.http.get<AppointmentResponse[]>(url);
  }

  getByPaciente(pacienteId: string): Observable<AppointmentResponse[]> {
    return this.http.get<AppointmentResponse[]>(`${this.apiUrl}/paciente/${pacienteId}`);
  }

  createAppointment(appointment: AppointmentRequest): Observable<AppointmentResponse> {
    return this.http.post<AppointmentResponse>(this.apiUrl, appointment);
  }

  rescheduleAppointment(id: string, newDateTime: string): Observable<AppointmentResponse> {
    return this.http.put<AppointmentResponse>(
      `${this.apiUrl}/${id}/reschedule`,
      {},
      { params: { newDateTime } }
    );
  }

  getAvailableSlots(date: string): Observable<AvailabilitySlot[]> {
    return this.http.get<AvailabilitySlot[]>(`${this.apiUrl}/availability`, {
      params: { date }
    });
  }

  getAppointmentsReport(startDate: string, endDate: string): Observable<AppointmentResponse[]> {
    return this.http.get<AppointmentResponse[]>(`${this.apiUrl}/report`, {
      params: { start: startDate, end: endDate }
    });
  }

  cancelAppointment(id: string): Observable<any> {
    return this.http.delete(`${this.apiUrl}/${id}`);
  }

  cambiarEstado(id: string, estado: string): Observable<AppointmentResponse> {
    return this.http.patch<AppointmentResponse>(`${this.apiUrl}/${id}/estado`, { estado });
  }
}
