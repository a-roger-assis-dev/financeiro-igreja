package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.Campanha;
import com.igreja.financeiro.domain.model.EspacoComprovantes;
import com.igreja.financeiro.domain.model.FormaPagamento;
import com.igreja.financeiro.domain.model.Membro;
import com.igreja.financeiro.domain.model.Oferta;
import com.igreja.financeiro.domain.model.TipoOferta;
import com.igreja.financeiro.domain.port.out.ArmazenamentoComprovantePort;
import com.igreja.financeiro.domain.port.out.CampanhaRepositoryPort;
import com.igreja.financeiro.domain.port.out.MembroRepositoryPort;
import com.igreja.financeiro.domain.port.out.OfertaRepositoryPort;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class OfertaServiceTest {

    static class OfertaRepo implements OfertaRepositoryPort {
        private final List<Oferta> dados;
        OfertaRepo(List<Oferta> dados) { this.dados = dados; }
        public Oferta save(Oferta o) { return o; }
        public Optional<Oferta> findById(Long id) { return dados.stream().filter(o -> id.equals(o.getId())).findFirst(); }
        public List<Oferta> findAll(LocalDate i, LocalDate f, Long membroId, TipoOferta tipo, Long campanhaId, Boolean semCampanha, FormaPagamento formaPagamento) { return dados; }
        public void deleteById(Long id) { }
        public BigDecimal somar(LocalDate i, LocalDate f) { return BigDecimal.ZERO; }
        public Map<TipoOferta, BigDecimal> somarPorTipo(LocalDate i, LocalDate f) { return Map.of(); }
        public Map<FormaPagamento, BigDecimal> somarPorFormaPagamento(LocalDate i, LocalDate f) { return Map.of(); }
        public BigDecimal somarPorCampanha(Long campanhaId) { return BigDecimal.ZERO; }
        public BigDecimal somarContabilizaveis(LocalDate i, LocalDate f) { return BigDecimal.ZERO; }
        public Map<FormaPagamento, BigDecimal> somarPorFormaPagamentoContabilizaveis(LocalDate i, LocalDate f) { return Map.of(); }
        public List<Oferta> findByCampanhaId(Long campanhaId) { return List.of(); }
    }

    static class MembroRepo implements MembroRepositoryPort {
        public Membro save(Membro m) { return m; }
        public Optional<Membro> findById(Long id) { return Optional.empty(); }
        public List<Membro> findAll(String busca) { return List.of(); }
        public void deleteById(Long id) { }
        public boolean existsByCpf(String cpf) { return false; }
        public boolean existsByEmail(String email) { return false; }
        public long count() { return 0; }
    }

    static class CampanhaRepo implements CampanhaRepositoryPort {
        public Campanha save(Campanha c) { return c; }
        public Optional<Campanha> findById(Long id) { return Optional.empty(); }
        public List<Campanha> findAll() { return List.of(); }
        public void deleteById(Long id) { }
    }

    static class StorageFake implements ArmazenamentoComprovantePort {
        public String salvar(String categoria, Long entidadeId, String nomeOriginal, byte[] conteudo) { return "x"; }
        public byte[] ler(String caminhoRelativo) { return new byte[0]; }
        public void excluir(String caminhoRelativo) { }
        public EspacoComprovantes espaco() { return new EspacoComprovantes(0, 0, 0, 0); }
    }

    private OfertaService serviceComCincoOfertas() {
        List<Oferta> ofertas = List.of(
                new Oferta(1L, 1L, TipoOferta.MISSIONARIA, new BigDecimal("10.00"), FormaPagamento.PIX, LocalDate.of(2026, 12, 1), null),
                new Oferta(2L, 1L, TipoOferta.MISSIONARIA, new BigDecimal("20.00"), FormaPagamento.PIX, LocalDate.of(2026, 12, 2), null),
                new Oferta(3L, 1L, TipoOferta.ALCADA, new BigDecimal("30.00"), FormaPagamento.DINHEIRO, LocalDate.of(2026, 12, 3), null),
                new Oferta(4L, 1L, TipoOferta.ESPECIAL, new BigDecimal("40.00"), FormaPagamento.PIX, LocalDate.of(2026, 12, 4), null),
                new Oferta(5L, 1L, TipoOferta.ESPECIAL, new BigDecimal("50.00"), FormaPagamento.PIX, LocalDate.of(2026, 12, 5), null));
        return new OfertaService(new OfertaRepo(ofertas), new MembroRepo(), new CampanhaRepo(), new StorageFake());
    }

    @Test
    void listarPaginadoFatiasNaOrdemDaLista() {
        var service = serviceComCincoOfertas();

        var pagina0 = service.listarPaginado(null, null, null, null, null, null, null, 0, 2);
        assertEquals(List.of(1L, 2L), pagina0.conteudo().stream().map(Oferta::getId).toList());
        assertEquals(5, pagina0.totalElementos());
        assertEquals(3, pagina0.totalPaginas());

        var ultima = service.listarPaginado(null, null, null, null, null, null, null, 2, 2);
        assertEquals(List.of(5L), ultima.conteudo().stream().map(Oferta::getId).toList());

        var alemDoFim = service.listarPaginado(null, null, null, null, null, null, null, 99, 2);
        assertEquals(2, alemDoFim.pagina());

        assertThrows(NegocioException.class,
                () -> service.listarPaginado(null, null, null, null, null, null, null, -1, 2));
        assertThrows(NegocioException.class,
                () -> service.listarPaginado(null, null, null, null, null, null, null, 0, 0));
    }
}
