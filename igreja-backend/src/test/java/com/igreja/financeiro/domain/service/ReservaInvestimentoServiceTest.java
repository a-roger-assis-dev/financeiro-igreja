package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.MovimentacaoReserva;
import com.igreja.financeiro.domain.model.ReservaInvestimento;
import com.igreja.financeiro.domain.model.TipoMovimentacao;
import com.igreja.financeiro.domain.model.TipoReservaInvestimento;
import com.igreja.financeiro.domain.port.out.MovimentacaoReservaRepositoryPort;
import com.igreja.financeiro.domain.port.out.ReservaInvestimentoRepositoryPort;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ReservaInvestimentoServiceTest {

    static class FakeContas implements ReservaInvestimentoRepositoryPort {
        Map<Long, ReservaInvestimento> dados = new HashMap<>();
        long seq = 1;
        public ReservaInvestimento save(ReservaInvestimento c) { if (c.getId() == null) c.setId(seq++); dados.put(c.getId(), c); return c; }
        public Optional<ReservaInvestimento> findById(Long id) { return Optional.ofNullable(dados.get(id)); }
        public List<ReservaInvestimento> findAll(String busca, TipoReservaInvestimento tipo) {
            return dados.values().stream()
                    .filter(c -> tipo == null || c.getTipo() == tipo)
                    .toList();
        }
        public void deleteById(Long id) { dados.remove(id); }
    }

    static class FakeMovs implements MovimentacaoReservaRepositoryPort {
        List<MovimentacaoReserva> dados = new ArrayList<>();
        long seq = 1;
        public MovimentacaoReserva save(MovimentacaoReserva m) { if (m.getId() == null) m.setId(seq++); dados.add(m); return m; }
        public Optional<MovimentacaoReserva> findById(Long id) { return dados.stream().filter(m -> id.equals(m.getId())).findFirst(); }
        public List<MovimentacaoReserva> findByContaId(Long contaId) {
            return dados.stream().filter(m -> contaId.equals(m.getContaId())).toList();
        }
        public void deleteById(Long id) { dados.removeIf(m -> id.equals(m.getId())); }
        public void deleteByContaId(Long contaId) { dados.removeIf(m -> contaId.equals(m.getContaId())); }
        public BigDecimal somarPorConta(Long contaId, TipoMovimentacao tipo) {
            return dados.stream().filter(m -> contaId.equals(m.getContaId()) && m.getTipo() == tipo)
                    .map(MovimentacaoReserva::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
        }
    }

    private ReservaInvestimentoService service(FakeContas contas, FakeMovs movs) {
        return new ReservaInvestimentoService(contas, movs);
    }

    private ReservaInvestimento conta(String nome, TipoReservaInvestimento tipo, String saldoInicial) {
        return new ReservaInvestimento(null, nome, tipo, "Banco X",
                new BigDecimal(saldoInicial), LocalDate.of(2026, 1, 1), true, null);
    }

    private MovimentacaoReserva mov(TipoMovimentacao tipo, String valor) {
        return new MovimentacaoReserva(null, null, tipo, new BigDecimal(valor), LocalDate.now(), null);
    }

    @Test
    void saldoAtualConsideraTodasAsMovimentacoes() {
        var contas = new FakeContas();
        var movs = new FakeMovs();
        var service = service(contas, movs);
        ReservaInvestimento salva = service.cadastrar(conta("Reserva emergencia", TipoReservaInvestimento.RESERVA, "1000.00"));

        service.lancarMovimentacao(salva.getId(), mov(TipoMovimentacao.APORTE, "500.00"));
        service.lancarMovimentacao(salva.getId(), mov(TipoMovimentacao.RENDIMENTO, "50.00"));
        service.lancarMovimentacao(salva.getId(), mov(TipoMovimentacao.RESGATE, "200.00"));
        service.lancarMovimentacao(salva.getId(), mov(TipoMovimentacao.TAXA, "10.00"));

        ReservaInvestimento atual = service.buscarPorId(salva.getId());
        assertEquals(new BigDecimal("500.00"), atual.getTotalAportes());
        assertEquals(new BigDecimal("50.00"), atual.getTotalRendimentos());
        assertEquals(new BigDecimal("200.00"), atual.getTotalResgates());
        assertEquals(new BigDecimal("10.00"), atual.getTotalTaxas());
        assertEquals(new BigDecimal("1340.00"), atual.saldoAtual());
    }

    @Test
    void rejeitaResgateMaiorQueSaldoEContaInativa() {
        var contas = new FakeContas();
        var movs = new FakeMovs();
        var service = service(contas, movs);
        ReservaInvestimento salva = service.cadastrar(conta("CDB", TipoReservaInvestimento.INVESTIMENTO, "100.00"));

        assertThrows(NegocioException.class,
                () -> service.lancarMovimentacao(salva.getId(), mov(TipoMovimentacao.RESGATE, "101.00")));

        ReservaInvestimento inativa = conta("Antigo", TipoReservaInvestimento.RESERVA, "0.00");
        inativa.setAtivo(false);
        ReservaInvestimento salvaInativa = service.cadastrar(inativa);
        assertThrows(NegocioException.class,
                () -> service.lancarMovimentacao(salvaInativa.getId(), mov(TipoMovimentacao.APORTE, "10.00")));
    }

    @Test
    void excluiContaEmovimentacoes() {
        var contas = new FakeContas();
        var movs = new FakeMovs();
        var service = service(contas, movs);
        ReservaInvestimento salva = service.cadastrar(conta("Reserva", TipoReservaInvestimento.RESERVA, "100.00"));
        service.lancarMovimentacao(salva.getId(), mov(TipoMovimentacao.APORTE, "50.00"));

        service.excluir(salva.getId());

        assertTrue(contas.dados.isEmpty());
        assertTrue(movs.dados.isEmpty());
    }
}
