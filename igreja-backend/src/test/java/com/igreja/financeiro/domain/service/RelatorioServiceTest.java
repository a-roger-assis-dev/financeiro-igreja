package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.model.*;
import com.igreja.financeiro.domain.port.out.CampanhaRepositoryPort;
import com.igreja.financeiro.domain.port.out.DespesaRepositoryPort;
import com.igreja.financeiro.domain.port.out.DizimoRepositoryPort;
import com.igreja.financeiro.domain.port.out.MembroRepositoryPort;
import com.igreja.financeiro.domain.port.out.OfertaRepositoryPort;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class RelatorioServiceTest {

    private MembroRepositoryPort membrosFake() {
        return new MembroRepositoryPort() {
            public Membro save(Membro m) { return m; }
            public Optional<Membro> findById(Long id) {
                if (id.equals(1L)) {
                    Membro maria = new Membro(1L, "Maria Oliveira", "m@email.com", "52998224725", "11999990001");
                    maria.setCargo(CargoMembro.TESOUREIRO);
                    return Optional.of(maria);
                }
                if (id.equals(2L)) {
                    Membro ana = new Membro(2L, "Ana Souza", "a@email.com", "39053344705", "11988880002");
                    ana.setCargo(CargoMembro.DIACONO);
                    return Optional.of(ana);
                }
                return Optional.empty();
            }
            public List<Membro> findAll(String busca) {
                Membro maria = new Membro(1L, "Maria Oliveira", "m@email.com", "52998224725", "11999990001");
                maria.setDataNascimento(LocalDate.of(1990, 5, 20));
                Membro ana = new Membro(2L, "Ana Souza", "a@email.com", "39053344705", "11988880002");
                ana.setDataNascimento(LocalDate.of(1985, 12, 1));
                Membro placeholder = new Membro(3L, "A cadastrar 999", "a.cadastrar999@exemplo.com", "10000000597", "11900000000");
                placeholder.setDataNascimento(LocalDate.of(2000, 1, 1));
                return List.of(maria, placeholder, ana); // fora de ordem + placeholder que deve sair do relatorio
            }
            public void deleteById(Long id) { }
            public boolean existsByCpf(String cpf) { return false; }
            public boolean existsByEmail(String email) { return false; }
            public long count() { return 2; }
        };
    }

    private DizimoRepositoryPort dizimosFake() {
        return new DizimoRepositoryPort() {
            public Dizimo save(Dizimo d) { return d; }
            public Optional<Dizimo> findById(Long id) { return Optional.empty(); }
            public List<Dizimo> findAll(LocalDate i, LocalDate f, Long membroId, FormaPagamento formaPagamento) {
                return List.of(
                        new Dizimo(1L, 1L, new BigDecimal("200.00"), FormaPagamento.PIX, LocalDate.of(2026, 12, 1), null),
                        new Dizimo(2L, 1L, new BigDecimal("100.00"), FormaPagamento.DINHEIRO, LocalDate.of(2026, 12, 8), null),
                        new Dizimo(3L, 2L, new BigDecimal("50.00"), FormaPagamento.PIX, LocalDate.of(2026, 12, 9), null))
                        .stream()
                        .filter(d -> i == null || !d.getData().isBefore(i))
                        .filter(d -> f == null || !d.getData().isAfter(f))
                        .filter(d -> membroId == null || membroId.equals(d.getMembroId()))
                        .filter(d -> formaPagamento == null || formaPagamento == d.getFormaPagamento())
                        .toList();
            }
            public void deleteById(Long id) { }
            public BigDecimal somar(LocalDate i, LocalDate f) { return BigDecimal.ZERO; }
            public Map<FormaPagamento, BigDecimal> somarPorFormaPagamento(LocalDate i, LocalDate f) { return Map.of(); }
            public BigDecimal somarPorCampanha(Long campanhaId) { return BigDecimal.ZERO; }
            public List<Oferta> findByCampanhaId(Long campanhaId) { return List.of(); }
        };
    }

    private CampanhaRepositoryPort campanhasFake() {
        return new CampanhaRepositoryPort() {
            public Campanha save(Campanha c) { return c; }
            public Optional<Campanha> findById(Long id) {
                return Optional.of(new Campanha(id, "Construção do templo", null, new BigDecimal("50000.00"),
                        LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), null));
            }
            public List<Campanha> findAll() { return List.of(); }
            public void deleteById(Long id) { }
        };
    }

    private DespesaRepositoryPort despesasFake() {
        return new DespesaRepositoryPort() {
            public Despesa save(Despesa d) { return d; }
            public Optional<Despesa> findById(Long id) { return Optional.empty(); }
            public List<Despesa> findAll(LocalDate i, LocalDate f, CategoriaDespesa categoria, Boolean paga, FormaPagamento formaPagamento) {
                Despesa pagaDespesa = new Despesa(4L, "Internet", CategoriaDespesa.OUTRAS, new BigDecimal("99.90"), FormaPagamento.PIX, LocalDate.of(2026, 12, 4), null,
                        LocalDate.of(2026, 12, 4), true, LocalDate.of(2026, 12, 4), 1L);
                pagaDespesa.setTipoOfertaUtilizada(TipoOferta.MISSIONARIA);
                return List.of(
                        new Despesa(2L, "Aluguel salao", CategoriaDespesa.ALUGUEL, new BigDecimal("1200.00"), FormaPagamento.PIX, LocalDate.of(2026, 12, 5), null),
                        new Despesa(1L, "Conta de energia", CategoriaDespesa.ENERGIA, new BigDecimal("150.00"), FormaPagamento.PIX, LocalDate.of(2026, 12, 2), "Dezembro"),
                        new Despesa(3L, "Conta de agua", CategoriaDespesa.AGUA, new BigDecimal("90.50"), FormaPagamento.DINHEIRO, LocalDate.of(2026, 12, 3), null),
                        pagaDespesa).stream()
                        .filter(d -> i == null || !d.getData().isBefore(i))
                        .filter(d -> f == null || !d.getData().isAfter(f))
                        .filter(d -> paga == null || paga == d.isPaga())
                        .toList();
            }
            public List<Despesa> findByDataVencimento(LocalDate d) { return List.of(); }
            public List<Despesa> findVencidasNaoPagasAntesDe(LocalDate d) { return List.of(); }
            public List<Despesa> findNaoPagasVencendoEntre(LocalDate a, LocalDate b) { return List.of(); }
            public void deleteById(Long id) { }
            public BigDecimal somar(LocalDate i, LocalDate f) { return BigDecimal.ZERO; }
            public BigDecimal somarPagas(LocalDate i, LocalDate f) { return BigDecimal.ZERO; }
        };
    }

    private OfertaRepositoryPort ofertasFake() {
        return new OfertaRepositoryPort() {
            public Oferta save(Oferta o) { return o; }
            public Optional<Oferta> findById(Long id) { return Optional.empty(); }
            public List<Oferta> findAll(LocalDate i, LocalDate f, Long membroId, TipoOferta tipo, Long campanhaId, Boolean semCampanha, FormaPagamento formaPagamento) {
                return List.of(
                        new Oferta(1L, 1L, TipoOferta.MISSIONARIA, new BigDecimal("80.00"), FormaPagamento.PIX, LocalDate.of(2026, 12, 6), null),
                        new Oferta(2L, null, TipoOferta.ALCADA, new BigDecimal("30.00"), FormaPagamento.DINHEIRO, LocalDate.of(2026, 12, 6), null))
                        .stream()
                        .filter(o -> i == null || !o.getData().isBefore(i))
                        .filter(o -> f == null || !o.getData().isAfter(f))
                        .filter(o -> tipo == null || o.getTipo() == tipo)
                        .filter(o -> membroId == null || membroId.equals(o.getMembroId()))
                        .filter(o -> Boolean.TRUE.equals(semCampanha)
                                ? o.getCampanhaId() == null
                                : (campanhaId == null || campanhaId.equals(o.getCampanhaId())))
                        .toList();
            }
            public void deleteById(Long id) { }
            public BigDecimal somar(LocalDate i, LocalDate f) { return BigDecimal.ZERO; }
            public Map<TipoOferta, BigDecimal> somarPorTipo(LocalDate i, LocalDate f) { return Map.of(); }
            public Map<FormaPagamento, BigDecimal> somarPorFormaPagamento(LocalDate i, LocalDate f) { return Map.of(); }
            public BigDecimal somarContabilizaveis(LocalDate i, LocalDate f) { return somar(i, f); }
            public Map<FormaPagamento, BigDecimal> somarPorFormaPagamentoContabilizaveis(LocalDate i, LocalDate f) { return somarPorFormaPagamento(i, f); }
            public BigDecimal somarPorCampanha(Long campanhaId) { return BigDecimal.ZERO; }
            public List<Oferta> findByCampanhaId(Long campanhaId) { return List.of(); }
        };
    }

    @Test
    void agrupaPorMembroComAnonimaPorUltimo() {
        var service = new RelatorioService(dizimosFake(), ofertasFake(), membrosFake(), despesasFake(), campanhasFake());

        List<RelatorioMembro> linhas = service.gerarDizimosOfertasPorMembro(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

        assertEquals(3, linhas.size());
        // ordenado por nome, anônima por último
        assertEquals("Ana Souza", linhas.get(0).getMembroNome());
        assertEquals("Maria Oliveira", linhas.get(1).getMembroNome());
        assertEquals("Anônima / visitante", linhas.get(2).getMembroNome());

        RelatorioMembro maria = linhas.get(1);
        assertEquals(2, maria.getQuantidadeDizimos());
        assertEquals(new BigDecimal("300.00"), maria.getTotalDizimos());
        assertEquals(new BigDecimal("80.00"), maria.getTotalOfertas());
        assertEquals(new BigDecimal("380.00"), maria.totalGeral());
    }
    @Test
    void detalhaOfertasPorDestinoComNomeDoMembro() {
        var service = new RelatorioService(dizimosFake(), ofertasFake(), membrosFake(), despesasFake(), campanhasFake());

        List<DetalheOferta> detalhes = service.detalharOfertas(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), null, null, null, null, null);

        assertEquals(2, detalhes.size());
        // MISSIONARIA vem antes de ALCADA (ordem do enum de destino)
        assertEquals(TipoOferta.MISSIONARIA, detalhes.get(0).tipo());
        assertEquals("Maria Oliveira", detalhes.get(0).membroNome());
        assertEquals(new BigDecimal("80.00"), detalhes.get(0).valor());
        assertEquals(TipoOferta.ALCADA, detalhes.get(1).tipo());
        assertEquals("Anônima / visitante", detalhes.get(1).membroNome());

        // filtros do relatorio somente de ofertas
        assertEquals(1, service.detalharOfertas(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), TipoOferta.ALCADA, null, null, null, null).size());
        assertEquals(1, service.detalharOfertas(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), null, 1L, null, null, null).size());
        assertEquals(0, service.detalharOfertas(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), TipoOferta.MISSIONARIA, 2L, null, null, null).size());
        assertEquals(2, service.detalharOfertas(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), null, null, null, true, null).size());
        assertEquals(0, service.detalharOfertas(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), null, null, 99L, null, null).size());
    }
    @Test
    void listaMembrosParaRelatorioOrdenadoPorNome() {
        var service = new RelatorioService(dizimosFake(), ofertasFake(), membrosFake(), despesasFake(), campanhasFake());

        List<Membro> membros = service.listarMembrosParaRelatorio();

        assertEquals(2, membros.size());
        assertEquals("Ana Souza", membros.get(0).getNome());
        assertEquals("Maria Oliveira", membros.get(1).getNome());
        assertEquals(LocalDate.of(1990, 5, 20), membros.get(1).getDataNascimento());
    }
    @Test
    void detalhaDespesasPorCategoria() {
        var service = new RelatorioService(dizimosFake(), ofertasFake(), membrosFake(), despesasFake(), campanhasFake());

        List<DetalheDespesa> detalhes = service.detalharDespesas(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), null, null);

        assertEquals(4, detalhes.size());
        // ordem do enum: ENERGIA, AGUA, ALUGUEL, OUTRAS
        assertEquals(CategoriaDespesa.ENERGIA, detalhes.get(0).categoria());
        assertEquals("Conta de energia", detalhes.get(0).descricao());
        assertEquals(CategoriaDespesa.AGUA, detalhes.get(1).categoria());
        assertEquals(CategoriaDespesa.ALUGUEL, detalhes.get(2).categoria());
        assertEquals(new BigDecimal("90.50"), detalhes.get(1).valor());

        // filtro por situacao (o mesmo da tela de Despesas / relatorio)
        assertEquals(3, service.detalharDespesas(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), false, null).size());
        List<DetalheDespesa> pagas = service.detalharDespesas(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), true, null);
        assertEquals(1, pagas.size());
        assertEquals("Internet", pagas.get(0).descricao());
        assertTrue(pagas.get(0).paga());
    }
    @Test
    void separaTotaisDeDizimosPorModalidade() {
        RelatorioMembro linha = new RelatorioMembro(1L, "Maria Oliveira");
        linha.adicionarDizimo(new BigDecimal("100.00"), LocalDate.of(2026, 12, 1), FormaPagamento.PIX);
        linha.adicionarDizimo(new BigDecimal("50.00"), LocalDate.of(2026, 12, 5), FormaPagamento.DINHEIRO);
        linha.adicionarDizimo(new BigDecimal("30.00"), LocalDate.of(2026, 12, 8), FormaPagamento.PIX);

        assertEquals(new BigDecimal("180.00"), linha.getTotalDizimos());
        assertEquals(new BigDecimal("130.00"), linha.getTotalDizimosPix());
        assertEquals(new BigDecimal("50.00"), linha.getTotalDizimosDinheiro());
        // datas de entrega guardadas em ordem crescente, mesmo inseridas fora de ordem
        assertEquals(List.of(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 8)),
                linha.getDatasDizimos());
        // lançamentos individuais preservados (um por dízimo, sem somar), em ordem de entrega
        assertEquals(List.of(
                        new RelatorioMembro.LancamentoDizimo(new BigDecimal("100.00"), LocalDate.of(2026, 12, 1), FormaPagamento.PIX),
                        new RelatorioMembro.LancamentoDizimo(new BigDecimal("50.00"), LocalDate.of(2026, 12, 5), FormaPagamento.DINHEIRO),
                        new RelatorioMembro.LancamentoDizimo(new BigDecimal("30.00"), LocalDate.of(2026, 12, 8), FormaPagamento.PIX)),
                linha.getLancamentosDizimos());
    }

    @Test
    void geraSomenteDizimosPorDizimista() {
        var service = new RelatorioService(dizimosFake(), ofertasFake(), membrosFake(), despesasFake(), campanhasFake());

        // sem filtro de membro: so quem dizimou (anonima, que so ofertou, fica fora)
        List<RelatorioMembro> linhas = service.gerarDizimosPorMembro(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), null, null);
        assertEquals(2, linhas.size());
        // ordem do PDF: último dízimo crescente (Maria 08/12 antes de Ana 09/12), nome desempata
        assertEquals("Maria Oliveira", linhas.get(0).getMembroNome());
        assertEquals("Tesoureiro", linhas.get(0).getCargoDescricao());
        assertEquals(LocalDate.of(2026, 12, 8), linhas.get(0).getUltimoDizimo());
        assertEquals(new BigDecimal("300.00"), linhas.get(0).getTotalDizimos());
        assertEquals("Ana Souza", linhas.get(1).getMembroNome());
        assertEquals("Diácono", linhas.get(1).getCargoDescricao());
        assertEquals(LocalDate.of(2026, 12, 9), linhas.get(1).getUltimoDizimo());

        // com filtro de membro
        List<RelatorioMembro> filtrado = service.gerarDizimosPorMembro(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31), 1L, null);
        assertEquals(1, filtrado.size());
        assertEquals("Maria Oliveira", filtrado.get(0).getMembroNome());
    }

    @Test
    void consultaPorMembroTrazDizimosOfertasEDespesasVinculadas() {
        var service = new RelatorioService(dizimosFake(), ofertasFake(), membrosFake(), despesasFake(), campanhasFake());

        ConsultaMembro consulta = service.consultarPorMembro(1L, null, null);

        assertEquals("Maria Oliveira", consulta.membro().getNome());
        assertEquals(2, consulta.dizimos().size());
        assertEquals(1, consulta.ofertas().size());
        assertEquals(new BigDecimal("80.00"), consulta.ofertas().get(0).valor());
        // só a despesa com membroId=1 (Internet) entra; as demais não têm membro vinculado
        assertEquals(1, consulta.despesas().size());
        assertEquals("Internet", consulta.despesas().get(0).descricao());
        assertEquals("Maria Oliveira", consulta.despesas().get(0).membroNome());
        assertEquals("Tesoureiro", consulta.despesas().get(0).cargo());

        ConsultaMembro ana = service.consultarPorMembro(2L, null, null);
        assertEquals(1, ana.dizimos().size());
        assertEquals(0, ana.ofertas().size());
        assertEquals(0, ana.despesas().size());

        assertThrows(RuntimeException.class, () -> service.consultarPorMembro(999L, null, null));

        // filtro por período aplicado às três áreas
        ConsultaMembro fimDeAno = service.consultarPorMembro(1L, LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 31));
        assertEquals(1, fimDeAno.dizimos().size()); // só 08/12
        assertEquals(1, fimDeAno.ofertas().size()); // 06/12
        assertEquals(0, fimDeAno.despesas().size()); // Internet foi 04/12, fora do período
        assertEquals(LocalDate.of(2026, 12, 5), fimDeAno.inicio());
        assertEquals(LocalDate.of(2026, 12, 31), fimDeAno.fim());

        ConsultaMembro inicioDeAno = service.consultarPorMembro(1L, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 4));
        assertEquals(1, inicioDeAno.dizimos().size());
        assertEquals(0, inicioDeAno.ofertas().size());
        assertEquals(1, inicioDeAno.despesas().size());

        // trava de 30 dias: exatamente 30 (01/12 a 31/12) passa; 31+ e periodo invertido sao rejeitados
        assertEquals(2, service.consultarPorMembro(1L, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)).dizimos().size());
        assertThrows(RuntimeException.class, () -> service.consultarPorMembro(
                1L, LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 1)));
        assertThrows(RuntimeException.class, () -> service.consultarPorMembro(
                1L, LocalDate.of(2026, 12, 31), LocalDate.of(2026, 12, 1)));
        assertThrows(RuntimeException.class, () -> service.consultarTodosMembros(
                LocalDate.of(2026, 12, 1), LocalDate.of(2027, 1, 15)));
    }

    @Test
    void relatorioPorTipoDeOfertaSomaOfertasEDespesasVinculadas() {
        var service = new RelatorioService(dizimosFake(), ofertasFake(), membrosFake(), despesasFake(), campanhasFake());

        List<TipoOfertaResumo> resumo = service.gerarRelatorioTiposOferta(null, null);

        assertEquals(TipoOferta.values().length, resumo.size());
        TipoOfertaResumo missionaria = resumo.stream().filter(r -> r.tipo() == TipoOferta.MISSIONARIA).findFirst().orElseThrow();
        assertEquals(new BigDecimal("80.00"), missionaria.totalOfertas());
        assertEquals(new BigDecimal("80.00"), missionaria.totalOfertasPix());
        assertEquals(1, missionaria.quantidadeOfertas());
        assertEquals(new BigDecimal("99.90"), missionaria.totalDespesasVinculadas());
        assertEquals(1, missionaria.quantidadeDespesasVinculadas());
        assertEquals(new BigDecimal("-19.90"), missionaria.saldo());
        assertEquals("Internet", missionaria.despesasVinculadas().get(0).descricao());

        TipoOfertaResumo alcada = resumo.stream().filter(r -> r.tipo() == TipoOferta.ALCADA).findFirst().orElseThrow();
        assertEquals(new BigDecimal("30.00"), alcada.totalOfertas());
        assertEquals(new BigDecimal("30.00"), alcada.totalOfertasDinheiro());
        assertEquals(0, alcada.quantidadeDespesasVinculadas());

        TipoOfertaResumo especial = resumo.stream().filter(r -> r.tipo() == TipoOferta.ESPECIAL).findFirst().orElseThrow();
        assertEquals(0, especial.quantidadeOfertas());
        assertEquals(BigDecimal.ZERO, especial.totalOfertas());
    }

    @Test
    void consultaTodosMembrosTrazSoQuemTemMovimentoNoPeriodo() {
        var service = new RelatorioService(dizimosFake(), ofertasFake(), membrosFake(), despesasFake(), campanhasFake());

        // todo o periodo: Maria (dizimos+oferta+despesa) e Ana (so dizimo); placeholder fica fora
        List<ConsultaMembro> todos = service.consultarTodosMembros(null, null);
        assertEquals(2, todos.size());
        assertEquals("Ana Souza", todos.get(0).membro().getNome());
        assertEquals("Maria Oliveira", todos.get(1).membro().getNome());
        assertEquals(2, todos.get(1).dizimos().size());
        assertEquals(1, todos.get(1).ofertas().size());
        assertEquals(1, todos.get(1).despesas().size());

        // 01/12 a 04/12: so Maria tem movimento (dizimo 01/12 + despesa 04/12)
        List<ConsultaMembro> inicio = service.consultarTodosMembros(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 4));
        assertEquals(1, inicio.size());
        assertEquals("Maria Oliveira", inicio.get(0).membro().getNome());
        assertEquals(1, inicio.get(0).dizimos().size());
        assertEquals(0, inicio.get(0).ofertas().size());
        assertEquals(1, inicio.get(0).despesas().size());

        // periodo sem nenhum movimento
        assertEquals(0, service.consultarTodosMembros(
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31)).size());
    }
}
