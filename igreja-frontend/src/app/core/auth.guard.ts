import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { AuthService } from './auth.service';

/** Garante a sessão (revalidando no backend após um F5) e devolve o usuário, ou null se não logado. */
async function sessaoAtual(): Promise<boolean> {
  const auth = inject(AuthService);
  if (auth.autenticado) {
    return true;
  }
  try {
    await firstValueFrom(auth.carregarSessao());
    return true;
  } catch {
    return false;
  }
}

/** Rotas do sistema: exige login; com troca de senha obrigatória, manda para a tela de trocar senha. */
export const authGuard: CanActivateFn = async () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (!(await sessaoAtual())) {
    return router.createUrlTree(['/login']);
  }
  if (auth.usuario()?.trocarSenhaObrigatorio) {
    return router.createUrlTree(['/trocar-senha']);
  }
  return true;
};

/** Tela de trocar senha: exige login, mas aceita quem ainda está com a troca obrigatória. */
export const trocarSenhaGuard: CanActivateFn = async () => {
  const router = inject(Router);
  if (!(await sessaoAtual())) {
    return router.createUrlTree(['/login']);
  }
  return true;
};

/** Tela de login: quem já está logado vai direto para o dashboard (ou para trocar a senha). */
export const loginGuard: CanActivateFn = async () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (await sessaoAtual()) {
    return router.createUrlTree(auth.usuario()?.trocarSenhaObrigatorio ? ['/trocar-senha'] : ['/dashboard']);
  }
  return true;
};
