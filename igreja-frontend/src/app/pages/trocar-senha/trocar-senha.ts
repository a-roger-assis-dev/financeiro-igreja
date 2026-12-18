import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { UsuarioAutenticado, mensagemErro, rotuloCargoMembro } from '../../core/models';

/**
 * Trocar Senhas (somente Pastor/Tesoureiro logado):
 * 1) trocar a própria senha informando a atual;
 * 2) redefinir a senha do outro autorizado (fluxo "esqueci a senha") — a nova senha
 *    fica temporária e ele deverá trocá-la no próximo acesso.
 */
@Component({
  selector: 'app-trocar-senha',
  imports: [CommonModule, FormsModule],
  templateUrl: './trocar-senha.html',
})
export class TrocarSenhaComponent implements OnInit {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  rotuloCargo = rotuloCargoMembro;
  usuario = this.auth.usuario;
  autorizados = signal<UsuarioAutenticado[]>([]);
  erro = signal('');
  sucesso = signal('');

  // Minha senha
  senhaAtual = '';
  novaSenha = '';
  confirmarSenha = '';
  salvandoPropria = signal(false);

  // Redefinir senha de outro autorizado
  alvoMembroId: number | null = null;
  novaSenhaAlvo = '';
  confirmarSenhaAlvo = '';
  salvandoAlvo = signal(false);

  ngOnInit(): void {
    this.carregarAutorizados();
  }

  get obrigatoria(): boolean {
    return this.usuario()?.trocarSenhaObrigatorio === true;
  }

  carregarAutorizados(): void {
    this.auth.listarAutorizados().subscribe({
      next: (lista) => this.autorizados.set(lista),
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }

  trocarPropria(): void {
    this.limparMensagens();
    if (!this.senhaAtual || !this.novaSenha) {
      this.erro.set('Informe a senha atual e a nova senha.');
      return;
    }
    if (this.novaSenha.length < 6) {
      this.erro.set('A nova senha deve ter pelo menos 6 caracteres.');
      return;
    }
    if (this.novaSenha !== this.confirmarSenha) {
      this.erro.set('A confirmação não confere com a nova senha.');
      return;
    }
    this.salvandoPropria.set(true);
    this.auth.trocarSenhaPropria(this.senhaAtual, this.novaSenha).subscribe({
      next: () => {
        this.salvandoPropria.set(false);
        this.senhaAtual = '';
        this.novaSenha = '';
        this.confirmarSenha = '';
        this.sucesso.set('Sua senha foi trocada com sucesso.');
        this.carregarAutorizados();
        if (this.obrigatoria) {
          this.router.navigate(['/dashboard']);
        }
      },
      error: (err) => {
        this.salvandoPropria.set(false);
        this.erro.set(mensagemErro(err));
      },
    });
  }

  redefinirOutro(): void {
    this.limparMensagens();
    if (!this.alvoMembroId) {
      this.erro.set('Selecione qual pastor/tesoureiro terá a senha redefinida.');
      return;
    }
    if (this.novaSenhaAlvo.length < 6) {
      this.erro.set('A nova senha deve ter pelo menos 6 caracteres.');
      return;
    }
    if (this.novaSenhaAlvo !== this.confirmarSenhaAlvo) {
      this.erro.set('A confirmação não confere com a nova senha.');
      return;
    }
    this.salvandoAlvo.set(true);
    this.auth.redefinirSenha(Number(this.alvoMembroId), this.novaSenhaAlvo).subscribe({
      next: (alvo) => {
        this.salvandoAlvo.set(false);
        this.novaSenhaAlvo = '';
        this.confirmarSenhaAlvo = '';
        this.sucesso.set(
          `Senha de ${alvo.nome} redefinida. Ela é temporária: ele deverá trocá-la no próximo acesso.`,
        );
        this.carregarAutorizados();
      },
      error: (err) => {
        this.salvandoAlvo.set(false);
        this.erro.set(mensagemErro(err));
      },
    });
  }

  voltar(): void {
    this.router.navigate(['/dashboard']);
  }

  private limparMensagens(): void {
    this.erro.set('');
    this.sucesso.set('');
  }
}
