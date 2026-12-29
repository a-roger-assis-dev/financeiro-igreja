package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.ResumoFinanceiro;
import com.igreja.financeiro.domain.model.TipoOferta;

import java.math.BigDecimal;
import java.util.Map;

public record ResumoFinanceiroResponse(
        BigDecimal totalDizimos,
        BigDecimal totalOfertas,
        BigDecimal totalDespesas,
        BigDecimal totalDespesasPagas,
        BigDecimal entradas,
        BigDecimal saldo,
        Map<TipoOferta, BigDecimal> ofertasPorTipo,
        Map<FormaPagamento, BigDecimal> entradasPorFormaPagamento,
        Map<FormaPagamento, BigDecimal> dizimosPorFormaPagamento,
        Map<FormaPagamento, BigDecimal> ofertasPorFormaPagamento,
        long totalMembros
) {
    public static ResumoFinanceiroResponse from(ResumoFinanceiro r) {
        return new ResumoFinanceiroResponse(r.totalDizimos(), r.totalOfertas(), r.totalDespesas(),
                r.totalDespesasPagas(), r.entradas(), r.saldo(), r.ofertasPorTipo(), r.entradasPorFormaPagamento(),
                r.dizimosPorFormaPagamento(), r.ofertasPorFormaPagamento(), r.totalMembros());
    }
}
