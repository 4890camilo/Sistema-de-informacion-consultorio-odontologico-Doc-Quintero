import { Component, Input, OnChanges, OnDestroy, SimpleChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Subject } from 'rxjs';
import { finalize, takeUntil } from 'rxjs/operators';
import { EvolucionService } from '../../services/evolucion.service';
import { EvolucionRequest, EvolucionResponse } from '../../models/evolucion.model';

@Component({
  selector: 'app-evolucion-list',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <div class="evoluciones">
      <div class="ev-titulo">
        <h3>Evoluciones</h3>
        <button type="button" class="btn btn-primary" *ngIf="!mostrarFormulario" (click)="abrirFormulario()">
          Nueva evolución
        </button>
      </div>

      <div class="mensaje error" *ngIf="errorMessage">{{ errorMessage }}</div>

      <form class="ev-form" *ngIf="mostrarFormulario" [formGroup]="form" (ngSubmit)="guardar()">
        <div class="fila">
          <div class="campo">
            <label for="ev-fecha">Fecha y hora de la atención</label>
            <input id="ev-fecha" type="datetime-local" formControlName="fecha" [max]="ahoraLocal()">
          </div>
          <div class="campo">
            <label for="ev-piezas">Piezas dentales</label>
            <input id="ev-piezas" type="text" formControlName="piezasDentales" placeholder="Ej: 16, 17">
          </div>
        </div>
        <div class="campo">
          <label for="ev-diagnostico">Diagnóstico *</label>
          <input id="ev-cie10" type="text" formControlName="codigoCie10" placeholder="Código CIE-10 (opcional), p. ej. K02.1" maxlength="10">
          <textarea id="ev-diagnostico" rows="2" formControlName="diagnostico"></textarea>
          <small class="error" *ngIf="form.get('diagnostico')?.touched && form.get('diagnostico')?.invalid">
            El diagnóstico es obligatorio.
          </small>
        </div>
        <div class="campo">
          <label for="ev-tratamiento">Tratamiento realizado *</label>
          <textarea id="ev-tratamiento" rows="2" formControlName="tratamiento"></textarea>
          <small class="error" *ngIf="form.get('tratamiento')?.touched && form.get('tratamiento')?.invalid">
            El tratamiento es obligatorio.
          </small>
        </div>
        <div class="campo">
          <label for="ev-descripcion">Descripción del procedimiento</label>
          <textarea id="ev-descripcion" rows="3" formControlName="descripcion"></textarea>
        </div>
        <div class="fila">
          <div class="campo">
            <label for="ev-materiales">Materiales usados</label>
            <input id="ev-materiales" type="text" formControlName="materialesUsados">
          </div>
          <div class="campo">
            <label for="ev-observaciones">Observaciones / indicaciones *</label>
            <input id="ev-observaciones" type="text" formControlName="observaciones">
            <small class="error" *ngIf="form.get('observaciones')?.touched && form.get('observaciones')?.invalid">
              Las observaciones son obligatorias.
            </small>
          </div>
        </div>
        <p class="aviso">Una vez guardada, la evolución no se puede editar. Si tiene un error, anúlela y registre una nueva.</p>
        <div class="acciones">
          <button type="button" class="btn btn-secondary" (click)="cerrarFormulario()" [disabled]="guardando">Cancelar</button>
          <button type="submit" class="btn btn-primary" [disabled]="form.invalid || guardando">
            {{ guardando ? 'Guardando...' : 'Guardar evolución' }}
          </button>
        </div>
      </form>

      <p class="vacio" *ngIf="!cargando && evoluciones.length === 0">Aún no hay evoluciones registradas.</p>
      <p class="vacio" *ngIf="cargando">Cargando evoluciones...</p>

      <div class="evolucion-card" *ngFor="let ev of evoluciones" [class.anulada]="ev.estado === 'ANULADA'">
        <div class="ev-header">
          <span class="ev-date">{{ ev.fecha | date:'dd/MM/yyyy HH:mm' }}</span>
          <span class="ev-profesional">{{ ev.profesionalEmail }}</span>
          <span class="badge" [class.badge-error]="ev.estado === 'ANULADA'">
            {{ ev.estado === 'ANULADA' ? 'Anulada' : 'Activa' }}
          </span>
        </div>
        <div class="ev-body">
          <p><strong>Diagnóstico:</strong> <span *ngIf="ev.codigoCie10">[{{ ev.codigoCie10 }}] </span>{{ ev.diagnostico }}</p>
          <p><strong>Tratamiento:</strong> {{ ev.tratamiento }}</p>
          <p *ngIf="ev.piezasDentales"><strong>Piezas:</strong> {{ ev.piezasDentales }}</p>
          <p *ngIf="ev.descripcion">{{ ev.descripcion }}</p>
          <p *ngIf="ev.observaciones"><strong>Observaciones:</strong> {{ ev.observaciones }}</p>
          <div class="ev-footer" *ngIf="ev.materialesUsados">
            <small>Materiales: {{ ev.materialesUsados }}</small>
          </div>
          <div class="ev-anulacion" *ngIf="ev.estado === 'ANULADA'">
            <small>Anulada el {{ ev.fechaAnulacion | date:'dd/MM/yyyy HH:mm' }} por {{ ev.anuladaPor }}. Motivo: {{ ev.motivoAnulacion }}</small>
          </div>
        </div>
        <div class="ev-acciones" *ngIf="ev.estado === 'ACTIVA'">
          <button type="button" class="btn-link" (click)="anular(ev)">Anular</button>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .evoluciones { display: flex; flex-direction: column; gap: 1rem; }
    .ev-titulo { display: flex; justify-content: space-between; align-items: center; }
    .ev-titulo h3 { margin: 0; }
    .ev-form { background: #f8fafc; border: 1px solid var(--border); border-radius: 8px; padding: 1.25rem; display: flex; flex-direction: column; gap: 0.75rem; }
    .fila { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 0.75rem; }
    .campo { display: flex; flex-direction: column; gap: 0.25rem; }
    .campo input, .campo textarea { padding: 0.5rem; border: 1px solid var(--border); border-radius: 6px; font: inherit; }
    .aviso { margin: 0; font-size: 0.85rem; color: var(--text-muted); }
    .acciones { display: flex; justify-content: flex-end; gap: 0.5rem; }
    .error { color: var(--error); }
    .mensaje.error { background: #fff5f5; padding: 0.75rem; border-radius: 6px; }
    .vacio { color: var(--text-muted); margin: 0; }
    .evolucion-card {
      background: white;
      border-left: 4px solid var(--teal-mid);
      padding: 1.25rem 1.5rem;
      border-radius: 8px;
      box-shadow: 0 2px 4px rgba(0,0,0,0.05);
      &.anulada { border-left-color: var(--error); opacity: 0.7; }
    }
    .ev-header { display: flex; flex-wrap: wrap; gap: 0.5rem; justify-content: space-between; margin-bottom: 0.75rem; font-weight: 600; }
    .ev-date { color: var(--teal-deep); }
    .ev-profesional { color: var(--text-muted); }
    .badge { padding: 0.25rem 0.5rem; border-radius: 4px; font-size: 0.75rem; background: #e6fffa; color: #2c7a7b; }
    .badge-error { background: #fff5f5; color: #c53030; }
    .ev-body p { margin: 0.4rem 0; white-space: pre-line; }
    .ev-footer, .ev-anulacion { margin-top: 0.75rem; padding-top: 0.5rem; border-top: 1px solid var(--border); color: var(--text-muted); }
    .ev-acciones { display: flex; justify-content: flex-end; }
    .btn-link { background: none; border: none; color: var(--error); cursor: pointer; padding: 0.25rem 0; }
  `]
})
export class EvolucionListComponent implements OnChanges, OnDestroy {

  @Input() historiaClinicaId: string | null = null;

  evoluciones: EvolucionResponse[] = [];
  form: FormGroup;
  mostrarFormulario = false;
  cargando = false;
  guardando = false;
  errorMessage = '';
  private destroy$ = new Subject<void>();

  constructor(private fb: FormBuilder, private evolucionService: EvolucionService) {
    this.form = this.fb.group({
      fecha: [''],
      diagnostico: ['', [Validators.required, Validators.maxLength(2000)]],
      tratamiento: ['', [Validators.required, Validators.maxLength(2000)]],
      descripcion: ['', Validators.maxLength(4000)],
      piezasDentales: ['', Validators.maxLength(200)],
      materialesUsados: ['', Validators.maxLength(1000)],

      observaciones: ['', [Validators.required, Validators.maxLength(2000)]],
      codigoCie10: ['', Validators.maxLength(10)]
    });
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['historiaClinicaId'] && this.historiaClinicaId) {
      this.cargar();
    }
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  cargar(): void {
    if (!this.historiaClinicaId) return;
    this.cargando = true;
    this.evolucionService.listar(this.historiaClinicaId)
      .pipe(takeUntil(this.destroy$), finalize(() => { this.cargando = false; }))
      .subscribe({
        next: (lista) => { this.evoluciones = lista; },
        error: (err) => { this.errorMessage = err?.error?.message || 'No se pudieron cargar las evoluciones.'; }
      });
  }

  ahoraLocal(): string {
    const d = new Date();
    d.setMinutes(d.getMinutes() - d.getTimezoneOffset());
    return d.toISOString().slice(0, 16);
  }

  abrirFormulario(): void {
    this.form.reset({ fecha: this.ahoraLocal() });
    this.errorMessage = '';
    this.mostrarFormulario = true;
  }

  cerrarFormulario(): void {
    this.mostrarFormulario = false;
  }

  guardar(): void {
    if (!this.historiaClinicaId || this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.value;
    const request: EvolucionRequest = {
      fecha: v.fecha ? `${v.fecha}:00` : undefined,
      diagnostico: v.diagnostico,
      tratamiento: v.tratamiento,
      descripcion: v.descripcion || undefined,
      piezasDentales: v.piezasDentales || undefined,
      materialesUsados: v.materialesUsados || undefined,
      observaciones: v.observaciones,
      codigoCie10: v.codigoCie10 || undefined
    };
    this.guardando = true;
    this.errorMessage = '';
    this.evolucionService.crear(this.historiaClinicaId, request)
      .pipe(takeUntil(this.destroy$), finalize(() => { this.guardando = false; }))
      .subscribe({
        next: () => {
          this.mostrarFormulario = false;
          this.cargar();
        },
        error: (err) => { this.errorMessage = err?.error?.message || 'No se pudo guardar la evolución.'; }
      });
  }

  anular(ev: EvolucionResponse): void {
    if (!this.historiaClinicaId) return;
    const motivo = prompt('Motivo de la anulación (obligatorio). La evolución se conserva marcada como anulada:');
    if (motivo === null) return;
    if (!motivo.trim()) {
      this.errorMessage = 'Debe indicar el motivo de la anulación.';
      return;
    }
    this.evolucionService.anular(this.historiaClinicaId, ev.id, motivo.trim())
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: () => this.cargar(),
        error: (err) => { this.errorMessage = err?.error?.message || 'No se pudo anular la evolución.'; }
      });
  }
}
