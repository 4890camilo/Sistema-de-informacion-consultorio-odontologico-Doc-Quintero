export type EstadoPlan = 'BORRADOR' | 'ACEPTADO' | 'FINALIZADO' | 'CANCELADO';
export type EstadoPrestacion = 'PENDIENTE' | 'REALIZADA' | 'CANCELADA';

export interface PrestacionRequest {
  codigo?: string;
  nombre: string;
  piezaDental?: string;
  valor: number;
  observaciones?: string;
}

export interface PlanTratamientoRequest {
  pacienteId: string;
  nombre: string;
  prestaciones: PrestacionRequest[];
  descuento: number;
}

export interface Prestacion extends PrestacionRequest {
  valorCobrado: number | null;
  estado: EstadoPrestacion;
  fechaRealizacion: string | null;
  realizadaPor: string | null;
}

export interface PlanTratamiento {
  id: string;
  pacienteId: string;
  profesionalEmail: string;
  nombre: string;
  prestaciones: Prestacion[];
  presupuestoTotal: number;
  descuento: number;
  totalFinal: number;
  estado: EstadoPlan;
  fechaInicio: string | null;
  createdAt: string;
  updatedAt: string;
}
