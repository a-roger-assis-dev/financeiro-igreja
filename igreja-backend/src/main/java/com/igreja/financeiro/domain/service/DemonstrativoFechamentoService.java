package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.model.DemonstrativoFechamento;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.ReservaInvestimento;
import com.igreja.financeiro.domain.model.ResumoFinanceiro;
import com.igreja.financeiro.domain.model.TipoReservaInvestimento;
import com.igreja.financeiro.domain.port.in.DemonstrativoFechamentoUseCase;
import com.igreja.financeiro.domain.port.in.ReservaInvestimentoUseCase;
import com.igreja.financeiro.domain.port.in.ResumoFinanceiroUseCase;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class DemonstrativoFechamentoService implements DemonstrativoFechamentoUseCase {

    private static final BigDecimal PERCENTUAL_SETENTA = new BigDecimal("0.70");

    private final ResumoFinanceiroUseCase resumoUseCase;
    private final ReservaInvestimentoUseCase reservaUseCase;

    public DemonstrativoFechamentoService(ResumoFinanceiroUseCase resumoUseCase,
                                          ReservaInvestimentoUseCase reservaUseCase) {
        this.resumoUseCase = resumoUseCase;
        this.reservaUseCase = reservaUseCase;
    }

    @Override
    public DemonstrativoFechamento gerar(LocalDate inicio, LocalDate fim) {
        ResumoFinanceiro resumo = resumoUseCase.resumir(inicio, fim);
        BigDecimal entradas = nz(resumo.entradas()).setScale(2, RoundingMode.HALF_UP);

        // Mesma regra do Dashboard: 70% arredondado a centavos e 30% = entradas - 70%,
        // para que 70% + 30% fechem exatamente o total de entradas.
        BigDecimal setenta = entradas.multiply(PERCENTUAL_SETENTA).setScale(2, RoundingMode.HALF_UP);
        BigDecimal trinta = entradas.subtract(setenta).setScale(2, RoundingMode.HALF_UP);
        BigDecimal despesas = nz(resumo.totalDespesasPagas()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal investimento = trinta.subtract(despesas).setScale(2, RoundingMode.HALF_UP);

        Map<FormaPagamento, BigDecimal> porForma = resumo.entradasPorFormaPagamento() == null
                ? Map.of()
                : resumo.entradasPorFormaPagamento();
        BigDecimal pixSede = nz(porForma.get(FormaPagamento.PIX)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal dinheiroSede = nz(porForma.get(FormaPagamento.DINHEIRO)).setScale(2, RoundingMode.HALF_UP);

        List<ReservaInvestimento> investimentos = reservaUseCase
                .listar(null, TipoReservaInvestimento.INVESTIMENTO);

        return new DemonstrativoFechamento(
                inicio,
                fim,
                entradas,
                nz(resumo.totalDizimos()).setScale(2, RoundingMode.HALF_UP),
                nz(resumo.totalOfertas()).setScale(2, RoundingMode.HALF_UP),
                pixSede,
                dinheiroSede,
                setenta,
                despesas,
                investimento,
                trinta,
                investimentos);
    }

    private BigDecimal nz(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }
}
