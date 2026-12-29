package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.model.DemonstrativoFechamento;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.MovimentacaoReserva;
import com.igreja.financeiro.domain.model.ReservaInvestimento;
import com.igreja.financeiro.domain.model.ResumoFinanceiro;
import com.igreja.financeiro.domain.model.TipoOferta;
import com.igreja.financeiro.domain.model.TipoReservaInvestimento;
import com.igreja.financeiro.domain.port.in.ReservaInvestimentoUseCase;
import com.igreja.financeiro.domain.port.in.ResumoFinanceiroUseCase;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DemonstrativoFechamentoServiceTest {

    static class FakeResumo implements ResumoFinanceiroUseCase {
        ResumoFinanceiro resumo;

        @Override
        public ResumoFinanceiro resumir(LocalDate inicio, LocalDate fim) {
            return resumo;
        }
    }

    static class FakeReservas implements ReservaInvestimentoUseCase {
        List<ReservaInvestimento> contas = List.of();
        TipoReservaInvestimento tipoConsultado;

        @Override
        public ReservaInvestimento cadastrar(ReservaInvestimento conta) { return conta; }
        @Override
        public ReservaInvestimento atualizar(Long id, ReservaInvestimento conta) { return conta; }
        @Override
        public void excluir(Long id) { }
        @Override
        public ReservaInvestimento buscarPorId(Long id) { return null; }
        @Override
        public List<ReservaInvestimento> listar(String busca, TipoReservaInvestimento tipo) {
            tipoConsultado = tipo;
            return contas;
        }
        @Override
        public MovimentacaoReserva lancarMovimentacao(Long contaId, MovimentacaoReserva movimentacao) { return movimentacao; }
        @Override
        public void excluirMovimentacao(Long contaId, Long movimentacaoId) { }
        @Override
        public List<MovimentacaoReserva> listarMovimentacoes(Long contaId) { return List.of(); }
    }

    private ResumoFinanceiro resumo(String dizimos, String ofertas, String despesas,
                                    String pix, String dinheiro) {
        return resumo(dizimos, ofertas, despesas, despesas, pix, dinheiro);
    }

    private ResumoFinanceiro resumo(String dizimos, String ofertas, String despesasTotais,
                                    String despesasPagas, String pix, String dinheiro) {
        Map<FormaPagamento, BigDecimal> porForma = new EnumMap<>(FormaPagamento.class);
        porForma.put(FormaPagamento.PIX, new BigDecimal(pix));
        porForma.put(FormaPagamento.DINHEIRO, new BigDecimal(dinheiro));
        BigDecimal entradas = new BigDecimal(dizimos).add(new BigDecimal(ofertas));
        return new ResumoFinanceiro(new BigDecimal(dizimos), new BigDecimal(ofertas),
                new BigDecimal(despesasTotais), new BigDecimal(despesasPagas), entradas,
                entradas.subtract(new BigDecimal(despesasPagas)),
                Map.of(TipoOferta.MISSIONARIA, new BigDecimal(ofertas)), porForma,
                Map.of(), Map.of(), 10);
    }

    @Test
    void calculaTotais70e30ComInvestimentosCadastrados() {
        var resumo = new FakeResumo();
        resumo.resumo = resumo("600.00", "400.00", "120.00", "700.00", "300.00");
        var reservas = new FakeReservas();
        ReservaInvestimento cd = new ReservaInvestimento(1L, "CDB Banco X",
                TipoReservaInvestimento.INVESTIMENTO, "Banco X", new BigDecimal("500.00"),
                LocalDate.of(2026, 1, 1), true, null);
        cd.setTotalAportes(new BigDecimal("100.00"));
        reservas.contas = List.of(cd);

        DemonstrativoFechamento d = new DemonstrativoFechamentoService(resumo, reservas)
                .gerar(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

        assertEquals(new BigDecimal("1000.00"), d.totalEntradas());
        assertEquals(new BigDecimal("700.00"), d.pixSede());
        assertEquals(new BigDecimal("300.00"), d.dinheiroSede());
        assertEquals(new BigDecimal("700.00"), d.setentaPorCento());
        assertEquals(new BigDecimal("300.00"), d.trintaPorCento());
        assertEquals(new BigDecimal("120.00"), d.despesas());
        assertEquals(new BigDecimal("180.00"), d.investimento());
        assertEquals(new BigDecimal("600.00"), d.totalInvestimentos());
        assertEquals(1, d.investimentos().size());
        assertEquals(TipoReservaInvestimento.INVESTIMENTO, reservas.tipoConsultado);
    }

    @Test
    void usaSomenteDespesasPagasNoDemonstrativo() {
        var resumo = new FakeResumo();
        // R$ 500,00 no total, mas só R$ 120,00 pagos: o demonstrativo deve usar os pagos.
        resumo.resumo = resumo("600.00", "400.00", "500.00", "120.00", "700.00", "300.00");
        var reservas = new FakeReservas();

        DemonstrativoFechamento d = new DemonstrativoFechamentoService(resumo, reservas)
                .gerar(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

        assertEquals(new BigDecimal("120.00"), d.despesas());
        assertEquals(new BigDecimal("180.00"), d.investimento());
    }

    @Test
    void arredonda70porCentoECentavosEFechaTotalExato() {
        var resumo = new FakeResumo();
        resumo.resumo = resumo("60.00", "40.01", "0.00", "100.01", "0.00");
        var reservas = new FakeReservas();

        DemonstrativoFechamento d = new DemonstrativoFechamentoService(resumo, reservas)
                .gerar(null, null);

        assertEquals(new BigDecimal("100.01"), d.totalEntradas());
        assertEquals(new BigDecimal("70.01"), d.setentaPorCento());
        assertEquals(new BigDecimal("30.00"), d.trintaPorCento());
        assertEquals(new BigDecimal("30.00"), d.investimento());
        assertEquals(BigDecimal.ZERO, d.totalInvestimentos());
    }
}
