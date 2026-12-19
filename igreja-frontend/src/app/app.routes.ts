import { Routes } from '@angular/router';
import { DashboardComponent } from './pages/dashboard/dashboard';
import { MembrosComponent } from './pages/membros/membros';
import { DepartamentosComponent } from './pages/departamentos/departamentos';
import { DizimosComponent } from './pages/dizimos/dizimos';
import { OfertasComponent } from './pages/ofertas/ofertas';
import { DespesasComponent } from './pages/despesas/despesas';
import { PatrimonioComponent } from './pages/patrimonio/patrimonio';
import { ReservasInvestimentosComponent } from './pages/reservas-investimentos/reservas-investimentos';
import { PlanejamentoComponent } from './pages/planejamento/planejamento';
import { CampanhasComponent } from './pages/campanhas/campanhas';
import { ConsultaPorMembroComponent } from './pages/consulta-por-membro/consulta-por-membro';
import { ReciboPagamentoComponent } from './pages/recibo-pagamento/recibo-pagamento';
import { FechamentoComponent } from './pages/fechamento/fechamento';
import { HistoricoComponent } from './pages/historico/historico';
import { LoginComponent } from './pages/login/login';
import { TrocarSenhaComponent } from './pages/trocar-senha/trocar-senha';
import { authGuard, loginGuard, trocarSenhaGuard } from './core/auth.guard';

export const routes: Routes = [
  // Primeira tela do sistema: o login (somente Pastor/Tesoureiro).
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: 'login', component: LoginComponent, canActivate: [loginGuard] },
  { path: 'trocar-senha', component: TrocarSenhaComponent, canActivate: [trocarSenhaGuard] },
  { path: 'dashboard', component: DashboardComponent, canActivate: [authGuard] },
  { path: 'membros', component: MembrosComponent, canActivate: [authGuard] },
  { path: 'departamentos', component: DepartamentosComponent, canActivate: [authGuard] },
  { path: 'dizimos', component: DizimosComponent, canActivate: [authGuard] },
  { path: 'ofertas', component: OfertasComponent, canActivate: [authGuard] },
  { path: 'despesas', component: DespesasComponent, canActivate: [authGuard] },
  { path: 'patrimonio', component: PatrimonioComponent, canActivate: [authGuard] },
  { path: 'reservas-investimentos', component: ReservasInvestimentosComponent, canActivate: [authGuard] },
  { path: 'planejamento', component: PlanejamentoComponent, canActivate: [authGuard] },
  { path: 'campanhas', component: CampanhasComponent, canActivate: [authGuard] },
  { path: 'consulta-por-membro', component: ConsultaPorMembroComponent, canActivate: [authGuard] },
  { path: 'recibo-pagamento', component: ReciboPagamentoComponent, canActivate: [authGuard] },
  { path: 'fechamento', component: FechamentoComponent, canActivate: [authGuard] },
  { path: 'historico', component: HistoricoComponent, canActivate: [authGuard] },
  { path: '**', redirectTo: 'login' },
];
