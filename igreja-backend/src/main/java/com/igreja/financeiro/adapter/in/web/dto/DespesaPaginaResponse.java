package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.Despesa;
import com.igreja.financeiro.domain.model.Pagina;

import java.math.BigDecimal;
import java.util.List;

/** Página de despesas (mesmo formato da paginação de dízimos) + total em R$ de todas as filtradas. */
public record DespesaPaginaResponse(List<DespesaResponse> conteudo, int pagina, int tamanho,
                                    long totalElementos, int totalPaginas, BigDecimal totalValor) {
    public static DespesaPaginaResponse from(Pagina<Despesa> pagina, BigDecimal totalValor) {
        return new DespesaPaginaResponse(
                pagina.conteudo().stream().map(DespesaResponse::from).toList(),
                pagina.pagina(), pagina.tamanho(), pagina.totalElementos(), pagina.totalPaginas(),
                totalValor == null ? BigDecimal.ZERO : totalValor);
    }
}
