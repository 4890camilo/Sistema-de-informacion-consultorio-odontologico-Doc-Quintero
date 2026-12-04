import { Routes } from '@angular/router';
import { authGuard } from './auth/auth.guard';
import { roleGuard } from './auth/role.guard';
import { ROLES_ADMIN, ROLES_CLINICO, ROLES_TODOS } from './auth/roles';

export const routes: Routes = [
  {
    path: 'auth',
    loadChildren: () => import('./auth/auth-module').then(m => m.AuthModule)
  },
  {
    path: 'pacientes',
    canActivate: [authGuard, roleGuard],
    data: { roles: ROLES_TODOS },
    loadChildren: () => import('./pacientes/pacientes-module').then(m => m.PacientesModule)
  },
  {
    path: 'citas',
    canActivate: [authGuard, roleGuard],
    data: { roles: ROLES_TODOS },
    loadChildren: () => import('./citas/citas-module').then(m => m.CitasModule)
  },
  {
    path: 'historiaclinica',
    canActivate: [authGuard, roleGuard],
    data: { roles: ROLES_CLINICO },
    loadChildren: () => import('./historiaclinica/historiaclinica-module').then(m => m.HistoriaclinicaModule)
  },
  {
    path: 'reportes',
    canActivate: [authGuard, roleGuard],

    data: { roles: ROLES_CLINICO },
    loadChildren: () => import('./reportes/reportes-module').then(m => m.ReportesModule)
  },
  {
    path: '',
    redirectTo: '/auth/login',
    pathMatch: 'full'
  },
  {
    path: '**',
    redirectTo: '/auth/login'
  }
];
