import { Component, HostListener, inject, signal } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs';
import { DashboardCardsService } from './core/dashboard-cards.service';
import { AuthService } from './core/auth.service';
import { rotuloCargoMembro } from './core/models';
import { BrasaFundo } from './shared/brasa-fundo';

interface ItemNav {
  rota: string;
  rotulo: string;
  icone: string[];
  titulo?: string;
}

interface GrupoNav {
  titulo: string;
  itens: ItemNav[];
}

const NAV_GRUPOS: GrupoNav[] = [
  {
    titulo: 'Visão geral',
    itens: [
      {
        rota: '/dashboard',
        rotulo: 'Dashboard',
        icone: ['M3 20h18', 'M6 20v-7', 'M11 20V5', 'M16 20v-10', 'M21 20V9'],
      },
    ],
  },
  {
    titulo: 'Cadastros e lançamentos',
    itens: [
      {
        rota: '/membros',
        rotulo: 'Membros',
        icone: [
          'M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2',
          'M9 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8Z',
          'M22 21v-2a4 4 0 0 0-3-3.87',
          'M16 3.13a4 4 0 0 1 0 7.75',
        ],
      },
      {
        rota: '/departamentos',
        rotulo: 'Departamentos / Responsáveis',
        icone: [
          'M12 2 3 7v6c0 4.5 3.8 7.8 9 9 5.2-1.2 9-4.5 9-9V7l-9-5Z',
          'M9 12l2 2 4-4',
        ],
      },
      {
        rota: '/dizimos',
        rotulo: 'Dízimos',
        icone: [
          'M12 2 4 7v13h16V7l-8-5Z',
          'M9 20v-6h6v6',
          'M12 8v3',
        ],
      },
      {
        rota: '/ofertas',
        rotulo: 'Ofertas',
        icone: [
          'M20 12v10H4V12',
          'M2 7h20v5H2z',
          'M12 22V7',
          'M12 7H7.5a2.5 2.5 0 0 1 0-5C11 2 12 7 12 7Z',
          'M12 7h4.5a2.5 2.5 0 0 0 0-5C13 2 12 7 12 7Z',
        ],
      },
      {
        rota: '/despesas',
        rotulo: 'Despesas',
        icone: [
          'M6 2h12l3 3v17l-3-2-3 2-3-2-3 2-3-2-3 2V5l3-3Z',
          'M8 8h8',
          'M8 12h8',
          'M8 16h5',
        ],
      },
      {
        rota: '/patrimonio',
        rotulo: 'Patrimônio',
        icone: [
          'M3 22h18',
          'M6 18v-7',
          'M10 18v-7',
          'M14 18v-7',
          'M18 18v-7',
          'M2 10l10-7 10 7H2Z',
        ],
      },
      {
        rota: '/reservas-investimentos',
        rotulo: 'Reservas e Investimentos',
        icone: [
          'M4 4h16v16H4z',
          'M7 4v16',
          'M17 4v16',
          'M12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6Z',
        ],
      },
      {
        rota: '/planejamento',
        rotulo: 'Planejamento',
        icone: [
          'M9 2h6v4H9z',
          'M8 4H5v18h14V4h-3',
          'M9 11h6',
          'M9 15h6',
        ],
      },
      {
        rota: '/campanhas',
        rotulo: 'Campanhas',
        icone: [
          'M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20Z',
          'M12 6a6 6 0 1 0 0 12 6 6 0 0 0 0-12Z',
          'M12 10a2 2 0 1 0 0 4 2 2 0 0 0 0-4Z',
        ],
      },
    ],
  },
  {
    titulo: 'Prestação de contas',
    itens: [
      {
        rota: '/consulta-por-membro',
        rotulo: 'Consulta Histórico Membro',
        icone: [
          'm21 21-4.3-4.3',
          'M11 19a8 8 0 1 0 0-16 8 8 0 0 0 0 16Z',
        ],
      },
      {
        rota: '/recibo-pagamento',
        rotulo: 'Recibo de Pagamento',
        icone: [
          'M14 2H6v20h12V6l-4-4Z',
          'M14 2v4h4',
          'M9 12h6',
          'M9 16h6',
        ],
      },
      {
        rota: '/fechamento',
        rotulo: 'Fechamento do Mês',
        icone: [
          'M5 11h14v10H5z',
          'M8 11V7a4 4 0 0 1 8 0v4',
          'M12 15v2',
        ],
      },
      {
        rota: '/historico',
        rotulo: 'Auditoria',
        icone: [
          'M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10Z',
          'M9 12l2 2 4-4',
        ],
      },
    ],
  },
  {
    titulo: 'Sistema',
    itens: [
      {
        rota: '/trocar-senha',
        rotulo: 'Trocar Senhas',
        icone: [
          'm21 2-2 2',
          'M15.5 7.5 19 4l3 3-3.5 3.5',
          'M10.4 13.6a5.5 5.5 0 1 1-7.8 7.8 5.5 5.5 0 0 1 7.8-7.8Z',
          'm10.4 13.6 5.1-5.1',
        ],
      },
    ],
  },
];

