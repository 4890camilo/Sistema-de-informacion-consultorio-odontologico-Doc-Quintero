export type ToothState = 'HEALTHY' | 'CAVIDAD' | 'TREATED' | 'MISSING' | 'BROKEN' | 'EXTRACT';

export interface ToothData {
  toothNumber: number;
  surface: string;
  state: ToothState;
  notes?: string;
}

export interface OdontogramaRequest {
  patientId: string;
  teeth: ToothData[];
  generalCondition?: string;
}

export interface OdontogramaResponse extends OdontogramaRequest {
  id: string;
  createdAt: string;
  updatedAt: string;
}
