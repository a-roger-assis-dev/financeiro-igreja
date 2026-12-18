package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.CategoriaPatrimonio;
import com.igreja.financeiro.domain.model.Patrimonio;
import com.igreja.financeiro.domain.model.SituacaoPatrimonio;
import com.igreja.financeiro.domain.port.out.PatrimonioRepositoryPort;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class PatrimonioServiceTest {

    static class FakeRepo implements PatrimonioRepositoryPort {
        Map<Long, Patrimonio> dados = new HashMap<>();
        long seq = 1;
        public Patrimonio save(Patrimonio p) { if (p.getId() == null) p.setId(seq++); dados.put(p.getId(), p); return p; }
        public Optional<Patrimonio> findById(Long id) { return Optional.ofNullable(dados.get(id)); }
        public List<Patrimonio> findAll(String busca, CategoriaPatrimonio categoria, SituacaoPatrimonio situacao) {
            return dados.values().stream()
                    .filter(p -> categoria == null || p.getCategoria() == categoria)
                    .filter(p -> situacao == null || p.getSituacao() == situacao)
                    .filter(p -> busca == null || busca.isBlank()
                            || p.getDescricao().toLowerCase().contains(busca.toLowerCase()))
                    .toList();
        }
        public void deleteById(Long id) { dados.remove(id); }
        public boolean existsByNumeroPatrimonioIgnoreCase(String numero) {
            return dados.values().stream().anyMatch(p -> numero.equalsIgnoreCase(p.getNumeroPatrimonio()));
        }
    }

    private Patrimonio bem(String descricao, CategoriaPatrimonio categoria, int qtd, String valor) {
        return new Patrimonio(null, descricao, categoria, qtd, new BigDecimal(valor),
                LocalDate.of(2026, 1, 10), SituacaoPatrimonio.BOM, "Templo", null, null, null);
    }

    @Test
    void cadastraECalculaValorTotal() {
        var service = new PatrimonioService(new FakeRepo());
        Patrimonio salvo = service.cadastrar(bem("Cadeiras", CategoriaPatrimonio.MOBILIARIO, 100, "250.00"));
        assertNotNull(salvo.getId());
        assertEquals(new BigDecimal("25000.00"), salvo.valorTotal());
    }

    @Test
    void rejeitaQuantidadeMenorQueUmEValorNegativo() {
        var service = new PatrimonioService(new FakeRepo());
        assertThrows(NegocioException.class,
                () -> service.cadastrar(bem("Cadeiras", CategoriaPatrimonio.MOBILIARIO, 0, "10.00")));
        assertThrows(NegocioException.class,
                () -> service.cadastrar(bem("Cadeiras", CategoriaPatrimonio.MOBILIARIO, 1, "-5.00")));
        assertThrows(NegocioException.class,
                () -> service.cadastrar(bem("", CategoriaPatrimonio.MOBILIARIO, 1, "10.00")));
    }

    @Test
    void rejeitaNumeroPatrimonioDuplicadoMasPermiteNoMesmoBem() {
        var service = new PatrimonioService(new FakeRepo());
        Patrimonio bem = bem("Teclado", CategoriaPatrimonio.INSTRUMENTOS_MUSICAIS, 1, "3000.00");
        bem.setNumeroPatrimonio("PAT-001");
        Patrimonio salvo = service.cadastrar(bem);

        Patrimonio outro = bem("Violao", CategoriaPatrimonio.INSTRUMENTOS_MUSICAIS, 1, "800.00");
        outro.setNumeroPatrimonio("pat-001");
        assertThrows(NegocioException.class, () -> service.cadastrar(outro));

        // atualizar o proprio bem mantendo o numero nao pode falhar
        assertDoesNotThrow(() -> service.atualizar(salvo.getId(), bem));
    }

    @Test
    void filtraPorCategoriaSituacaoEBusca() {
        var service = new PatrimonioService(new FakeRepo());
        service.cadastrar(bem("Cadeiras", CategoriaPatrimonio.MOBILIARIO, 10, "100.00"));
        Patrimonio teclado = bem("Teclado", CategoriaPatrimonio.INSTRUMENTOS_MUSICAIS, 1, "3000.00");
        teclado.setSituacao(SituacaoPatrimonio.EM_MANUTENCAO);
        service.cadastrar(teclado);

        assertEquals(1, service.listar(null, CategoriaPatrimonio.INSTRUMENTOS_MUSICAIS, null).size());
        assertEquals(1, service.listar(null, null, SituacaoPatrimonio.EM_MANUTENCAO).size());
        assertEquals(1, service.listar("teclado", null, null).size());
        assertEquals(2, service.listar(null, null, null).size());
    }
}
