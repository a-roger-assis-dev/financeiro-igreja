import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  CategoriaDespesa,
  Despesa,
  Dizimo,
  EspacoComprovantes,
  FormaPagamento,
  Oferta,
  PaginaDespesas,
  PaginaDizimos,
  PaginaOfertas,
  ResumoFinanceiro,
  TipoOferta,
} from './models';

export interface FiltroPeriodo {
  inicio?: string;
  fim?: string;
}

function paramsPeriodo(filtro: FiltroPeriodo): HttpParams {
  let params = new HttpParams();
  if (filtro.inicio) params = params.set('inicio', filtro.inicio);
  if (filtro.fim) params = params.set('fim', filtro.fim);
  return params;
}

@Injectable({ providedIn: 'root' })
export class DizimoService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/dizimos`;

  listar(filtro: FiltroPeriodo & { membroId?: number; formaPagamento?: FormaPagamento }): Observable<Dizimo[]> {
    let params = paramsPeriodo(filtro);
    if (filtro.membroId) params = params.set('membroId', String(filtro.membroId));
    if (filtro.formaPagamento) params = params.set('formaPagamento', filtro.formaPagamento);
    return this.http.get<Dizimo[]>(this.base, { params });
  }

  /** Lista paginada (GET /dizimos/paginado), igual à paginação de membros. */
  listarPaginado(filtro: FiltroPeriodo & { membroId?: number; formaPagamento?: FormaPagamento },
                 pagina: number, tamanho = 10): Observable<PaginaDizimos> {
    let params = paramsPeriodo(filtro);
    if (filtro.membroId) params = params.set('membroId', String(filtro.membroId));
    if (filtro.formaPagamento) params = params.set('formaPagamento', filtro.formaPagamento);
    params = params.set('pagina', String(pagina)).set('tamanho', String(tamanho));
    return this.http.get<PaginaDizimos>(`${this.base}/paginado`, { params });
  }

  cadastrar(dizimo: Partial<Dizimo>): Observable<Dizimo> {
    return this.http.post<Dizimo>(this.base, dizimo);
  }

  atualizar(id: number, dizimo: Partial<Dizimo>): Observable<Dizimo> {
    return this.http.put<Dizimo>(`${this.base}/${id}`, dizimo);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }

  anexarComprovante(id: number, arquivo: File): Observable<Dizimo> {
    const form = new FormData();
    form.append('arquivo', arquivo);
    return this.http.post<Dizimo>(`${this.base}/${id}/comprovante`, form);
  }

  baixarComprovante(id: number): Observable<Blob> {
    return this.http.get(`${this.base}/${id}/comprovante`, { responseType: 'blob' });
  }

  removerComprovante(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}/comprovante`);
  }
}

@Injectable({ providedIn: 'root' })
export class OfertaService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/ofertas`;

  listar(filtro: FiltroPeriodo & { membroId?: number; tipo?: TipoOferta; campanhaId?: number; semCampanha?: boolean; formaPagamento?: FormaPagamento }): Observable<Oferta[]> {
    let params = paramsPeriodo(filtro);
    if (filtro.membroId) params = params.set('membroId', String(filtro.membroId));
    if (filtro.tipo) params = params.set('tipo', filtro.tipo);
    if (filtro.campanhaId) params = params.set('campanhaId', String(filtro.campanhaId));
    if (filtro.semCampanha) params = params.set('semCampanha', 'true');
    if (filtro.formaPagamento) params = params.set('formaPagamento', filtro.formaPagamento);
    return this.http.get<Oferta[]>(this.base, { params });
  }

  /** Lista paginada (GET /ofertas/paginado), igual à paginação de dízimos. */
  listarPaginado(filtro: FiltroPeriodo & { membroId?: number; tipo?: TipoOferta; campanhaId?: number; semCampanha?: boolean; formaPagamento?: FormaPagamento },
                 pagina: number, tamanho = 10): Observable<PaginaOfertas> {
    let params = paramsPeriodo(filtro);
    if (filtro.membroId) params = params.set('membroId', String(filtro.membroId));
    if (filtro.tipo) params = params.set('tipo', filtro.tipo);
    if (filtro.campanhaId) params = params.set('campanhaId', String(filtro.campanhaId));
    if (filtro.semCampanha) params = params.set('semCampanha', 'true');
    if (filtro.formaPagamento) params = params.set('formaPagamento', filtro.formaPagamento);
    params = params.set('pagina', String(pagina)).set('tamanho', String(tamanho));
    return this.http.get<PaginaOfertas>(`${this.base}/paginado`, { params });
  }

  cadastrar(oferta: Partial<Oferta>): Observable<Oferta> {
    return this.http.post<Oferta>(this.base, oferta);
  }

  atualizar(id: number, oferta: Partial<Oferta>): Observable<Oferta> {
    return this.http.put<Oferta>(`${this.base}/${id}`, oferta);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }

  anexarComprovante(id: number, arquivo: File): Observable<Oferta> {
    const form = new FormData();
    form.append('arquivo', arquivo);
    return this.http.post<Oferta>(`${this.base}/${id}/comprovante`, form);
  }

  baixarComprovante(id: number): Observable<Blob> {
    return this.http.get(`${this.base}/${id}/comprovante`, { responseType: 'blob' });
  }

  removerComprovante(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}/comprovante`);
  }
}

