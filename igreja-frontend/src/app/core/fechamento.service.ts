import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { FechamentoMes } from './models';

@Injectable({ providedIn: 'root' })
export class FechamentoService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/fechamentos`;

  listar(): Observable<FechamentoMes[]> {
    return this.http.get<FechamentoMes[]>(this.base);
  }

  /** Fecha o mês/ano informado (a partir daí, lançamentos do período ficam travados). */
  fechar(ano: number, mes: number, fechadoPor: string): Observable<FechamentoMes> {
    return this.http.post<FechamentoMes>(this.base, { ano, mes, fechadoPor });
  }
}
