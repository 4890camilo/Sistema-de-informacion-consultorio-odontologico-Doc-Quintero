import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { AppointmentService } from '../../services/appointment.service';
import { PatientService } from '../../services/patient.service';
import { AppointmentResponse } from '../../models/appointment.model';

@Component({
  selector: 'app-citas-paciente',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <div class="page-container">
      <div class="page-header">
        <div class="page-header-text">
          <h1>Citas del paciente</h1>
          <p *ngIf="nombrePaciente">{{ nombrePaciente }}</p>
        </div>
        <a class="btn btn-secondary" routerLink="/pacientes/list">Volver a pacientes</a>
      </div>

      <div class="alert alert-error" *ngIf="errorMessage">{{ errorMessage }}</div>
      <p *ngIf="cargando">Cargando citas...</p>

      <ng-container *ngIf="!cargando && !errorMessage">
        <div class="empty-state" *ngIf="proximas.length === 0 && historicas.length === 0">
          <h3>No hay citas registradas para este paciente.</h3>
        </div>

        <section *ngIf="proximas.length > 0">
          <h2>Próximas</h2>
          <table class="tabla">
            <thead><tr><th>Fecha</th><th>Hora</th><th>Estado</th><th>Motivo</th></tr></thead>
            <tbody>
              <tr *ngFor="let c of proximas">
                <td>{{ c.fechaHora | date:'dd/MM/yyyy' }}</td>
                <td>{{ c.fechaHora | date:'HH:mm' }}</td>
                <td><span class="estado">{{ c.estado }}</span></td>
                <td>{{ c.tipo }}</td>
              </tr>
            </tbody>
          </table>
        </section>

        <section *ngIf="historicas.length > 0">
          <h2>Históricas</h2>
          <table class="tabla">
            <thead><tr><th>Fecha</th><th>Hora</th><th>Estado</th><th>Motivo</th></tr></thead>
            <tbody>
              <tr *ngFor="let c of historicas">
                <td>{{ c.fechaHora | date:'dd/MM/yyyy' }}</td>
                <td>{{ c.fechaHora | date:'HH:mm' }}</td>
                <td><span class="estado">{{ c.estado }}</span></td>
                <td>{{ c.tipo }}</td>
              </tr>
            </tbody>
          </table>
        </section>
      </ng-container>
    </div>
  `,
  styles: [`
    .tabla { width: 100%; border-collapse: collapse; margin-bottom: 1.5rem; }
    .tabla th, .tabla td { padding: 0.5rem; border-bottom: 1px solid var(--border, #ddd); text-align: left; }
    .estado { padding: 0.15rem 0.5rem; border-radius: 999px; background: #eef4f6; font-size: 0.85rem; }
    h2 { font-size: 1.1rem; margin: 1rem 0 0.5rem; }
  `]
})
export class CitasPacienteComponent implements OnInit {
  proximas: AppointmentResponse[] = [];
  historicas: AppointmentResponse[] = [];
  nombrePaciente = '';
  cargando = true;
  errorMessage = '';

  constructor(private route: ActivatedRoute, private citas: AppointmentService, private pacientes: PatientService) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id') || '';
    forkJoin({ citas: this.citas.getByPaciente(id), paciente: this.pacientes.getPatientById(id) }).subscribe({
      next: ({ citas, paciente }) => {
        this.nombrePaciente = `${paciente.firstName} ${paciente.lastName}`;
        const ahora = new Date();
        const orden = (a: AppointmentResponse, b: AppointmentResponse) => a.fechaHora.localeCompare(b.fechaHora);
        this.proximas = citas.filter(c => new Date(c.fechaHora) >= ahora).sort(orden);
        this.historicas = citas.filter(c => new Date(c.fechaHora) < ahora).sort((a, b) => orden(b, a));
        this.cargando = false;
      },
      error: (err) => {
        this.errorMessage = err?.error?.message || 'No se pudieron cargar las citas del paciente.';
        this.cargando = false;
      }
    });
  }
}
