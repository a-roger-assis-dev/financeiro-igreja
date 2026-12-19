package com.igreja.financeiro.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Demonstrativo de fechamento do período: totais do Dashboard, divisão 70% / 30%,
 * despesas e investimentos cadastrados no sistema.
 */
public record DemonstrativoFechamento(
        LocalDate inicio,
        LocalDate fim,
        BigDecimal totalEntradas,
        BigDecimal totalDizimos,
        BigDecimal totalOfertas,
        BigDecimal pixSede,
        BigDecimal dinheiroSede,
        BigDecimal setentaPorCento,
        BigDecimal despesas,
        BigDecimal investimento,
        BigDecimal trintaPorCento,
        List<ReservaInvestimento> investimentos
) {
    /** Soma dos saldos atuais das contas de investimento cadastradas. */
    public BigDecimal totalInvestimentos() {
        if (investimentos == null) {
            return BigDecimal.ZERO;
        }
        return investimentos.stream()
                .map(ReservaInvestimento::saldoAtual)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
