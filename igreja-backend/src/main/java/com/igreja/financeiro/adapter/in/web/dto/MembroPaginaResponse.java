package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.Membro;
import com.igreja.financeiro.domain.model.Pagina;

import java.util.List;

public record MembroPaginaResponse(List<MembroResponse> conteudo, int pagina, int tamanho,
                                   long totalElementos, int totalPaginas) {
    public static MembroPaginaResponse from(Pagina<Membro> pagina) {
        return new MembroPaginaResponse(
                pagina.conteudo().stream().map(MembroResponse::from).toList(),
                pagina.pagina(), pagina.tamanho(), pagina.totalElementos(), pagina.totalPaginas());
    }
}
