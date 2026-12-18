package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.*;
import com.igreja.financeiro.domain.port.out.CampanhaRepositoryPort;
import com.igreja.financeiro.domain.port.out.OfertaRepositoryPort;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class CampanhaServiceTest {

    static class FakeCampanhas implements CampanhaRepositoryPort {
        Map<Long, Campanha> dados = new HashMap<>();
        long seq = 1;
        public Campanha save(Campanha c) { if (c.getId() == null) c.setId(seq++); dados.put(c.getId(), c); return c; }
        public Optional<Campanha> findById(Long id) { return Optional.ofNullable(dados.get(id)); }
        public List<Campanha> findAll() { return new ArrayList<>(dados.values()); }
        public void deleteById(Long id) { dados.remove(id); }
    }

    static class FakeOfertas implements OfertaRepositoryPort {
        List<Oferta> dados = new ArrayList<>();
        public Oferta save(Oferta o) { dados.add(o); return o; }
        public Optional<Oferta> findById(Long id) { return Optional.empty(); }
        public List<Oferta> findAll(LocalDate i, LocalDate f, Long m, TipoOferta t, Long campanhaId, Boolean semCampanha, FormaPagamento formaPagamento) { return dados; }
        public void deleteById(Long id) { }
        public BigDecimal somar(LocalDate i, LocalDate f) { return BigDecimal.ZERO; }
        public Map<TipoOferta, BigDecimal> somarPorTipo(LocalDate i, LocalDate f) { return Map.of(); }
        public Map<FormaPagamento, BigDecimal> somarPorFormaPagamento(LocalDate i, LocalDate f) { return Map.of(); }
            public BigDecimal somarContabilizaveis(LocalDate i, LocalDate f) { return somar(i, f); }
            public Map<FormaPagamento, BigDecimal> somarPorFormaPagamentoContabilizaveis(LocalDate i, LocalDate f) { return somarPorFormaPagamento(i, f); }
        public BigDecimal somarPorCampanha(Long campanhaId) {
            return dados.stream().filter(o -> campanhaId.equals(o.getCampanhaId()))
                    .map(Oferta::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        public List<Oferta> findByCampanhaId(Long campanhaId) {
            return dados.stream().filter(o -> campanhaId.equals(o.getCampanhaId())).toList();
        }
    }

    private Campanha campanha(String nome, String meta, LocalDate inicio, LocalDate fim) {
        return new Campanha(null, nome, null, new BigDecimal(meta), inicio, fim, null);
    }

    @Test
    void totalArrecadadoPercentualFaltaEStatus() {
        var ofertas = new FakeOfertas();
        var service = new CampanhaService(new FakeCampanhas(), ofertas);
        Campanha salva = service.cadastrar(campanha("Construcao", "10000.00",
                LocalDate.now().minusDays(10), LocalDate.now().plusDays(20)));

        Oferta o1 = new Oferta(null, null, TipoOferta.MISSIONARIA, new BigDecimal("1200.00"), FormaPagamento.PIX, LocalDate.now(), null);
        o1.setCampanhaId(salva.getId());
        Oferta o2 = new Oferta(null, null, TipoOferta.ALCADA, new BigDecimal("800.00"), FormaPagamento.DINHEIRO, LocalDate.now(), null);
        o2.setCampanhaId(salva.getId());
        ofertas.save(o1);
        ofertas.save(o2);

        Campanha atual = service.buscarPorId(salva.getId());
        assertEquals(new BigDecimal("2000.00"), atual.getTotalArrecadado());
        assertEquals(new BigDecimal("20.00"), atual.percentual());
        assertEquals(new BigDecimal("8000.00"), atual.falta());
        assertEquals(StatusCampanha.ATIVA, atual.status(LocalDate.now()));
    }

    @Test
    void statusConcluidaQuandoAtingeMetaENaoIniciadaQuandoFutura() {
        var ofertas = new FakeOfertas();
        var service = new CampanhaService(new FakeCampanhas(), ofertas);

        Campanha futura = service.cadastrar(campanha("Futura", "500.00",
                LocalDate.now().plusDays(30), LocalDate.now().plusDays(60)));
        assertEquals(StatusCampanha.NAO_INICIADA, futura.status(LocalDate.now()));

        Campanha concluida = service.cadastrar(campanha("Ja feita", "100.00",
                LocalDate.now().minusDays(10), LocalDate.now().plusDays(10)));
        Oferta o = new Oferta(null, null, TipoOferta.ALCADA, new BigDecimal("100.00"), FormaPagamento.PIX, LocalDate.now(), null);
        o.setCampanhaId(concluida.getId());
        ofertas.save(o);
        assertEquals(StatusCampanha.CONCLUIDA, service.buscarPorId(concluida.getId()).status(LocalDate.now()));
    }

    @Test
    void rejeitaMetaZeroEPeriodoInvertido() {
        var service = new CampanhaService(new FakeCampanhas(), new FakeOfertas());
        assertThrows(NegocioException.class, () -> service.cadastrar(campanha("X", "0.00",
                LocalDate.now(), LocalDate.now().plusDays(1))));
        assertThrows(NegocioException.class, () -> service.cadastrar(campanha("X", "100.00",
                LocalDate.now().plusDays(10), LocalDate.now())));
    }
}
