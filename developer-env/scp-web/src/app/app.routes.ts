import { Routes } from '@angular/router';
import { authGuard, rhGuard } from './core/guards/auth.guard';
import { LoginComponent } from './features/login/login.component';
import { PontoComponent } from './features/ponto/ponto.component';
import { EspelhoComponent } from './features/espelho/espelho.component';
import { SolicitacoesComponent } from './features/solicitacoes/solicitacoes.component';
import { AdminComponent } from './features/admin/admin.component';

export const routes: Routes = [
  { path: '', redirectTo: 'ponto', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'ponto', component: PontoComponent, canActivate: [authGuard] },
  { path: 'espelho', component: EspelhoComponent, canActivate: [authGuard] },
  { path: 'solicitacoes', component: SolicitacoesComponent, canActivate: [authGuard] },
  { path: 'admin', component: AdminComponent, canActivate: [authGuard, rhGuard] },
  { path: '**', redirectTo: 'ponto' }
];
