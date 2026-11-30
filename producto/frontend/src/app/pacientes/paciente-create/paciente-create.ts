import { Component, OnInit, OnDestroy } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { PatientService } from '../../services/patient.service';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { Subject } from 'rxjs';
import { takeUntil, finalize } from 'rxjs/operators';

@Component({
  selector: 'app-paciente-create',
  standalone: true,
  imports: [ReactiveFormsModule, CommonModule],
  templateUrl: './paciente-create.html',
  styleUrl: './paciente-create.scss',
})
export class PacienteCreateComponent implements OnInit, OnDestroy {
  patientForm: FormGroup;
  isLoading: boolean = false;
  errorMessage: string = '';
  activeTab: string = 'basicos';
  maxBirthDate: string = '';
  private destroy$ = new Subject<void>();

  constructor(
    private fb: FormBuilder,
    private patientService: PatientService,
    public router: Router
  ) {
    this.calculateMaxBirthDate();
    this.patientForm = this.fb.group({

      identificationNumber: ['', Validators.required],
      tipoDocumento: ['CC', Validators.required],
      firstName: ['', Validators.required],
      lastName: ['', Validators.required],
      nombreSocial: [''],
      birthDate: [''],
      sexo: ['Otro'],
      genero: [''],

      email: ['', [Validators.required, Validators.email]],
      phone: ['', Validators.required],
      telefonoFijo: [''],
      address: [''],
      ciudad: [''],
      departamento: [''],

      ocupacion: [''],
      empleador: [''],
      tipoPaciente: ['Particular'],
      comoNosConocio: [''],
      insurance: [''],
      insuranceNumber: [''],
      observaciones: [''],

      acudiente: this.fb.group({
        nombre: [''],
        identificacion: [''],
        parentesco: [''],
        telefono: ['']
      })
    });
  }

  calculateMaxBirthDate(): void {
    const now = new Date();
    const year = now.getFullYear();
    const month = String(now.getMonth() + 1).padStart(2, '0');
    const day = String(now.getDate()).padStart(2, '0');
    this.maxBirthDate = `${year}-${month}-${day}`;
  }

  ngOnInit(): void {
    this.calculateMaxBirthDate();
  }

  setTab(tab: string): void {
    this.activeTab = tab;
  }

  onSubmit(): void {
    if (this.patientForm.valid) {
      const birthDateVal = this.patientForm.get('birthDate')?.value;
      if (birthDateVal) {
        const bDate = new Date(birthDateVal + 'T00:00:00');
        const today = new Date();
        today.setHours(23, 59, 59, 999);
        if (bDate.getTime() > today.getTime()) {
          this.errorMessage = 'La fecha de nacimiento no puede ser posterior a la fecha actual.';
          return;
        }
      }

      this.isLoading = true;
      this.errorMessage = '';

      this.patientService.createPatient(this.patientForm.value)
        .pipe(
          takeUntil(this.destroy$),
          finalize(() => { this.isLoading = false; })
        )
        .subscribe({
          next: () => {
            this.router.navigate(['/pacientes/list']);
          },
          error: (error: any) => {
            this.errorMessage = error?.error?.message || 'Error al registrar el paciente.';
          }
        });
    } else {
      this.errorMessage = 'Por favor completa los campos obligatorios (*)';
      this.markFormGroupTouched(this.patientForm);
    }
  }

  private markFormGroupTouched(formGroup: FormGroup) {
    Object.values(formGroup.controls).forEach(control => {
      control.markAsTouched();
      if ((control as any).controls) {
        this.markFormGroupTouched(control as FormGroup);
      }
    });
  }

  cancel(): void {
    this.router.navigate(['/pacientes/list']);
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }
}
