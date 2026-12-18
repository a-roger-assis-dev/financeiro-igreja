import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  MovimentacaoReserva,
  ReservaInvestimento,
  TipoReservaInvestimento,
} from './models';

@Injectable({ providedIn: 'root' })
export class ReservaInvestimentoService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/reservas-investimentos`;

  listar(filtro: { busca?: string; tipo?: TipoReservaInvestimento } = {}): Observable<ReservaInvestimento[]> {
    let params = new HttpParams();
    if (filtro.busca) params = params.set('busca', filtro.busca);
    if (filtro.tipo) params = params.set('tipo', filtro.tipo);
    return this.http.get<ReservaInvestimento[]>(this.base, { params });
  }

  cadastrar(conta: Partial<ReservaInvestimento>): Observable<ReservaInvestimento> {
    return this.http.post<ReservaInvestimento>(this.base, conta);
  }

  atualizar(id: number, conta: Partial<ReservaInvestimento>): Observable<ReservaInvestimento> {
    return this.http.put<ReservaInvestimento>(`${this.base}/${id}`, conta);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }

  lancarMovimentacao(contaId: number, movimentacao: Partial<MovimentacaoReserva>): Observable<MovimentacaoReserva> {
    return this.http.post<MovimentacaoReserva>(`${this.base}/${contaId}/movimentacoes`, movimentacao);
  }

  listarMovimentacoes(contaId: number): Observable<MovimentacaoReserva[]> {
    return this.http.get<MovimentacaoReserva[]>(`${this.base}/${contaId}/movimentacoes`);
  }

  excluirMovimentacao(contaId: number, movimentacaoId: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${contaId}/movimentacoes/${movimentacaoId}`);
  }
}
