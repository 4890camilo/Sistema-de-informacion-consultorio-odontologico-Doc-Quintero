import { Component, Input, OnChanges, OnDestroy, SimpleChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Subject } from 'rxjs';
import { finalize, takeUntil } from 'rxjs/operators';
import { Documento, DocumentoService, TipoDocumento } from '../../services/documento.service';

@Component({
  selector: 'app-documento-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="documentos">
      <h3>Documentos</h3>
      <div class="mensaje error" *ngIf="errorMessage">{{ errorMessage }}</div>

      <form class="subir" (ngSubmit)="subir()">
        <select [(ngModel)]="tipo" name="tipo" aria-label="Tipo de documento">
          <option *ngFor="let t of tipos" [value]="t.valor">{{ t.etiqueta }}</option>
        </select>
        <input type="text" [(ngModel)]="descripcion" name="descripcion" placeholder="Descripción (opcional)" maxlength="300">
        <input type="file" accept=".pdf,.jpg,.jpeg,.png,application/pdf,image/jpeg,image/png" (change)="elegir($event)" #archivo>
        <button type="submit" class="btn btn-primary" [disabled]="!seleccionado || subiendo">
          {{ subiendo ? 'Subiendo...' : 'Subir' }}
        </button>
      </form>
      <small class="nota">PDF, JPG o PNG de máximo 10 MB. Los archivos se guardan cifrados.</small>

      <p class="vacio" *ngIf="cargando">Cargando documentos...</p>
      <p class="vacio" *ngIf="!cargando && documentos.length === 0">No hay documentos adjuntos.</p>

      <div class="tabla-wrap" *ngIf="documentos.length > 0">
        <table>
          <thead><tr><th>Nombre</th><th>Tipo</th><th>Fecha</th><th>Subido por</th><th></th></tr></thead>
          <tbody>
            <tr *ngFor="let d of documentos">
              <td>{{ d.nombre }}<div *ngIf="d.descripcion"><small>{{ d.descripcion }}</small></div></td>
              <td>{{ etiqueta(d.tipo) }}</td>
              <td>{{ d.uploadedAt | date:'dd/MM/yyyy HH:mm' }}</td>
              <td>{{ d.subidoPor }}</td>
              <td class="acciones">
                <button type="button" class="btn-link" (click)="descargar(d)">Descargar</button>
                <button type="button" class="btn-link peligro" (click)="anular(d)">Anular</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  `,
  styles: [`
    .documentos { display: flex; flex-direction: column; gap: 0.75rem; }
    .documentos h3 { margin: 0; }
    .subir { display: flex; flex-wrap: wrap; gap: 0.5rem; align-items: center; }
    .subir select, .subir input[type=text] { padding: 0.5rem; border: 1px solid var(--border); border-radius: 6px; font: inherit; }
    .subir input[type=text] { flex: 1; min-width: 180px; }
    .nota, .vacio { color: var(--text-muted); margin: 0; }
    .tabla-wrap { overflow-x: auto; }
    table { width: 100%; border-collapse: collapse; }
    th, td { text-align: left; padding: 0.6rem 0.75rem; border-bottom: 1px solid var(--border); vertical-align: top; }
    th { font-size: 0.85rem; color: var(--text-muted); }
    .acciones { white-space: nowrap; text-align: right; }
    .btn-link { background: none; border: none; color: var(--teal-deep); cursor: pointer; padding: 0 0.4rem; }
    .btn-link.peligro { color: var(--error); }
    .mensaje.error { background: #fff5f5; color: var(--error); padding: 0.75rem; border-radius: 6px; }
  `]
})
export class DocumentoListComponent implements OnChanges, OnDestroy {
  @Input() pacienteId: string | null = null;
  @Input() historiaClinicaId: string | null = null;

  documentos: Documento[] = [];
  tipo: TipoDocumento = 'RADIOGRAFIA';
  descripcion = '';
  seleccionado: File | null = null;
  cargando = false;
  subiendo = false;
  errorMessage = '';
  private destroy$ = new Subject<void>();

  readonly tipos: { valor: TipoDocumento; etiqueta: string }[] = [
    { valor: 'RADIOGRAFIA', etiqueta: 'Radiografía' },
    { valor: 'CONSENTIMIENTO', etiqueta: 'Consentimiento' },
    { valor: 'IMAGEN_CLINICA', etiqueta: 'Imagen clínica' },
    { valor: 'RECETA', etiqueta: 'Receta' },
    { valor: 'OTRO', etiqueta: 'Otro' }
  ];

  constructor(private documentoService: DocumentoService) {}

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['pacienteId'] && this.pacienteId) {
      this.cargar();
    }
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  etiqueta(tipo: TipoDocumento): string {
    return this.tipos.find(t => t.valor === tipo)?.etiqueta || tipo;
  }

  cargar(): void {
    if (!this.pacienteId) return;
    this.cargando = true;
    this.documentoService.listar(this.pacienteId)
      .pipe(takeUntil(this.destroy$), finalize(() => { this.cargando = false; }))
      .subscribe({
        next: (docs) => { this.documentos = docs; },
        error: (err) => { this.errorMessage = err?.error?.message || 'No se pudieron cargar los documentos.'; }
      });
  }

  elegir(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files && input.files.length ? input.files[0] : null;
    this.errorMessage = '';
    if (file && file.size > 10 * 1024 * 1024) {
      this.errorMessage = 'El archivo supera el tamaño máximo de 10 MB.';
      this.seleccionado = null;
      input.value = '';
      return;
    }
    this.seleccionado = file;
  }

  subir(): void {
    if (!this.pacienteId || !this.seleccionado) return;
    this.subiendo = true;
    this.errorMessage = '';
    this.documentoService.subir(this.pacienteId, this.historiaClinicaId, this.tipo, this.descripcion, this.seleccionado)
      .pipe(takeUntil(this.destroy$), finalize(() => { this.subiendo = false; }))
      .subscribe({
        next: () => {
          this.seleccionado = null;
          this.descripcion = '';
          const input = document.querySelector<HTMLInputElement>('app-documento-list input[type=file]');
          if (input) input.value = '';
          this.cargar();
        },
        error: (err) => { this.errorMessage = err?.error?.message || 'No se pudo subir el documento.'; }
      });
  }

  descargar(d: Documento): void {
    this.documentoService.descargar(d.id).pipe(takeUntil(this.destroy$)).subscribe({
      next: (blob) => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = d.nombre;
        a.click();
        setTimeout(() => URL.revokeObjectURL(url), 1000);
      },
      error: () => { this.errorMessage = 'No se pudo descargar el documento.'; }
    });
  }

  anular(d: Documento): void {
    const motivo = prompt(`Motivo para anular "${d.nombre}" (obligatorio):`);
    if (motivo === null) return;
    if (!motivo.trim()) {
      this.errorMessage = 'Debe indicar el motivo de la anulación.';
      return;
    }
    this.documentoService.anular(d.id, motivo.trim()).pipe(takeUntil(this.destroy$)).subscribe({
      next: () => this.cargar(),
      error: (err) => { this.errorMessage = err?.error?.message || 'No se pudo anular el documento.'; }
    });
  }
}