@Injectable({ providedIn: 'root' })
export class DespesaService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/despesas`;

  listar(filtro: FiltroPeriodo & { categoria?: CategoriaDespesa; paga?: boolean; formaPagamento?: FormaPagamento }): Observable<Despesa[]> {
    let params = paramsPeriodo(filtro);
    if (filtro.categoria) params = params.set('categoria', filtro.categoria);
    if (filtro.paga !== undefined) params = params.set('paga', String(filtro.paga));
    if (filtro.formaPagamento) params = params.set('formaPagamento', filtro.formaPagamento);
    return this.http.get<Despesa[]>(this.base, { params });
  }

  /** Lista paginada (GET /despesas/paginado), igual à paginação de dízimos. */
  listarPaginado(filtro: FiltroPeriodo & { categoria?: CategoriaDespesa; paga?: boolean; formaPagamento?: FormaPagamento },
                 pagina: number, tamanho = 10): Observable<PaginaDespesas> {
    let params = paramsPeriodo(filtro);
    if (filtro.categoria) params = params.set('categoria', filtro.categoria);
    if (filtro.paga !== undefined) params = params.set('paga', String(filtro.paga));
    if (filtro.formaPagamento) params = params.set('formaPagamento', filtro.formaPagamento);
    params = params.set('pagina', String(pagina)).set('tamanho', String(tamanho));
    return this.http.get<PaginaDespesas>(`${this.base}/paginado`, { params });
  }

  cadastrar(despesa: Partial<Despesa>): Observable<Despesa> {
    return this.http.post<Despesa>(this.base, despesa);
  }

  atualizar(id: number, despesa: Partial<Despesa>): Observable<Despesa> {
    return this.http.put<Despesa>(`${this.base}/${id}`, despesa);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }

  /** Contas com vencimento hoje ainda não pagas — lembrete do Dashboard. */
  vencendoHoje(): Observable<Despesa[]> {
    return this.http.get<Despesa[]>(`${this.base}/vencendo-hoje`);
  }

  /** Contas vencidas e ainda não pagas — lembrete do Dashboard. */
  vencidas(): Observable<Despesa[]> {
    return this.http.get<Despesa[]>(`${this.base}/vencidas`);
  }

  /** Espaço dos comprovantes e uso do disco — alerta do Dashboard. */
  espacoComprovantes(): Observable<EspacoComprovantes> {
    return this.http.get<EspacoComprovantes>(`${environment.apiUrl}/comprovantes/espaco`);
  }

  /** Contas não pagas vencendo de amanhã até 5 dias — lembrete do Dashboard. */
  vencendoEmAte5Dias(): Observable<Despesa[]> {
    return this.http.get<Despesa[]>(`${this.base}/vencendo-em-ate-5-dias`);
  }
}

@Injectable({ providedIn: 'root' })
export class ResumoService {
  private readonly http = inject(HttpClient);

  resumir(filtro: FiltroPeriodo): Observable<ResumoFinanceiro> {
    return this.http.get<ResumoFinanceiro>(`${environment.apiUrl}/resumo`, {
      params: paramsPeriodo(filtro),
    });
  }
}
