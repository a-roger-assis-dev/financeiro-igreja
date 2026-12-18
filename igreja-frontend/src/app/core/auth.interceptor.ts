import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';

/**
 * Envia sempre o cookie de sessão e trata as respostas do filtro de autenticação:
 * 401 (sem sessão) -> tela de login; 403 com troca obrigatória -> tela de trocar senha.
 *
 * Credenciais só para a nossa API: cotações externas (AwesomeAPI, BrasilAPI)
 * respondem `Access-Control-Allow-Origin: *` sem `Allow-Credentials`, e o
 * navegador bloqueia a chamada se vier `withCredentials: true`.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const isAuth = req.url.includes('/auth/');
  const externa = /^https?:\/\//i.test(req.url) && !req.url.startsWith(window.location.origin);
  const pedido = externa ? req : req.clone({ withCredentials: true });

  return next(pedido).pipe(
    catchError((err) => {
      if (err?.status === 401 && !isAuth) {
        auth.limparSessao();
        if (!router.url.startsWith('/login')) {
          router.navigate(['/login']);
        }
      } else if (err?.status === 403 && err?.error?.trocarSenhaObrigatorio === true) {
        if (!router.url.startsWith('/trocar-senha')) {
          router.navigate(['/trocar-senha']);
        }
      }
      return throwError(() => err);
    }),
  );
};