const TITULOS_ROTA: Record<string, string> = {
  dashboard: 'Dashboard financeiro',
  membros: 'Membros',
  departamentos: 'Departamentos e responsáveis',
  dizimos: 'Dízimos',
  ofertas: 'Ofertas',
  despesas: 'Despesas',
  patrimonio: 'Patrimônio',
  'reservas-investimentos': 'Reservas e investimentos',
  planejamento: 'Planejamento',
  campanhas: 'Campanhas',
  'consulta-por-membro': 'Consulta histórico do membro',
  'recibo-pagamento': 'Recibo de pagamento',
  fechamento: 'Fechamento do mês',
  historico: 'Auditoria',
  'trocar-senha': 'Trocar senhas',
  login: 'Acesso restrito',
};

@Component({
  imports: [RouterOutlet, RouterLink, RouterLinkActive, BrasaFundo],
  selector: 'app-root',
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  private readonly dashboardCards = inject(DashboardCardsService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly grupos = NAV_GRUPOS;

  /** Modo escuro é o padrão da casa; a preferência clara/escura fica salva no navegador. */
  modoEscuro = signal(true);

  /** Gaveta de navegação em telas pequenas. */
  menuAberto = signal(false);
  tituloRota = signal('Dashboard financeiro');
  rotuloCargo = rotuloCargoMembro;

  readonly usuario = this.auth.usuario;
  readonly hoje = (() => {
    const texto = new Date().toLocaleDateString('pt-BR', {
      weekday: 'long',
      day: '2-digit',
      month: 'long',
    });
    return texto.charAt(0).toUpperCase() + texto.slice(1);
  })();

  /** A tela de login ocupa a tela inteira, sem o menu lateral. */
  telaLogin = signal(this.router.url.startsWith('/login'));

  constructor() {
    this.atualizarRota(this.router.url);
    this.router.events
      .pipe(filter((e): e is NavigationEnd => e instanceof NavigationEnd))
      .subscribe((e) => {
        this.telaLogin.set(e.urlAfterRedirects.startsWith('/login'));
        this.atualizarRota(e.urlAfterRedirects);
        this.menuAberto.set(false);
      });

    let salvo: string | null = null;
    try {
      salvo = localStorage.getItem('igreja-tema');
    } catch {
      // sem localStorage (ex.: modo privado): segue no escuro, padrão da casa
    }
    this.modoEscuro.set(salvo !== 'light');
    this.aplicarTema(this.modoEscuro());
  }

  @HostListener('document:keydown.escape')
  fecharMenuComEsc(): void {
    if (this.menuAberto()) this.menuAberto.set(false);
  }

  alternarMenu(): void {
    this.menuAberto.update((v) => !v);
  }

  fecharMenu(): void {
    this.menuAberto.set(false);
  }

  private atualizarRota(url: string): void {
    const primeira = url.split('?')[0].split('/').filter(Boolean)[0] ?? 'dashboard';
    this.tituloRota.set(this.rotulosRota[primeira] ?? 'Controle financeiro');
  }

  private rotulosRota = TITULOS_ROTA;

  alternarTema(): void {
    const novo = !this.modoEscuro();
    this.modoEscuro.set(novo);
    this.aplicarTema(novo);
    try {
      localStorage.setItem('igreja-tema', novo ? 'dark' : 'light');
    } catch {
      // ignora se o navegador bloquear o armazenamento
    }
  }

  private aplicarTema(escuro: boolean): void {
    document.documentElement.dataset['theme'] = escuro ? 'dark' : 'light';
  }

  /** Clicar em Dashboard no menu restaura todos os cards ocultos. */
  aoClicarDashboard(): void {
    this.dashboardCards.mostrarTodos();
  }

  /** Encerra a sessão e volta para a tela de login. */
  sair(): void {
    this.auth.logout().subscribe({
      complete: () => this.router.navigate(['/login']),
      error: () => {
        this.auth.limparSessao();
        this.router.navigate(['/login']);
      },
    });
  }
}
