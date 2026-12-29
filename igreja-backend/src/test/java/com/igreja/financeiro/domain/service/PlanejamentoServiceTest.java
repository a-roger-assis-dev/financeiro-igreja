package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.*;
import com.igreja.financeiro.domain.port.out.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class PlanejamentoServiceTest {

    static class FakePlanejamentos implements PlanejamentoOrcamentoRepositoryPort {
        Map<Long, PlanejamentoOrcamento> dados = new HashMap<>();
        long seq = 1;
        public PlanejamentoOrcamento save(PlanejamentoOrcamento p) { if (p.getId() == null) p.setId(seq++); dados.put(p.getId(), p); return p; }
        public Optional<PlanejamentoOrcamento> findById(Long id) { return Optional.ofNullable(dados.get(id)); }
        public List<PlanejamentoOrcamento> findAll() { return new ArrayList<>(dados.values()); }
        public void deleteById(Long id) { dados.remove(id); }
    }

    static class FakeItens implements ItemPlanejamentoRepositoryPort {
        Map<Long, ItemPlanejamento> dados = new HashMap<>();
        long seq = 1;
        public ItemPlanejamento save(ItemPlanejamento i) { if (i.getId() == null) i.setId(seq++); dados.put(i.getId(), i); return i; }
        public Optional<ItemPlanejamento> findById(Long id) { return Optional.ofNullable(dados.get(id)); }
        public List<ItemPlanejamento> findByPlanejamentoId(Long planejamentoId) {
            return dados.values().stream().filter(i -> planejamentoId.equals(i.getPlanejamentoId())).toList();
        }
        public void deleteById(Long id) { dados.remove(id); }
        public void deleteByPlanejamentoId(Long planejamentoId) { dados.values().removeIf(i -> planejamentoId.equals(i.getPlanejamentoId())); }
    }

    private DizimoRepositoryPort dizimosFake() {
        return new DizimoRepositoryPort() {
            public Dizimo save(Dizimo d) { return d; }
            public Optional<Dizimo> findById(Long id) { return Optional.empty(); }
            public List<Dizimo> findAll(LocalDate i, LocalDate f, Long m, FormaPagamento formaPagamento) { return List.of(); }
            public void deleteById(Long id) { }
            public BigDecimal somar(LocalDate i, LocalDate f) { return new BigDecimal("2500.00"); }
            public Map<FormaPagamento, BigDecimal> somarPorFormaPagamento(LocalDate i, LocalDate f) { return Map.of(); }
            public BigDecimal somarPorCampanha(Long campanhaId) { return BigDecimal.ZERO; }
            public List<Oferta> findByCampanhaId(Long campanhaId) { return List.of(); }
        };
    }

    private OfertaRepositoryPort ofertasFake() {
        return new OfertaRepositoryPort() {
            public Oferta save(Oferta o) { return o; }
            public Optional<Oferta> findById(Long id) { return Optional.empty(); }
            public List<Oferta> findAll(LocalDate i, LocalDate f, Long m, TipoOferta t, Long campanhaId, Boolean semCampanha, FormaPagamento formaPagamento) { return List.of(); }
            public void deleteById(Long id) { }
            public BigDecimal somar(LocalDate i, LocalDate f) { return new BigDecimal("500.00"); }
            public Map<TipoOferta, BigDecimal> somarPorTipo(LocalDate i, LocalDate f) { return Map.of(); }
            public Map<FormaPagamento, BigDecimal> somarPorFormaPagamento(LocalDate i, LocalDate f) { return Map.of(); }
            public BigDecimal somarContabilizaveis(LocalDate i, LocalDate f) { return somar(i, f); }
            public Map<FormaPagamento, BigDecimal> somarPorFormaPagamentoContabilizaveis(LocalDate i, LocalDate f) { return somarPorFormaPagamento(i, f); }
            public BigDecimal somarPorCampanha(Long campanhaId) { return BigDecimal.ZERO; }
            public List<Oferta> findByCampanhaId(Long campanhaId) { return List.of(); }
        };
    }

    private DespesaRepositoryPort despesasFake() {
        List<Despesa> todas = List.of(
                new Despesa(1L, "Energia dez", CategoriaDespesa.ENERGIA, new BigDecimal("150.00"), FormaPagamento.PIX, LocalDate.of(2026, 12, 2), null),
                new Despesa(2L, "Agua dez", CategoriaDespesa.AGUA, new BigDecimal("80.00"), FormaPagamento.PIX, LocalDate.of(2026, 12, 3), null));
        return new DespesaRepositoryPort() {
            public Despesa save(Despesa d) { return d; }
            public Optional<Despesa> findById(Long id) { return Optional.empty(); }
            public List<Despesa> findAll(LocalDate i, LocalDate f, CategoriaDespesa categoria, Boolean paga, FormaPagamento formaPagamento) {
                return todas.stream().filter(d -> categoria == null || d.getCategoria() == categoria).toList();
            }
            public List<Despesa> findByDataVencimento(LocalDate d) { return List.of(); }
            public List<Despesa> findVencidasNaoPagasAntesDe(LocalDate d) { return List.of(); }
            public List<Despesa> findNaoPagasVencendoEntre(LocalDate a, LocalDate b) { return List.of(); }
            public void deleteById(Long id) { }
            public BigDecimal somar(LocalDate i, LocalDate f) { return BigDecimal.ZERO; }
            public BigDecimal somarPagas(LocalDate i, LocalDate f) { return BigDecimal.ZERO; }
        };
    }

    private PlanejamentoService service() {
        return new PlanejamentoService(new FakePlanejamentos(), new FakeItens(),
                dizimosFake(), ofertasFake(), despesasFake());
    }

    private ItemPlanejamento itemReceita(CategoriaReceitaOrcamento categoria, String previsto) {
        return new ItemPlanejamento(null, null, TipoItemOrcamento.RECEITA, categoria, null,
                "Item receita", new BigDecimal(previsto), null, null);
    }

    private ItemPlanejamento itemDespesa(CategoriaDespesa categoria, String previsto) {
        return new ItemPlanejamento(null, null, TipoItemOrcamento.DESPESA, null, categoria,
                "Item despesa", new BigDecimal(previsto), null, null);
    }

    @Test
    void realizadoCalculadoDosLancamentosDoAno() {
        var service = service();
        PlanejamentoOrcamento p = service.cadastrar(new PlanejamentoOrcamento(null, 2026, "Orcamento 2026", null));

        ItemPlanejamento dizimos = service.cadastrarItem(p.getId(), itemReceita(CategoriaReceitaOrcamento.DIZIMOS, "10000.00"));
        assertEquals(new BigDecimal("2500.00"), dizimos.getValorRealizado());
        assertEquals(new BigDecimal("25.00"), dizimos.percentualExecucao());

        ItemPlanejamento energia = service.cadastrarItem(p.getId(), itemDespesa(CategoriaDespesa.ENERGIA, "1000.00"));
        assertEquals(new BigDecimal("150.00"), energia.getValorRealizado());
        assertEquals(new BigDecimal("15.00"), energia.percentualExecucao());
    }

    @Test
    void realizadoManualTemPrioridadeSobreCalculado() {
        var service = service();
        PlanejamentoOrcamento p = service.cadastrar(new PlanejamentoOrcamento(null, 2026, "Orcamento 2026", null));
        ItemPlanejamento item = itemReceita(CategoriaReceitaOrcamento.OUTRAS_RECEITAS, "1000.00");
        item.setValorRealizadoInformado(new BigDecimal("777.00"));

        ItemPlanejamento salvo = service.cadastrarItem(p.getId(), item);

        assertEquals(new BigDecimal("777.00"), salvo.getValorRealizado());
    }

    @Test
    void validaAnoECategoriaPorTipo() {
        var service = service();
        assertThrows(NegocioException.class,
                () -> service.cadastrar(new PlanejamentoOrcamento(null, 1999, "Velho", null)));

        PlanejamentoOrcamento p = service.cadastrar(new PlanejamentoOrcamento(null, 2026, "Orcamento 2026", null));
        ItemPlanejamento receitaSemCategoria = itemReceita(null, "100.00");
        assertThrows(NegocioException.class, () -> service.cadastrarItem(p.getId(), receitaSemCategoria));
        ItemPlanejamento despesaSemCategoria = itemDespesa(null, "100.00");
        assertThrows(NegocioException.class, () -> service.cadastrarItem(p.getId(), despesaSemCategoria));
    }
}
