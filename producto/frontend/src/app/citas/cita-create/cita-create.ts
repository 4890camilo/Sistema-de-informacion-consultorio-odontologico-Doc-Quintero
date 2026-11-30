import { Component, OnInit, OnDestroy } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { AppointmentService } from '../../services/appointment.service';
import { PatientService } from '../../services/patient.service';
import { AgendaService, IntervaloAgenda, Odontologo } from '../../services/agenda.service';
import { PatientResponse } from '../../models/patient.model';
import { Router, ActivatedRoute } from '@angular/router';
import { CommonModule } from '@angular/common';
import { Subject, forkJoin } from 'rxjs';
import { takeUntil, finalize } from 'rxjs/operators';

@Component({
  selector: 'app-cita-create',
  imports: [ReactiveFormsModule, CommonModule],
  templateUrl: './cita-create.html',
  styleUrl: './cita-create.scss',
  standalone: true
})
export class CitaCreateComponent implements OnInit, OnDestroy {
  appointmentForm: FormGroup;
  patients: PatientResponse[] = [];
  isLoadingForm = false;
  errorMessage = '';
  minDateTime: string = '';
  odontologos: Odontologo[] = [];
  fechaConsulta = '';
  horasLibres: string[] = [];

  intervalos: IntervaloAgenda[] = [];
  consultandoDisponibilidad = false;
  disponibilidadConsultada = false;
  private destroy$ = new Subject<void>();

  constructor(
    private fb: FormBuilder,
    private appointmentService: AppointmentService,
    private patientService: PatientService,
    private agendaService: AgendaService,
    public router: Router,
    private route: ActivatedRoute
  ) {
    this.calculateMinDateTime();
    this.appointmentForm = this.fb.group({
      pacienteId: ['', Validators.required],
      odontologoId: ['', Validators.required],
      fechaHora: ['', Validators.required],
      duracionMinutos: [30, Validators.required],
      duracionBloque: [30, Validators.required],
      tipo: ['CONSULTA_GENERAL', Validators.required],
      notas: [''],
      comentarioInterno: [''],
      notificarPaciente: [true]
    });
  }

  calculateMinDateTime(): void {
    const now = new Date();
    const year = now.getFullYear();
    const month = String(now.getMonth() + 1).padStart(2, '0');
    const day = String(now.getDate()).padStart(2, '0');
    const hours = String(now.getHours()).padStart(2, '0');
    const minutes = String(now.getMinutes()).padStart(2, '0');
    this.minDateTime = `${year}-${month}-${day}T${hours}:${minutes}`;
  }

  ngOnInit(): void {
    this.calculateMinDateTime();
    this.loadPatients();
    this.loadOdontologos();
    this.checkQueryParams();

    this.appointmentForm.get('odontologoId')?.valueChanges.pipe(takeUntil(this.destroy$)).subscribe(() => this.limpiarDisponibilidad());
    this.appointmentForm.get('duracionBloque')?.valueChanges.pipe(takeUntil(this.destroy$)).subscribe(() => this.limpiarDisponibilidad());
  }

  loadOdontologos(): void {
    this.agendaService.listarOdontologos().pipe(takeUntil(this.destroy$)).subscribe({
      next: (lista) => {
        this.odontologos = lista;
        if (lista.length === 1) {
          this.appointmentForm.patchValue({ odontologoId: lista[0].id });
        }
      },
      error: () => this.errorMessage = 'Error al cargar los odontólogos.'
    });
  }

  limpiarDisponibilidad(): void {
    this.horasLibres = [];
    this.intervalos = [];
    this.disponibilidadConsultada = false;
  }

  get hayIntervalosLibres(): boolean {
    return this.intervalos.some(i => i.estado === 'LIBRE');
  }

  get todosOcupados(): boolean {
    return this.intervalos.length > 0 && this.intervalos.every(i => i.estado === 'OCUPADO');
  }

  consultarDisponibilidad(): void {
    const odontologoId = this.appointmentForm.value.odontologoId;
    if (!odontologoId || !this.fechaConsulta) {
      this.errorMessage = 'Seleccione el odontólogo y la fecha para consultar la disponibilidad.';
      return;
    }
    this.errorMessage = '';
    this.consultandoDisponibilidad = true;
    const duracion = Number(this.appointmentForm.value.duracionBloque) || 30;
    forkJoin({
      horas: this.agendaService.disponibilidad(odontologoId, this.fechaConsulta, duracion),
      intervalos: this.agendaService.agendaDelDia(odontologoId, this.fechaConsulta)
    })
      .pipe(takeUntil(this.destroy$), finalize(() => { this.consultandoDisponibilidad = false; }))
      .subscribe({
        next: ({ horas, intervalos }) => {
          this.horasLibres = horas;
          this.intervalos = intervalos;
          this.disponibilidadConsultada = true;
        },
        error: (err) => { this.errorMessage = err?.error?.message || 'No se pudo consultar la disponibilidad.'; }
      });
  }

  elegirHora(isoLocal: string): void {
    this.appointmentForm.patchValue({ fechaHora: isoLocal.substring(0, 16) });
  }

  esHoraElegida(isoLocal: string): boolean {
    return this.appointmentForm.value.fechaHora === isoLocal.substring(0, 16);
  }

  onFechaConsulta(event: Event): void {
    this.fechaConsulta = (event.target as HTMLInputElement).value;
    this.limpiarDisponibilidad();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  checkQueryParams(): void {
    this.route.queryParams.pipe(takeUntil(this.destroy$)).subscribe(params => {
      if (params['pacienteId']) {
        this.appointmentForm.patchValue({ pacienteId: params['pacienteId'] });
      }
      if (params['fecha'] && params['hora']) {
        const fechaHoraIso = `${params['fecha']}T${params['hora']}:00`;
        this.appointmentForm.patchValue({ fechaHora: fechaHoraIso.substring(0, 16) });
      }
    });
  }

  loadPatients(): void {
    this.patientService.getAllPatients()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (data) => this.patients = data,
        error: () => this.errorMessage = 'Error al cargar pacientes.'
      });
  }

  onSubmit(): void {
    if (this.appointmentForm.valid) {
      const selectedDate = new Date(this.appointmentForm.value.fechaHora);
      if (selectedDate.getTime() < Date.now() - 60000) {
        this.errorMessage = 'No se puede agendar una cita en una fecha u hora anterior a la actual.';
        return;
      }
      this.isLoadingForm = true;
      const v = this.appointmentForm.value;

      const payload = { ...v, duracionBloque: Number(v.duracionBloque), duracionMinutos: Number(v.duracionBloque) };
      this.appointmentService.createAppointment(payload)
        .pipe(
          takeUntil(this.destroy$),
          finalize(() => this.isLoadingForm = false)
        )
        .subscribe({
          next: () => this.router.navigate(['/citas/list']),
          error: (err) => {
            this.errorMessage = err?.error?.message || 'Error al agendar la cita. Verifique la disponibilidad.';
          }
        });
    }
  }

  cancel(): void {
    this.router.navigate(['/citas/list']);
  }
}
