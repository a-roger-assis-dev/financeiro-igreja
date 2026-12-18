package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.CargoMembro;
import com.igreja.financeiro.domain.model.FechamentoMes;
import com.igreja.financeiro.domain.model.Membro;
import com.igreja.financeiro.domain.port.out.FechamentoRepositoryPort;
import com.igreja.financeiro.domain.port.out.MembroRepositoryPort;
import com.igreja.financeiro.domain.util.FechamentoValidator;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class FechamentoServiceTest {

    static class MembrosFake implements MembroRepositoryPort {
        public Membro save(Membro m) { return m; }
        public Optional<Membro> findById(Long id) { return findAll(null).stream().filter(m -> id.equals(m.getId())).findFirst(); }
        public List<Membro> findAll(String busca) {
            Membro pastor = new Membro(1L, "Pastor Marcos", "p@email.com", "52998224725", "11999990001");
            pastor.setCargo(CargoMembro.PASTOR);
            Membro tesoureiro = new Membro(2L, "Irmão Jorge", "t@email.com", "11144477735", "11999990002");
            tesoureiro.setCargo(CargoMembro.TESOUREIRO);
            Membro comum = new Membro(3L, "Ana Comum", "a@email.com", "39053344705", "11999990003");
            comum.setCargo(CargoMembro.MEMBRO);
            return List.of(pastor, tesoureiro, comum);
        }
        public void deleteById(Long id) { }
        public boolean existsByCpf(String cpf) { return false; }
        public boolean existsByEmail(String email) { return false; }
        public long count() { return findAll(null).size(); }
    }

    static class FakeRepo implements FechamentoRepositoryPort {
        List<FechamentoMes> dados = new ArrayList<>();
        private long seq = 1;
        public FechamentoMes save(FechamentoMes f) { if (f.getId() == null) f.setId(seq++); dados.add(f); return f; }
        public Optional<FechamentoMes> findById(Long id) { return dados.stream().filter(f -> id.equals(f.getId())).findFirst(); }
        public Optional<FechamentoMes> findByAnoMes(int ano, int mes) {
            return dados.stream().filter(f -> f.getAno() == ano && f.getMes() == mes).findFirst();
        }
        public boolean existsByAnoMes(int ano, int mes) { return findByAnoMes(ano, mes).isPresent(); }
        public List<FechamentoMes> findAll() { return dados; }
    }

    @Test
    void fechaMesComResponsavelEDataHora() {
        var service = new FechamentoService(new FakeRepo(), new MembrosFake());

        FechamentoMes salvo = service.fechar(new FechamentoMes(null, 2026, 12, "  Irmão Jorge  ", null));

        assertNotNull(salvo.getId());
        assertEquals("Irmão Jorge", salvo.getFechadoPor());
        assertNotNull(salvo.getFechadoEm());
        assertEquals(1, service.listar().size());
        assertTrue(service.buscarPorCompetencia(2026, 12).isPresent());
    }

    @Test
    void rejeitaMesDuplicadoSemResponsavelEMesInvalido() {
        var service = new FechamentoService(new FakeRepo(), new MembrosFake());
        service.fechar(new FechamentoMes(null, 2026, 12, "Irmão Jorge", null));

        assertThrows(NegocioException.class,
                () -> service.fechar(new FechamentoMes(null, 2026, 12, "Pastor Marcos", null)));
        assertThrows(NegocioException.class,
                () -> service.fechar(new FechamentoMes(null, 2027, 1, " ", null)));
        assertThrows(NegocioException.class,
                () -> service.fechar(new FechamentoMes(null, 2027, 13, "Irmão Jorge", null)));
    }

    @Test
    void somentePastorOuTesoureiroPodeFechar() {
        var service = new FechamentoService(new FakeRepo(), new MembrosFake());

        // membro comum e nome inexistente são rejeitados
        assertThrows(NegocioException.class,
                () -> service.fechar(new FechamentoMes(null, 2026, 12, "Ana Comum", null)));
        assertThrows(NegocioException.class,
                () -> service.fechar(new FechamentoMes(null, 2026, 12, "Nao Cadastrado", null)));

        // pastor e tesoureiro (da lista de membros) fecham normalmente
        assertEquals("Pastor Marcos",
                service.fechar(new FechamentoMes(null, 2026, 12, "Pastor Marcos", null)).getFechadoPor());
        assertEquals("Irmão Jorge",
                service.fechar(new FechamentoMes(null, 2027, 1, "Irmão Jorge", null)).getFechadoPor());
    }

    @Test
    void travaLancamentosDoMesFechado() {
        var repo = new FakeRepo();
        var service = new FechamentoService(repo);
        service.fechar(new FechamentoMes(null, 2026, 12, "Jorge", null));

        // Dezembro/2026 fechado: qualquer data do mês é bloqueada
        assertThrows(NegocioException.class,
                () -> FechamentoValidator.garantirMesAberto(repo, LocalDate.of(2026, 12, 1)));
        assertThrows(NegocioException.class,
                () -> FechamentoValidator.garantirMesAberto(repo, LocalDate.of(2026, 12, 31)));

        // Outros meses passam
        assertDoesNotThrow(() -> FechamentoValidator.garantirMesAberto(repo, LocalDate.of(2026, 11, 30)));
        assertDoesNotThrow(() -> FechamentoValidator.garantirMesAberto(repo, LocalDate.of(2027, 1, 1)));
        assertDoesNotThrow(() -> FechamentoValidator.garantirMesAberto(null, LocalDate.of(2026, 12, 15)));
    }
}
