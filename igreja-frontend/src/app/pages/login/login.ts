import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { mensagemErro } from '../../core/models';

/**
 * Tela de login (primeira tela do sistema): somente Pastor e Tesoureiro acessam,
 * com o e-mail do cadastro do membro. Inclui "Esqueci minha senha" — a senha é
 * redefinida pelo outro responsável na tela Trocar Senhas.
 */
@Component({
  selector: 'app-login',
  imports: [CommonModule, FormsModule],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class LoginComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  email = '';
  senha = '';
  erro = signal('');
  enviando = signal(false);

  modoEsqueci = signal(false);
  emailEsqueci = '';
  mensagemEsqueci = signal('');

  entrar(): void {
    this.erro.set('');
    if (!this.email.trim() || !this.senha) {
      this.erro.set('Informe o e-mail e a senha.');
      return;
    }
    this.enviando.set(true);
    this.auth.login(this.email.trim(), this.senha).subscribe({
      next: (usuario) => {
        this.enviando.set(false);
        this.router.navigate([usuario.trocarSenhaObrigatorio ? '/trocar-senha' : '/dashboard']);
      },
      error: (err) => {
        this.enviando.set(false);
        this.erro.set(mensagemErro(err));
      },
    });
  }

  alternarEsqueci(): void {
    this.modoEsqueci.update((v) => !v);
    this.mensagemEsqueci.set('');
    this.erro.set('');
    if (this.modoEsqueci()) {
      this.emailEsqueci = this.email;
    }
  }

  enviarEsqueci(): void {
    this.erro.set('');
    this.mensagemEsqueci.set('');
    if (!this.emailEsqueci.trim()) {
      this.erro.set('Informe o e-mail cadastrado.');
      return;
    }
    this.auth.esqueciSenha(this.emailEsqueci.trim()).subscribe({
      next: (resp) => this.mensagemEsqueci.set(resp.mensagem),
      error: (err) => this.erro.set(mensagemErro(err)),
    });
  }
}
