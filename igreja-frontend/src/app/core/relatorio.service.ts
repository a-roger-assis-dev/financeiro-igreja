import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { CategoriaPatrimonio, FormaPagamento, SituacaoPatrimonio, TipoOferta, TipoReservaInvestimento } from './models';

@Injectable({ providedIn: 'root' })
export class RelatorioService {
  private readonly http = inject(HttpClient);

  /** Baixa o PDF de dízimos e ofertas por membro no período (blob). */
  gerarRelatorioDizimosOfertasPdf(inicio?: string, fim?: string): Observable<Blob> {
    let params = new HttpParams();
    if (inicio) params = params.set('inicio', inicio);
    if (fim) params = params.set('fim', fim);
    return this.http.get(`${environment.apiUrl}/relatorios/dizimos-ofertas/pdf`, {
      params,
      responseType: 'blob',
    });
  }

  /** Baixa o PDF com a relação de membros cadastrados (blob). */
  gerarRelatorioMembrosPdf(): Observable<Blob> {
    return this.http.get(`${environment.apiUrl}/relatorios/membros/pdf`, {
      responseType: 'blob',
    });
  }

  /** Baixa o PDF do patrimônio com os filtros da tela (blob). */
  gerarRelatorioPatrimonioPdf(filtro: {
    busca?: string;
    categoria?: CategoriaPatrimonio;
    situacao?: SituacaoPatrimonio;
  } = {}): Observable<Blob> {
    let params = new HttpParams();
    if (filtro.busca) params = params.set('busca', filtro.busca);
    if (filtro.categoria) params = params.set('categoria', filtro.categoria);
    if (filtro.situacao) params = params.set('situacao', filtro.situacao);
    return this.http.get(`${environment.apiUrl}/relatorios/patrimonio/pdf`, {
      params,
      responseType: 'blob',
    });
  }

  /** Baixa o PDF de reservas e investimentos com os filtros da tela (blob). */
  gerarRelatorioReservasPdf(filtro: { busca?: string; tipo?: TipoReservaInvestimento } = {}): Observable<Blob> {
    let params = new HttpParams();
    if (filtro.busca) params = params.set('busca', filtro.busca);
    if (filtro.tipo) params = params.set('tipo', filtro.tipo);
    return this.http.get(`${environment.apiUrl}/relatorios/reservas-investimentos/pdf`, {
      params,
      responseType: 'blob',
    });
  }

  /** Baixa o PDF do planejamento orçamentário (previsto x realizado) de um planejamento (blob). */
  gerarRelatorioPlanejamentoPdf(planejamentoId: number): Observable<Blob> {
    return this.http.get(`${environment.apiUrl}/relatorios/planejamento/${planejamentoId}/pdf`, {
      responseType: 'blob',
    });
  }

  /** Baixa o PDF somente de ofertas, com os filtros da tela de Ofertas (período, tipo, membro). */
  gerarRelatorioOfertasPdf(inicio?: string, fim?: string, tipo?: TipoOferta, membroId?: number,
                           campanhaId?: number, semCampanha?: boolean, formaPagamento?: FormaPagamento): Observable<Blob> {
    let params = new HttpParams();
    if (inicio) params = params.set('inicio', inicio);
    if (fim) params = params.set('fim', fim);
    if (tipo) params = params.set('tipo', tipo);
    if (membroId) params = params.set('membroId', String(membroId));
    if (campanhaId) params = params.set('campanhaId', String(campanhaId));
    if (semCampanha) params = params.set('semCampanha', 'true');
    if (formaPagamento) params = params.set('formaPagamento', formaPagamento);
    return this.http.get(`${environment.apiUrl}/relatorios/ofertas/pdf`, {
      params,
      responseType: 'blob',
    });
  }

  /** Baixa o PDF de todas as campanhas: meta x arrecadado (blob). */
  gerarRelatorioCampanhasPdf(): Observable<Blob> {
    return this.http.get(`${environment.apiUrl}/relatorios/campanhas/pdf`, { responseType: 'blob' });
  }

  /** Baixa o PDF de uma campanha: progresso da meta + ofertas recebidas (blob). */
  gerarRelatorioCampanhaPdf(campanhaId: number): Observable<Blob> {
    return this.http.get(`${environment.apiUrl}/relatorios/campanhas/${campanhaId}/pdf`, { responseType: 'blob' });
  }

  /** Baixa o PDF da consulta histórico do membro no período: dízimos, ofertas e despesas vinculadas. */
  gerarRelatorioConsultaMembroPdf(membroId: number, inicio?: string, fim?: string): Observable<Blob> {
    let params = new HttpParams();
    if (inicio) params = params.set('inicio', inicio);
    if (fim) params = params.set('fim', fim);
    return this.http.get(`${environment.apiUrl}/relatorios/membros/${membroId}/consulta/pdf`, {
      params,
      responseType: 'blob',
    });
  }

  /** Baixa o PDF da consulta histórico de todos os membros no período (blob). */
  gerarRelatorioConsultaTodosMembrosPdf(inicio?: string, fim?: string): Observable<Blob> {
    let params = new HttpParams();
    if (inicio) params = params.set('inicio', inicio);
    if (fim) params = params.set('fim', fim);
    return this.http.get(`${environment.apiUrl}/relatorios/membros/consulta/pdf`, {
      params,
      responseType: 'blob',
    });
  }

  /** Baixa o PDF do relatório por tipo de oferta (total do tipo + despesas vinculadas) no período. */
  gerarRelatorioTiposOfertaPdf(inicio?: string, fim?: string): Observable<Blob> {
    let params = new HttpParams();
    if (inicio) params = params.set('inicio', inicio);
    if (fim) params = params.set('fim', fim);
    return this.http.get(`${environment.apiUrl}/relatorios/tipos-oferta/pdf`, {
      params,
      responseType: 'blob',
    });
  }

  /** Baixa o PDF somente de dízimos por dizimista no período (blob). */
  gerarRelatorioDizimosPdf(inicio?: string, fim?: string, membroId?: number, formaPagamento?: FormaPagamento): Observable<Blob> {
    let params = new HttpParams();
    if (inicio) params = params.set('inicio', inicio);
    if (fim) params = params.set('fim', fim);
    if (membroId) params = params.set('membroId', String(membroId));
    if (formaPagamento) params = params.set('formaPagamento', formaPagamento);
    return this.http.get(`${environment.apiUrl}/relatorios/dizimos/pdf`, {
      params,
      responseType: 'blob',
    });
  }

  /** Baixa o PDF do Demonstrativo de Fechamento do período (blob). */
  gerarDemonstrativoFechamentoPdf(inicio?: string, fim?: string): Observable<Blob> {
    let params = new HttpParams();
    if (inicio) params = params.set('inicio', inicio);
    if (fim) params = params.set('fim', fim);
    return this.http.get(`${environment.apiUrl}/relatorios/fechamento/pdf`, {
      params,
      responseType: 'blob',
    });
  }

  /** Baixa o PDF de despesas no período em um intervalo (blob). */
  gerarRelatorioDespesasPdf(inicio?: string, fim?: string, paga?: boolean, formaPagamento?: FormaPagamento): Observable<Blob> {
    let params = new HttpParams();
    if (inicio) params = params.set('inicio', inicio);
    if (fim) params = params.set('fim', fim);
    if (paga !== undefined) params = params.set('paga', String(paga));
    if (formaPagamento) params = params.set('formaPagamento', formaPagamento);
    return this.http.get(`${environment.apiUrl}/relatorios/despesas/pdf`, {
      params,
      responseType: 'blob',
    });
  }
}
