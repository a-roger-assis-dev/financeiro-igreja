import { Component, inject, signal } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs';
import { DashboardCardsService } from './core/dashboard-cards.service';
import { AuthService } from './core/auth.service';
import { rotuloCargoMembro } from './core/models';

@Component({
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  selector: 'app-root',
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  private readonly dashboardCards = inject(DashboardCardsService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  /** Modo escuro (dark) x claro (light); a preferência fica salva no navegador. */
  modoEscuro = signal(false);

  /** Usuário logado (Pastor/Tesoureiro), para exibir no menu lateral. */
  readonly usuario = this.auth.usuario;
  rotuloCargo = rotuloCargoMembro;

  /** A tela de login ocupa a tela inteira, sem o menu lateral. */
  telaLogin = signal(this.router.url.startsWith('/login'));

  constructor() {
    this.router.events
      .pipe(filter((e): e is NavigationEnd => e instanceof NavigationEnd))
      .subscribe((e) => this.telaLogin.set(e.urlAfterRedirects.startsWith('/login')));

    try {
      if (localStorage.getItem('igreja-tema') === 'dark') {
        this.modoEscuro.set(true);
        this.aplicarTema(true);
      }
    } catch {
      // sem localStorage (ex.: modo privado): segue no modo claro
    }
  }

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
