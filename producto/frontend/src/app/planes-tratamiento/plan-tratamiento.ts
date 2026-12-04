import { Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { Subject } from 'rxjs';
import { finalize, takeUntil } from 'rxjs/operators';
import { TratamientoService } from '../services/tratamiento.service';
import { EstadoPlan, PlanTratamiento, PlanTratamientoRequest } from '../models/tratamiento.model';

@Component({
  selector: 'app-plan-tratamiento',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './plan-tratamiento.html',
  styleUrl: './plan-tratamiento.scss'
})
export class PlanTratamientoComponent implements OnInit, OnDestroy {
  planForm: FormGroup;
  pacienteId = '';
  planes: PlanTratamiento[] = [];
  mostrarFormulario = false;
  cargando = false;
  guardando = false;
  errorMessage = '';
  successMessage = '';
  private destroy$ = new Subject<void>();

  procedimientosDisponibles = [
    { codigo: '001', nombre: 'Limpieza Dental', valor: 80000 },
    { codigo: '002', nombre: 'Resina Fotocurado', valor: 120000 },
    { codigo: '003', nombre: 'Extracción Simple', valor: 90000 },
    { codigo: '004', nombre: 'Blanqueamiento', valor: 350000 },
    { codigo: '005', nombre: 'Endodoncia Unirradicular', valor: 450000 }
  ];

  readonly etiquetasEstado: Record<string, string> = {
    BORRADOR: 'Borrador', ACEPTADO: 'Aceptado', FINALIZADO: 'Finalizado', CANCELADO: 'Cancelado',
    PENDIENTE: 'Pendiente', REALIZADA: 'Realizada', CANCELADA: 'Cancelada'
  };

  constructor(
    private fb: FormBuilder,
    private tratamientoService: TratamientoService,
    private route: ActivatedRoute,
    public router: Router
  ) {
    this.planForm = this.fb.group({
      nombre: ['Plan de Tratamiento Inicial', [Validators.required, Validators.maxLength(200)]],
      prestaciones: this.fb.array([]),
      descuento: [0, [Validators.min(0)]]
    });
  }

  ngOnInit(): void {
    this.pacienteId = this.route.snapshot.paramMap.get('pacienteId') || '';
    this.cargar();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  get prestaciones(): FormArray {
    return this.planForm.get('prestaciones') as FormArray;
  }

  get subtotal(): number {
    return this.prestaciones.controls.reduce((s, c) => s + (Number(c.get('valor')?.value) || 0), 0);
  }

  get totalFinal(): number {
    return this.subtotal - (Number(this.planForm.get('descuento')?.value) || 0);
  }

  cargar(): void {
    this.cargando = true;
    this.tratamientoService.listarPorPaciente(this.pacienteId)
      .pipe(takeUntil(this.destroy$), finalize(() => { this.cargando = false; }))
      .subscribe({
        next: (planes) => { this.planes = planes; },
        error: (err) => { this.errorMessage = this.mensajeDe(err, 'No se pudieron cargar los planes.'); }
      });
  }

  abrirFormulario(): void {
    this.prestaciones.clear();
    this.planForm.reset({ nombre: 'Plan de Tratamiento Inicial', descuento: 0 });
    this.addPrestacion();
    this.mostrarFormulario = true;
    this.limpiarMensajes();
  }

  addPrestacion(): void {
    this.prestaciones.push(this.fb.group({
      codigo: [''],
      nombre: ['', Validators.required],
      piezaDental: [''],
      valor: [0, [Validators.required, Validators.min(0)]],
      observaciones: ['']
    }));
  }

  removePrestacion(index: number): void {
    this.prestaciones.removeAt(index);
  }

  onProcedimientoChange(index: number): void {
    const control = this.prestaciones.at(index);
    const selected = this.procedimientosDisponibles.find(p => p.codigo === control.get('codigo')?.value);
    if (selected) {
      control.patchValue({ nombre: selected.nombre, valor: selected.valor });
    }
  }

  guardar(): void {
    if (this.planForm.invalid || this.prestaciones.length === 0) {
      this.planForm.markAllAsTouched();
      return;
    }
    if (this.totalFinal < 0) {
      this.errorMessage = 'El descuento no puede ser mayor que el valor del plan.';
      return;
    }
    const v = this.planForm.value;
    const request: PlanTratamientoRequest = {
      pacienteId: this.pacienteId,
      nombre: v.nombre,
      descuento: Number(v.descuento) || 0,
      prestaciones: v.prestaciones.map((p: any) => ({
        codigo: p.codigo || undefined,
        nombre: p.nombre,
        piezaDental: p.piezaDental || undefined,
        valor: Number(p.valor) || 0,
        observaciones: p.observaciones || undefined
      }))
    };
    this.guardando = true;
    this.limpiarMensajes();
    this.tratamientoService.crear(request)
      .pipe(takeUntil(this.destroy$), finalize(() => { this.guardando = false; }))
      .subscribe({
        next: () => {
          this.mostrarFormulario = false;
          this.successMessage = 'Plan creado en estado Borrador.';
          this.cargar();
        },
        error: (err) => { this.errorMessage = this.mensajeDe(err, 'No se pudo crear el plan.'); }
      });
  }

  cambiarEstado(plan: PlanTratamiento, estado: EstadoPlan): void {
    const textos: Record<string, string> = {
      ACEPTADO: '¿El paciente aceptó este plan y presupuesto?',
      CANCELADO: '¿Cancelar el plan? Los procedimientos pendientes quedarán cancelados.',
      FINALIZADO: '¿Finalizar el plan?'
    };
    if (!confirm(textos[estado] || '¿Confirmar?')) return;
    this.limpiarMensajes();
    this.tratamientoService.cambiarEstado(plan.id, estado).pipe(takeUntil(this.destroy$)).subscribe({
      next: (actualizado) => this.reemplazar(actualizado),
      error: (err) => { this.errorMessage = this.mensajeDe(err, 'No se pudo cambiar el estado.'); }
    });
  }

  marcarRealizada(plan: PlanTratamiento, indice: number): void {
    const p = plan.prestaciones[indice];
    if (!confirm(`¿Registrar "${p.nombre}" como realizado hoy?`)) return;
    this.limpiarMensajes();
    this.tratamientoService.marcarRealizada(plan.id, indice).pipe(takeUntil(this.destroy$)).subscribe({
      next: (actualizado) => this.reemplazar(actualizado),
      error: (err) => { this.errorMessage = this.mensajeDe(err, 'No se pudo registrar el procedimiento.'); }
    });
  }

  volver(): void {
    this.router.navigate(['/historiaclinica/edit', this.pacienteId]);
  }

  private reemplazar(plan: PlanTratamiento): void {
    this.planes = this.planes.map(p => p.id === plan.id ? plan : p);
  }

  private limpiarMensajes(): void {
    this.errorMessage = '';
    this.successMessage = '';
  }

  private mensajeDe(err: any, porDefecto: string): string {
    const e = err?.error;
    if (e?.message) return e.message;
    if (e && typeof e === 'object') {
      const valores = Object.values(e).filter(x => typeof x === 'string');
      if (valores.length) return valores.join(' ');
    }
    return porDefecto;
  }
}
