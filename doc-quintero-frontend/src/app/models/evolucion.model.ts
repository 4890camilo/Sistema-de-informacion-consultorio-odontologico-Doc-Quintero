export interface EvolucionRequest {
  patientId: string;
  date: string;
  findings: string;
  symptoms?: string;
  treatment?: string;
  nextFollowUp?: string;
}

export interface EvolucionResponse extends EvolucionRequest {
  id: string;
  createdAt: string;
  updatedAt: string;
}

export interface EvolucionListItem {
  id: string;
  date: string;
  findings: string;
  treatment?: string;
}
