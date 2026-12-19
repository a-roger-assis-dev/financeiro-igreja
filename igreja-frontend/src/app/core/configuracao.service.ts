import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { ConfiguracaoAniversariosDashboard } from './models';

@Injectable({ providedIn: 'root' })
export class ConfiguracaoService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/configuracoes`;

  obterAniversariosDashboard(): Observable<ConfiguracaoAniversariosDashboard> {
    return this.http.get<ConfiguracaoAniversariosDashboard>(`${this.base}/aniversarios-dashboard`);
  }

  atualizarAniversariosDashboard(exibir: boolean): Observable<ConfiguracaoAniversariosDashboard> {
    return this.http.put<ConfiguracaoAniversariosDashboard>(`${this.base}/aniversarios-dashboard`, {
      exibirAniversariosDashboard: exibir,
    });
  }
}
