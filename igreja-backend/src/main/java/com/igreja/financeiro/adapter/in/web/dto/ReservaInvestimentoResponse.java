package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.ReservaInvestimento;
import com.igreja.financeiro.domain.model.TipoReservaInvestimento;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReservaInvestimentoResponse(
        Long id,
        String nome,
        TipoReservaInvestimento tipo,
        String instituicao,
        BigDecimal saldoInicial,
        BigDecimal totalAportes,
        BigDecimal totalResgates,
        BigDecimal totalRendimentos,
        BigDecimal totalTaxas,
        BigDecimal saldoAtual,
        LocalDate dataAbertura,
        boolean ativo,
        String observacao
) {
    public static ReservaInvestimentoResponse from(ReservaInvestimento c) {
        return new ReservaInvestimentoResponse(c.getId(), c.getNome(), c.getTipo(), c.getInstituicao(),
                c.getSaldoInicial(), c.getTotalAportes(), c.getTotalResgates(), c.getTotalRendimentos(),
                c.getTotalTaxas(), c.saldoAtual(), c.getDataAbertura(), c.isAtivo(), c.getObservacao());
    }
}
