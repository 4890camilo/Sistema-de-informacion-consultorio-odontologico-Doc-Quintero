import { Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Subject } from 'rxjs';
import { finalize, takeUntil } from 'rxjs/operators';
import { AgendaService, DiaSemana, Franja } from '../../services/agenda.service';

interface FilaFranja { dia: DiaSemana; inicio: string; fin: string; }

@Component({
  selector: 'app-horario-edit',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <div class="horario">
      <div class="encabezado">
        <h2>Horario de atención</h2>
        <a routerLink="/auth/usuarios">Volver a usuarios</a>
      </div>
      <p class="nota">{{ nombre || odontologoId }}. Las citas solo se pueden agendar dentro de estas franjas.
        <span *ngIf="esPorDefecto">Hoy usa el horario por defecto.</span></p>

      <div class="mensaje error" *ngIf="errorMessage">{{ errorMessage }}</div>
      <div class="mensaje ok" *ngIf="successMessage">{{ successMessage }}</div>
      <p *ngIf="cargando">Cargando horario...</p>

      <div class="tabla-wrap" *ngIf="!cargando">
        <table>
          <thead><tr><th>Día</th><th>Desde</th><th>Hasta</th><th></th></tr></thead>
          <tbody>
            <tr *ngFor="let f of filas; let i = index">
              <td>
                <select [(ngModel)]="f.dia" [name]="'dia' + i" aria-label="Día">
                  <option *ngFor="let d of dias" [value]="d.valor">{{ d.etiqueta }}</option>
                </select>
              </td>
              <td><input type="time" [(ngModel)]="f.inicio" [name]="'inicio' + i" aria-label="Desde"></td>
              <td><input type="time" [(ngModel)]="f.fin" [name]="'fin' + i" aria-label="Hasta"></td>
              <td><button type="button" class="btn-link peligro" (click)="quitar(i)">Quitar</button></td>
            </tr>
          </tbody>
        </table>
      </div>

      <div class="acciones">
        <button type="button" class="btn btn-secondary" (click)="agregar()">+ Agregar franja</button>
        <button type="button" class="btn btn-primary" (click)="guardar()" [disabled]="guardando || filas.length === 0">
          {{ guardando ? 'Guardando...' : 'Guardar horario' }}
        </button>
      </div>
    </div>
  `,
  styles: [`
    .horario { max-width: 760px; margin: 2rem auto; padding: 0 1rem; display: flex; flex-direction: column; gap: 1rem; }
    .encabezado { display: flex; justify-content: space-between; align-items: center; }
    .encabezado h2 { margin: 0; }
    .nota { color: var(--text-muted); margin: 0; }
    .tabla-wrap { overflow-x: auto; background: white; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.05); }
    table { width: 100%; border-collapse: collapse; }
    th, td { text-align: left; padding: 0.6rem 0.75rem; border-bottom: 1px solid var(--border); }
    select, input { padding: 0.4rem; border: 1px solid var(--border); border-radius: 6px; font: inherit; }
    .acciones { display: flex; justify-content: space-between; gap: 0.5rem; flex-wrap: wrap; }
    .btn-link { background: none; border: none; cursor: pointer; }
    .btn-link.peligro { color: var(--error); }
    .mensaje { padding: 0.75rem; border-radius: 6px; }
    .mensaje.error { background: #fff5f5; color: var(--error); }
    .mensaje.ok { background: #e6fffa; color: #2c7a7b; }
  `]
})
export class HorarioEditComponent implements OnInit, OnDestroy {
  odontologoId = '';
  nombre = '';
  filas: FilaFranja[] = [];
  esPorDefecto = false;
  cargando = false;
  guardando = false;
  errorMessage = '';
  successMessage = '';
  private destroy$ = new Subject<void>();

  readonly dias: { valor: DiaSemana; etiqueta: string }[] = [
    { valor: 'MONDAY', etiqueta: 'Lunes' }, { valor: 'TUESDAY', etiqueta: 'Martes' },
    { valor: 'WEDNESDAY', etiqueta: 'Miércoles' }, { valor: 'THURSDAY', etiqueta: 'Jueves' },
    { valor: 'FRIDAY', etiqueta: 'Viernes' }, { valor: 'SATURDAY', etiqueta: 'Sábado' },
    { valor: 'SUNDAY', etiqueta: 'Domingo' }
  ];

  constructor(private route: ActivatedRoute, private agendaService: AgendaService) {}

  ngOnInit(): void {
    this.odontologoId = this.route.snapshot.paramMap.get('id') || '';
    this.nombre = this.route.snapshot.queryParamMap.get('nombre') || '';
    this.cargando = true;
    this.agendaService.obtenerHorario(this.odontologoId)
      .pipe(takeUntil(this.destroy$), finalize(() => { this.cargando = false; }))
      .subscribe({
        next: (h) => {
          this.esPorDefecto = !h.id;
          this.filas = (h.franjas || []).map(f => ({ dia: f.dia, inicio: f.inicio.substring(0, 5), fin: f.fin.substring(0, 5) }));
        },
        error: (err) => { this.errorMessage = err?.error?.message || 'No se pudo cargar el horario.'; }
      });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  agregar(): void {
    this.filas.push({ dia: 'MONDAY', inicio: '08:00', fin: '12:00' });
  }

  quitar(i: number): void {
    this.filas.splice(i, 1);
  }

  guardar(): void {
    this.errorMessage = '';
    this.successMessage = '';
    const franjas: Franja[] = this.filas.map(f => ({ dia: f.dia, inicio: f.inicio, fin: f.fin }));
    this.guardando = true;
    this.agendaService.guardarHorario(this.odontologoId, franjas)
      .pipe(takeUntil(this.destroy$), finalize(() => { this.guardando = false; }))
      .subscribe({
        next: () => { this.esPorDefecto = false; this.successMessage = 'Horario guardado.'; },
        error: (err) => { this.errorMessage = err?.error?.message || 'No se pudo guardar el horario.'; }
      });
  }
}
