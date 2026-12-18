package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.Campanha;
import com.igreja.financeiro.domain.model.StatusCampanha;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CampanhaResponse(
        Long id,
        String nome,
        String descricao,
        BigDecimal meta,
        BigDecimal totalArrecadado,
        BigDecimal percentual,
        BigDecimal falta,
        StatusCampanha status,
        LocalDate dataInicio,
        LocalDate dataFim,
        String observacao
) {
    public static CampanhaResponse from(Campanha c) {
        return new CampanhaResponse(c.getId(), c.getNome(), c.getDescricao(), c.getMeta(),
                c.getTotalArrecadado(), c.percentual(), c.falta(), c.status(LocalDate.now()),
                c.getDataInicio(), c.getDataFim(), c.getObservacao());
    }
}
