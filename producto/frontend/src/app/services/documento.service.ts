import { environment } from '../../environments/environment';
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export type TipoDocumento = 'RADIOGRAFIA' | 'CONSENTIMIENTO' | 'IMAGEN_CLINICA' | 'RECETA' | 'OTRO';

export interface Documento {
  id: string;
  pacienteId: string;
  historiaClinicaId: string | null;
  nombre: string;
  tipo: TipoDocumento;
  descripcion: string | null;
  tamanioBytes: number;
  mimeType: string;
  subidoPor: string;
  uploadedAt: string;
  estado: 'ACTIVO' | 'ANULADO';
}

@Injectable({
  providedIn: 'root'
})
export class DocumentoService {
  private apiUrl = `${environment.apiUrl}/documentos`;

  constructor(private http: HttpClient) {}

  listar(pacienteId: string): Observable<Documento[]> {
    return this.http.get<Documento[]>(`${this.apiUrl}/paciente/${pacienteId}`);
  }

  subir(pacienteId: string, historiaClinicaId: string | null, tipo: TipoDocumento, descripcion: string, file: File): Observable<Documento> {
    const form = new FormData();
    form.append('pacienteId', pacienteId);
    if (historiaClinicaId) form.append('historiaClinicaId', historiaClinicaId);
    form.append('tipo', tipo);
    if (descripcion) form.append('descripcion', descripcion);
    form.append('file', file);
    return this.http.post<Documento>(this.apiUrl, form);
  }

  descargar(id: string): Observable<Blob> {
    return this.http.get(`${this.apiUrl}/${id}/download`, { responseType: 'blob' });
  }

  anular(id: string, motivo: string): Observable<Documento> {
    return this.http.patch<Documento>(`${this.apiUrl}/${id}/anular`, { motivo });
  }
}
