import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

/** Linha da auditoria: o que mudou em dízimos, ofertas e despesas, quando e quem fez. */
export interface HistoricoAlteracao {
  id: number;
  entidade: 'DIZIMO' | 'OFERTA' | 'DESPESA';
  entidadeDescricao: string;
  registroId: number;
  acao: string;
  acaoDescricao: string;
  campo: string | null;
  campoDescricao: string | null;
  valorAntigo: string | null;
  valorNovo: string | null;
  usuarioNome: string | null;
  usuarioEmail: string | null;
  dataHora: string;
}

export interface FiltroHistorico {
  entidade?: string;
  registroId?: number;
  inicio?: string;
  fim?: string;
}

/** Resposta paginada da auditoria (GET /api/historico/paginado; 15 por página na tela). */
export interface PaginaHistorico {
  conteudo: HistoricoAlteracao[];
  pagina: number;
  tamanho: number;
  totalElementos: number;
  totalPaginas: number;
}

@Injectable({ providedIn: 'root' })
export class HistoricoService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/historico`;

  /** Lista as alterações (mais recente primeiro), com filtros opcionais. */
  listar(filtro: FiltroHistorico = {}): Observable<HistoricoAlteracao[]> {
    return this.http.get<HistoricoAlteracao[]>(this.base, { params: this.montarParams(filtro) });
  }

  /** Lista paginada (pagina 0-based; padrão de 15 registros por página na tela de auditoria). */
  listarPaginado(filtro: FiltroHistorico, pagina: number, tamanho = 15): Observable<PaginaHistorico> {
    const params = this.montarParams(filtro)
      .set('pagina', String(pagina))
      .set('tamanho', String(tamanho));
    return this.http.get<PaginaHistorico>(`${this.base}/paginado`, { params });
  }

  private montarParams(filtro: FiltroHistorico): HttpParams {
    let params = new HttpParams();
    if (filtro.entidade) params = params.set('entidade', filtro.entidade);
    if (filtro.registroId) params = params.set('registroId', String(filtro.registroId));
    if (filtro.inicio) params = params.set('inicio', filtro.inicio);
    if (filtro.fim) params = params.set('fim', filtro.fim);
    return params;
  }
}
