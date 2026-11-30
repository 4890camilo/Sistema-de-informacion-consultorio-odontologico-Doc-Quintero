import { Component, OnInit, OnDestroy } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { AppointmentService } from '../../services/appointment.service';
import { AppointmentResponse } from '../../models/appointment.model';
import { Router, ActivatedRoute } from '@angular/router';
import { CommonModule } from '@angular/common';
import { Subject } from 'rxjs';
import { takeUntil, finalize } from 'rxjs/operators';

@Component({
  selector: 'app-cita-edit',
  standalone: true,
  imports: [ReactiveFormsModule, CommonModule],
  templateUrl: './cita-edit.html',
  styleUrl: './cita-edit.scss',
})
export class CitaEditComponent implements OnInit, OnDestroy {
  rescheduleForm: FormGroup;
  appointmentId: string = '';
  appointment: AppointmentResponse | null = null;
  isLoadingPage = false;
  isLoadingForm = false;
  errorMessage = '';
  successMessage = '';
  minDateTime: string = '';
  private destroy$ = new Subject<void>();

  constructor(
    private fb: FormBuilder,
    private appointmentService: AppointmentService,
    public router: Router,
    private route: ActivatedRoute
  ) {
    this.calculateMinDateTime();
    this.rescheduleForm = this.fb.group({
      newDateTime: ['', Validators.required]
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
    this.appointmentId = this.route.snapshot.paramMap.get('id')!;
    this.loadAppointment();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  loadAppointment(): void {
    this.isLoadingPage = true;
    this.appointmentService.getAllAppointments()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => { this.isLoadingPage = false; })
      )
      .subscribe({
        next: (appointments: any[]) => {
          this.appointment = appointments.find(a => a.id === this.appointmentId) || null;
          if (this.appointment) {
            this.rescheduleForm.patchValue({ newDateTime: this.appointment.fechaHora });
          }
        },
        error: (error: any) => {
          this.errorMessage = 'Error al cargar la cita. Por favor intenta nuevamente.';
          console.error('Error loading appointment', error);
        }
      });
  }

  onSubmit(): void {
    if (this.rescheduleForm.valid) {
      const selectedDate = new Date(this.rescheduleForm.value.newDateTime);
      if (selectedDate.getTime() < Date.now() - 60000) {
        this.errorMessage = 'No se puede reprogramar la cita a una fecha u hora anterior a la actual.';
        return;
      }
      this.isLoadingForm = true;
      this.errorMessage = '';
      this.appointmentService.rescheduleAppointment(this.appointmentId, this.rescheduleForm.value.newDateTime)
        .pipe(
          takeUntil(this.destroy$),
          finalize(() => { this.isLoadingForm = false; })
        )
        .subscribe({
          next: () => {
            this.successMessage = 'Cita reprogramada exitosamente. Redirigiendo...';
            setTimeout(() => this.router.navigate(['/citas/list']), 1500);
          },
          error: (error: any) => {

            this.errorMessage = error?.error?.message || 'Error al reprogramar la cita. Por favor intenta nuevamente.';
            console.error('Error rescheduling appointment', error);
          }
        });
    }
  }

  cancel(): void {
    this.router.navigate(['/citas/list']);
  }
}
