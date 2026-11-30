export interface EvolucionRequest {
  fecha?: string;
  diagnostico: string;
  tratamiento: string;
  descripcion?: string;
  piezasDentales?: string;
  materialesUsados?: string;
  observaciones: string;
  codigoCie10?: string;
  citaId?: string;
}

export type EstadoEvolucion = 'ACTIVA' | 'ANULADA';

export interface EvolucionResponse {
  id: string;
  historiaClinicaId: string;
  pacienteId: string;
  profesionalId: string | null;
  profesionalEmail: string;
  fecha: string;
  diagnostico: string;
  tratamiento: string;
  descripcion: string | null;
  piezasDentales: string | null;
  materialesUsados: string | null;
  observaciones: string | null;
  estado: EstadoEvolucion;
  motivoAnulacion: string | null;
  anuladaPor: string | null;
  fechaAnulacion: string | null;
  createdAt: string;
  codigoCie10: string | null;
  citaId: string | null;
}
