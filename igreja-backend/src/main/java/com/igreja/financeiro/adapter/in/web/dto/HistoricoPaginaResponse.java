package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.HistoricoAlteracao;
import com.igreja.financeiro.domain.model.Pagina;

import java.util.List;

/** Página da auditoria (mesmo formato de paginação das demais listagens). */
public record HistoricoPaginaResponse(List<HistoricoResponse> conteudo, int pagina, int tamanho,
                                      long totalElementos, int totalPaginas) {

    public static HistoricoPaginaResponse from(Pagina<HistoricoAlteracao> pagina) {
        return new HistoricoPaginaResponse(
                pagina.conteudo().stream().map(HistoricoResponse::from).toList(),
                pagina.pagina(), pagina.tamanho(), pagina.totalElementos(), pagina.totalPaginas());
    }
}
