package com.igreja.financeiro.domain.model;

import java.math.BigDecimal;
import java.util.Map;

public record ResumoFinanceiro(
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
}
