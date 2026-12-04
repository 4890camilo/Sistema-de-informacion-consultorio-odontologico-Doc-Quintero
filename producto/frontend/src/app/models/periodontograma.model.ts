export interface PeriodontalData {
  toothNumber: number;
  probingDepth?: number;
  bleeding?: boolean;
  recession?: number;
  attachment?: number;
  notes?: string;
}

export interface PeriodontogramaRequest {
  patientId: string;
  periodontalData: PeriodontalData[];
  diagnosis?: string;
  treatmentPlan?: string;
}

export interface PeriodontogramaResponse extends PeriodontogramaRequest {
  id: string;
  createdAt: string;
  updatedAt: string;
}
