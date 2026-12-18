package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.PlanejamentoOrcamento;

public record PlanejamentoOrcamentoResponse(Long id, int ano, String nome, String observacao) {
    public static PlanejamentoOrcamentoResponse from(PlanejamentoOrcamento p) {
        return new PlanejamentoOrcamentoResponse(p.getId(), p.getAno(), p.getNome(), p.getObservacao());
    }
}
