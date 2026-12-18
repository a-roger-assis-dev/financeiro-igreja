package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.Dizimo;
import com.igreja.financeiro.domain.model.Pagina;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Function;

/** Página de dízimos (mesmo formato da paginação de membros) + total em R$ de todos os filtrados. */
public record DizimoPaginaResponse(List<DizimoResponse> conteudo, int pagina, int tamanho,
                                   long totalElementos, int totalPaginas, BigDecimal totalValor) {
    public static DizimoPaginaResponse from(Pagina<Dizimo> pagina, Function<Dizimo, DizimoResponse> mapper,
                                            BigDecimal totalValor) {
        return new DizimoPaginaResponse(
                pagina.conteudo().stream().map(mapper).toList(),
                pagina.pagina(), pagina.tamanho(), pagina.totalElementos(), pagina.totalPaginas(),
                totalValor == null ? BigDecimal.ZERO : totalValor);
    }
}
