package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.FechamentoMes;

import java.time.LocalDateTime;

public record FechamentoResponse(Long id, int ano, int mes, String fechadoPor, LocalDateTime fechadoEm) {
    public static FechamentoResponse from(FechamentoMes f) {
        return new FechamentoResponse(f.getId(), f.getAno(), f.getMes(), f.getFechadoPor(), f.getFechadoEm());
    }
}
