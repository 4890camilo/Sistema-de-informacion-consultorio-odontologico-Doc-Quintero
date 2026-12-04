import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { LoginComponent } from './login/login';
import { RegisterComponent } from './register/register';
import { AdminGuard } from './admin.guard';
import { UsuarioListComponent } from './usuarios/usuario-list';
import { HorarioEditComponent } from './usuarios/horario-edit';

const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent, canActivate: [AdminGuard] },
  { path: 'usuarios', component: UsuarioListComponent, canActivate: [AdminGuard] },
  { path: 'usuarios/:id/horario', component: HorarioEditComponent, canActivate: [AdminGuard] },
  { path: '', redirectTo: 'login', pathMatch: 'full' }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class AuthRoutingModule {}
