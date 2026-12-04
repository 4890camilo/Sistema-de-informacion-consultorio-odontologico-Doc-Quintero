import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { CitaListComponent } from './cita-list/cita-list';
import { CitaCreateComponent } from './cita-create/cita-create';
import { CitaEditComponent } from './cita-edit/cita-edit';
import { AgendaSemanalComponent } from './agenda-semanal/agenda-semanal';
import { CitasPacienteComponent } from './citas-paciente/citas-paciente';
import { roleGuard } from '../auth/role.guard';
import { ROLES_AGENDA } from '../auth/roles';

const routes: Routes = [
  { path: 'list', component: CitaListComponent },
  { path: 'semanal', component: AgendaSemanalComponent },

  { path: 'paciente/:id', component: CitasPacienteComponent },
  { path: 'create', component: CitaCreateComponent, canActivate: [roleGuard], data: { roles: ROLES_AGENDA } },
  { path: 'edit/:id', component: CitaEditComponent, canActivate: [roleGuard], data: { roles: ROLES_AGENDA } },
  { path: '', redirectTo: 'semanal', pathMatch: 'full' }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class CitasRoutingModule {}
