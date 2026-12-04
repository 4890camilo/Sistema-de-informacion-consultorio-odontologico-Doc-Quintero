import { Component, OnInit, OnDestroy } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { PatientService } from '../../services/patient.service';
import { PatientResponse } from '../../models/patient.model';
import { Router, ActivatedRoute } from '@angular/router';
import { CommonModule } from '@angular/common';
import { Subject } from 'rxjs';
import { takeUntil, finalize } from 'rxjs/operators';

@Component({
  selector: 'app-paciente-edit',
  standalone: true,
  imports: [ReactiveFormsModule, CommonModule],
  templateUrl: './paciente-edit.html',
  styleUrl: './paciente-edit.scss',
})
export class PacienteEditComponent implements OnInit, OnDestroy {
  patientForm: FormGroup;
  isLoading: boolean = false;
  isSaving: boolean = false;
  errorMessage: string = '';
  patientId: string = '';
  activeTab: string = 'basicos';
  maxBirthDate: string = '';
  private destroy$ = new Subject<void>();

  constructor(
    private fb: FormBuilder,
    private patientService: PatientService,
    public router: Router,
    private route: ActivatedRoute
  ) {
    this.calculateMaxBirthDate();
    this.patientForm = this.fb.group({

      identificationNumber: [{ value: '', disabled: true }],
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
    this.route.params.pipe(takeUntil(this.destroy$)).subscribe((params: any) => {
      this.patientId = params['id'];
      if (this.patientId) this.loadPatient();
    });
  }

  setTab(tab: string): void {
    this.activeTab = tab;
  }

  loadPatient(): void {
    this.isLoading = true;
    this.patientService.getPatientById(this.patientId)
      .pipe(takeUntil(this.destroy$), finalize(() => this.isLoading = false))
      .subscribe({
        next: (patient: PatientResponse) => {
          const payload = {
            ...patient,
            birthDate: patient.birthDate ? patient.birthDate.substring(0, 10) : '',
            acudiente: patient.acudiente ?? {
              nombre: '',
              identificacion: '',
              parentesco: '',
              telefono: ''
            }
          };
          this.patientForm.patchValue(payload);
        },
        error: () => this.errorMessage = 'Error al cargar el paciente.'
      });
  }

  onSubmit(): void {
    if (this.patientForm.invalid) {
      this.patientForm.markAllAsTouched();
      this.errorMessage = 'Por favor completa todos los campos requeridos antes de guardar.';
      return;
    }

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

    this.isSaving = true;
    this.patientService.updatePatient(this.patientId, this.patientForm.getRawValue())
      .pipe(takeUntil(this.destroy$), finalize(() => this.isSaving = false))
      .subscribe({
        next: () => this.router.navigate(['/pacientes/list']),
        error: (error: any) => this.errorMessage = error?.error?.message || 'Error al actualizar el paciente'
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
