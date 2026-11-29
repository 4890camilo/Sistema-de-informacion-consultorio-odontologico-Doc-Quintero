import { Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Subject } from 'rxjs';
import { finalize, takeUntil } from 'rxjs/operators';
import { RolUsuario, Usuario, UsuarioService, UsuarioUpdateRequest } from '../../services/usuario.service';

@Component({
  selector: 'app-usuario-list',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="usuarios">
      <div class="encabezado">
        <h2>Usuarios</h2>
        <a class="btn btn-primary" routerLink="/auth/register">Nuevo usuario</a>
      </div>

      <div class="mensaje error" *ngIf="errorMessage">{{ errorMessage }}</div>
      <div class="mensaje ok" *ngIf="successMessage">{{ successMessage }}</div>
      <p *ngIf="cargando">Cargando usuarios...</p>

      <div class="tabla-wrap" *ngIf="!cargando">
        <table>
          <thead>
            <tr><th>Nombre</th><th>Correo</th><th>Roles</th><th>Estado</th><th></th></tr>
          </thead>
          <tbody>
            <ng-container *ngFor="let u of usuarios">
              <tr [class.inactivo]="!u.active">
                <td>{{ u.nombre }}</td>
                <td>{{ u.email }}</td>
                <td>{{ etiquetasRoles(u.roles) }}</td>
                <td>
                  <span class="badge" [class.badge-off]="!u.active">{{ u.active ? 'Activo' : 'Desactivado' }}</span>
                </td>
                <td class="acciones">
                  <button type="button" class="btn-link" (click)="editar(u)">Editar</button>
                  <a class="btn-link" *ngIf="u.roles.includes('ODONTOLOGO')" [routerLink]="['/auth/usuarios', u.id, 'horario']"
                     [queryParams]="{ nombre: u.nombre }">Horario</a>
                  <button type="button" class="btn-link peligro" *ngIf="u.active" (click)="desactivar(u)">Desactivar</button>
                  <button type="button" class="btn-link" *ngIf="!u.active" (click)="activar(u)">Activar</button>
                </td>
              </tr>
              <tr *ngIf="editandoId === u.id" class="fila-edicion">
                <td colspan="5">
                  <form [formGroup]="form" (ngSubmit)="guardar(u)">
                    <div class="campos">
                      <label>Nombre <input type="text" formControlName="nombre"></label>
                      <label>Correo <input type="email" formControlName="email"></label>
                      <label>Nueva contraseña (opcional)
                        <input type="password" formControlName="password" autocomplete="new-password" placeholder="Dejar vacía para no cambiarla">
                      </label>
                    </div>
                    <fieldset class="roles">
                      <legend>Roles</legend>
                      <label *ngFor="let r of rolesDisponibles">
                        <input type="checkbox" [checked]="rolesSeleccionados.includes(r.valor)" (change)="alternarRol(r.valor)"> {{ r.etiqueta }}
                      </label>
                    </fieldset>
                    <small class="error" *ngIf="form.get('password')?.errors?.['minlength']">La contraseña debe tener al menos 6 caracteres.</small>
                    <small class="error" *ngIf="rolesSeleccionados.length === 0">Seleccione al menos un rol.</small>
                    <div class="botones">
                      <button type="button" class="btn btn-secondary" (click)="editandoId = null" [disabled]="guardando">Cancelar</button>
                      <button type="submit" class="btn btn-primary" [disabled]="form.invalid || rolesSeleccionados.length === 0 || guardando">
                        {{ guardando ? 'Guardando...' : 'Guardar cambios' }}
                      </button>
                    </div>
                  </form>
                </td>
              </tr>
            </ng-container>
          </tbody>
        </table>
      </div>
      <p class="nota">Las cuentas no se eliminan: al desactivarlas dejan de poder iniciar sesión y se conserva quién registró cada atención.</p>
    </div>
  `,
  styles: [`
    .usuarios { max-width: 1100px; margin: 2rem auto; padding: 0 1rem; display: flex; flex-direction: column; gap: 1rem; }
    .encabezado { display: flex; justify-content: space-between; align-items: center; }
    .encabezado h2 { margin: 0; }
    .tabla-wrap { overflow-x: auto; background: white; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.05); }
    table { width: 100%; border-collapse: collapse; }
    th, td { text-align: left; padding: 0.75rem 1rem; border-bottom: 1px solid var(--border); vertical-align: top; }
    th { font-weight: 600; color: var(--text-muted); font-size: 0.85rem; }
    tr.inactivo td { color: var(--text-muted); }
    .acciones { white-space: nowrap; text-align: right; }
    .btn-link { background: none; border: none; color: var(--teal-deep); cursor: pointer; padding: 0 0.5rem; }
    .btn-link.peligro { color: var(--error); }
    .badge { padding: 0.2rem 0.5rem; border-radius: 4px; font-size: 0.75rem; background: #e6fffa; color: #2c7a7b; }
    .badge-off { background: #fff5f5; color: #c53030; }
    .fila-edicion td { background: #f8fafc; }
    .fila-edicion form { display: flex; flex-direction: column; gap: 0.75rem; }
    .campos { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 0.75rem; }
    .campos label { display: flex; flex-direction: column; gap: 0.25rem; font-size: 0.85rem; }
    .campos input { padding: 0.5rem; border: 1px solid var(--border); border-radius: 6px; font: inherit; }
    .roles { border: 1px solid var(--border); border-radius: 6px; display: flex; flex-wrap: wrap; gap: 1rem; padding: 0.5rem 1rem; }
    .botones { display: flex; justify-content: flex-end; gap: 0.5rem; }
    .error { color: var(--error); }
    .mensaje { padding: 0.75rem; border-radius: 6px; }
    .mensaje.error { background: #fff5f5; }
    .mensaje.ok { background: #e6fffa; color: #2c7a7b; }
    .nota { color: var(--text-muted); font-size: 0.85rem; margin: 0; }
  `]
})
export class UsuarioListComponent implements OnInit, OnDestroy {
  usuarios: Usuario[] = [];
  cargando = false;
  guardando = false;
  errorMessage = '';
  successMessage = '';
  editandoId: string | null = null;
  rolesSeleccionados: RolUsuario[] = [];
  form: FormGroup;

  readonly rolesDisponibles: { valor: RolUsuario; etiqueta: string }[] = [
    { valor: 'ADMINISTRADOR', etiqueta: 'Administrador' },
    { valor: 'ODONTOLOGO', etiqueta: 'Odontólogo' },
    { valor: 'AUXILIAR', etiqueta: 'Auxiliar' }
  ];

  private destroy$ = new Subject<void>();

  constructor(private fb: FormBuilder, private usuarioService: UsuarioService) {
    this.form = this.fb.group({
      nombre: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      password: ['', Validators.minLength(6)]
    });
  }

  ngOnInit(): void {
    this.cargar();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  cargar(): void {
    this.cargando = true;
    this.usuarioService.listar()
      .pipe(takeUntil(this.destroy$), finalize(() => { this.cargando = false; }))
      .subscribe({
        next: (lista) => { this.usuarios = lista; },
        error: (err) => { this.errorMessage = this.mensajeDe(err, 'No se pudieron cargar los usuarios.'); }
      });
  }

  etiquetasRoles(roles: RolUsuario[]): string {
    const nombres: Record<string, string> = {
      ADMINISTRADOR: 'Administrador', ADMIN: 'Administrador', ODONTOLOGO: 'Odontólogo',
      AUXILIAR: 'Auxiliar', RECEPCIONISTA: 'Recepcionista', ASISTENTE: 'Asistente'
    };
    return Array.from(new Set((roles || []).map(r => nombres[r] || r))).join(', ');
  }

  editar(u: Usuario): void {
    this.limpiarMensajes();
    this.editandoId = u.id;

    this.rolesSeleccionados = Array.from(new Set((u.roles || []).map(r => r === 'ADMIN' ? 'ADMINISTRADOR' : r)));
    this.form.reset({ nombre: u.nombre, email: u.email, password: '' });
  }

  alternarRol(rol: RolUsuario): void {
    this.rolesSeleccionados = this.rolesSeleccionados.includes(rol)
      ? this.rolesSeleccionados.filter(r => r !== rol)
      : [...this.rolesSeleccionados, rol];
  }

  guardar(u: Usuario): void {
    if (this.form.invalid || this.rolesSeleccionados.length === 0) return;
    const v = this.form.value;
    const request: UsuarioUpdateRequest = {
      nombre: v.nombre,
      email: v.email,
      roles: this.rolesSeleccionados,
      password: v.password ? v.password : undefined
    };
    this.guardando = true;
    this.limpiarMensajes();
    this.usuarioService.actualizar(u.id, request)
      .pipe(takeUntil(this.destroy$), finalize(() => { this.guardando = false; }))
      .subscribe({
        next: (actualizado) => {
          this.reemplazar(actualizado);
          this.editandoId = null;
          this.successMessage = `Cuenta de ${actualizado.nombre} actualizada.`;
        },
        error: (err) => { this.errorMessage = this.mensajeDe(err, 'No se pudo guardar la cuenta.'); }
      });
  }

  desactivar(u: Usuario): void {
    if (!confirm(`¿Desactivar la cuenta de ${u.nombre}? No podrá iniciar sesión hasta que se reactive.`)) return;
    this.limpiarMensajes();
    this.usuarioService.desactivar(u.id).pipe(takeUntil(this.destroy$)).subscribe({
      next: (r) => { this.reemplazar(r); this.successMessage = `Cuenta de ${r.nombre} desactivada.`; },
      error: (err) => { this.errorMessage = this.mensajeDe(err, 'No se pudo desactivar la cuenta.'); }
    });
  }

  activar(u: Usuario): void {
    this.limpiarMensajes();
    this.usuarioService.activar(u.id).pipe(takeUntil(this.destroy$)).subscribe({
      next: (r) => { this.reemplazar(r); this.successMessage = `Cuenta de ${r.nombre} reactivada.`; },
      error: (err) => { this.errorMessage = this.mensajeDe(err, 'No se pudo activar la cuenta.'); }
    });
  }

  private reemplazar(u: Usuario): void {
    this.usuarios = this.usuarios.map(x => x.id === u.id ? u : x);
  }

  private limpiarMensajes(): void {
    this.errorMessage = '';
    this.successMessage = '';
  }

  private mensajeDe(err: any, porDefecto: string): string {
    const e = err?.error;
    if (e?.message) return e.message;

    if (e && typeof e === 'object') {
      const valores = Object.values(e).filter(v => typeof v === 'string');
      if (valores.length) return valores.join(' ');
    }
    return porDefecto;
  }
}
