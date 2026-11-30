export interface AppointmentReportItem {
  id: string;
  pacienteId?: string;
  patientName?: string;
  fechaHora: string;
  tipo: string;
  estado?: string;
  status?: string;
  duracionMinutos?: number;
  duracionBloque?: number;
  notas?: string;
  notes?: string;
  comentarioInterno?: string;
}

export interface ReportSummary {
  desde: string;
  hasta: string;
  totalPacientes: number;
  totalCitas: number;
  citasCompletadas: number;
  citasCanceladas: number;
  citasNoAsistio: number;
  procedimientosRealizados: number;
  ingresosProcedimientos: number;
  citasPorEstado?: { [estado: string]: number };
  citas?: { id: string; fechaHora: string; paciente: string | null; odontologoId: string; estado: string; duracionMinutos: number }[];
  minutosDisponibles?: number;
  minutosOcupados?: number;
  porcentajeOcupacion?: number;
}

export interface ReportFilter {
  startDate: string;
  endDate: string;
  tipo?: string;
  status?: string;
}
