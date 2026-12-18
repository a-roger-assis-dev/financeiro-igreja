package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.Oferta;
import com.igreja.financeiro.domain.model.Pagina;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Function;

/** Página de ofertas (mesmo formato da paginação de dízimos) + total em R$ de todas as filtradas. */
public record OfertaPaginaResponse(List<OfertaResponse> conteudo, int pagina, int tamanho,
                                   long totalElementos, int totalPaginas, BigDecimal totalValor) {
    public static OfertaPaginaResponse from(Pagina<Oferta> pagina, Function<Oferta, OfertaResponse> mapper,
                                            BigDecimal totalValor) {
        return new OfertaPaginaResponse(
                pagina.conteudo().stream().map(mapper).toList(),
                pagina.pagina(), pagina.tamanho(), pagina.totalElementos(), pagina.totalPaginas(),
                totalValor == null ? BigDecimal.ZERO : totalValor);
    }
}
