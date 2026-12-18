import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { MensagemSimples, UsuarioAutenticado } from './models';

/** Sessão do usuário logado (Pastor/Tesoureiro), mantida em memória a partir da sessão do backend. */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/auth`;

  readonly usuario = signal<UsuarioAutenticado | null>(null);

  get autenticado(): boolean {
    return this.usuario() !== null;
  }

  login(email: string, senha: string): Observable<UsuarioAutenticado> {
    return this.http
      .post<UsuarioAutenticado>(`${this.base}/login`, { email, senha }, { withCredentials: true })
      .pipe(tap((u) => this.usuario.set(u)));
  }

  logout(): Observable<MensagemSimples> {
    return this.http
      .post<MensagemSimples>(`${this.base}/logout`, {}, { withCredentials: true })
      .pipe(tap(() => this.usuario.set(null)));
  }

  /** Revalida a sessão no backend (ex.: após F5); limpa o usuário em caso de erro. */
  carregarSessao(): Observable<UsuarioAutenticado> {
    return this.http
      .get<UsuarioAutenticado>(`${this.base}/me`, { withCredentials: true })
      .pipe(tap((u) => this.usuario.set(u)));
  }

  esqueciSenha(email: string): Observable<MensagemSimples> {
    return this.http.post<MensagemSimples>(`${this.base}/esqueci-senha`, { email }, { withCredentials: true });
  }

  listarAutorizados(): Observable<UsuarioAutenticado[]> {
    return this.http.get<UsuarioAutenticado[]>(`${this.base}/usuarios-autorizados`, { withCredentials: true });
  }

  trocarSenhaPropria(senhaAtual: string, novaSenha: string): Observable<UsuarioAutenticado> {
    return this.http
      .post<UsuarioAutenticado>(`${this.base}/trocar-senha`, { senhaAtual, novaSenha }, { withCredentials: true })
      .pipe(tap((u) => this.usuario.set(u)));
  }

  redefinirSenha(membroId: number, novaSenha: string): Observable<UsuarioAutenticado> {
    return this.http.post<UsuarioAutenticado>(
      `${this.base}/redefinir-senha`,
      { membroId, novaSenha },
      { withCredentials: true },
    );
  }

  /** Limpa a sessão local (usado pelo interceptor em respostas 401). */
  limparSessao(): void {
    this.usuario.set(null);
  }
}
