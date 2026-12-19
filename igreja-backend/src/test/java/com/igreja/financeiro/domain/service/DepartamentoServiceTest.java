package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.exception.NaoEncontradoException;
import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.Departamento;
import com.igreja.financeiro.domain.model.DepartamentoResponsavel;
import com.igreja.financeiro.domain.model.Membro;
import com.igreja.financeiro.domain.model.TipoOferta;
import com.igreja.financeiro.domain.port.out.DepartamentoRepositoryPort;
import com.igreja.financeiro.domain.port.out.MembroRepositoryPort;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class DepartamentoServiceTest {

    static class FakeDepartamentos implements DepartamentoRepositoryPort {
        Map<Long, Departamento> dados = new HashMap<>();
        long seq = 1;
        public Departamento save(Departamento d) { if (d.getId() == null) d.setId(seq++); dados.put(d.getId(), d); return d; }
        public Optional<Departamento> findById(Long id) { return Optional.ofNullable(dados.get(id)); }
        public List<Departamento> findAll() { return new ArrayList<>(dados.values()); }
        public void deleteById(Long id) { dados.remove(id); }
    }

    static class FakeMembros implements MembroRepositoryPort {
        Map<Long, Membro> dados = new HashMap<>();
        long seq = 1;
        FakeMembros() {
            cadastrar("Jose Santos");
            cadastrar("Maria Souza");
        }
        private Membro cadastrar(String nome) {
            Membro m = new Membro(null, nome, null, null, null, LocalDate.of(1990, 1, 1), null);
            return save(m);
        }
        public Membro save(Membro m) { if (m.getId() == null) m.setId(seq++); dados.put(m.getId(), m); return m; }
        public Optional<Membro> findById(Long id) { return Optional.ofNullable(dados.get(id)); }
        public List<Membro> findAll(String busca) { return new ArrayList<>(dados.values()); }
        public void deleteById(Long id) { dados.remove(id); }
        public boolean existsByCpf(String cpf) { return false; }
        public boolean existsByEmail(String email) { return false; }
        public long count() { return dados.size(); }
    }

    private List<DepartamentoResponsavel> responsaveis(Long... ids) {
        return Arrays.stream(ids).map(id -> new DepartamentoResponsavel(id, null)).toList();
    }

    @Test
    void cadastraDepartamentoComVariosResponsaveisMembros() {
        var service = new DepartamentoService(new FakeDepartamentos(), new FakeMembros());
        Departamento salvo = service.cadastrar(new Departamento(null, "  Louvor  ",
                responsaveis(1L, 2L), TipoOferta.ESPECIAL, "  Equipe de louvor  "));
        assertNotNull(salvo.getId());
        assertEquals("Louvor", salvo.getNome());
        assertEquals("Equipe de louvor", salvo.getDescricao());
        assertEquals(TipoOferta.ESPECIAL, salvo.getTipoOferta());
        // Vários responsáveis, todos resolvidos para membros cadastrados
        assertEquals(2, salvo.getResponsaveis().size());
        assertEquals(1L, salvo.getResponsaveis().get(0).id());
        assertEquals("Jose Santos", salvo.getResponsaveis().get(0).nome());
        assertEquals(2L, salvo.getResponsaveis().get(1).id());
        assertEquals("Maria Souza", salvo.getResponsaveis().get(1).nome());
    }

    @Test
    void rejeitaNomeEmBrancoOuSemResponsavel() {
        var service = new DepartamentoService(new FakeDepartamentos(), new FakeMembros());
        assertThrows(NegocioException.class, () -> service.cadastrar(new Departamento(null, " ", responsaveis(1L), null)));
        assertThrows(NegocioException.class, () -> service.cadastrar(new Departamento(null, "Missões", List.of(), null)));
        assertThrows(NegocioException.class, () -> service.cadastrar(new Departamento(null, "Missões", null, null)));
    }

    @Test
    void rejeitaResponsavelQueNaoEMembroCadastrado() {
        var service = new DepartamentoService(new FakeDepartamentos(), new FakeMembros());
        assertThrows(NegocioException.class,
                () -> service.cadastrar(new Departamento(null, "Missões", responsaveis(1L, 999L), null)));
    }

    @Test
    void rejeitaNomeDuplicadoIgnorandoMaiusculas() {
        var service = new DepartamentoService(new FakeDepartamentos(), new FakeMembros());
        service.cadastrar(new Departamento(null, "Jovens", responsaveis(1L), null));
        assertThrows(NegocioException.class,
                () -> service.cadastrar(new Departamento(null, "  jovens ", responsaveis(2L), null)));
    }

    @Test
    void atualizarTrocaResponsaveisEPermiteMesmoNome() {
        var service = new DepartamentoService(new FakeDepartamentos(), new FakeMembros());
        Departamento salvo = service.cadastrar(new Departamento(null, "Jovens", responsaveis(1L), null));
        service.cadastrar(new Departamento(null, "Crianças", responsaveis(1L), null));

        Departamento atualizado = service.atualizar(salvo.getId(),
                new Departamento(null, "JOVENS", responsaveis(2L, 1L), TipoOferta.MISSIONARIA, "Culto de jovens"));
        assertEquals("JOVENS", atualizado.getNome());
        assertEquals(TipoOferta.MISSIONARIA, atualizado.getTipoOferta());
        assertEquals(2, atualizado.getResponsaveis().size());
        assertEquals("Maria Souza", atualizado.getResponsaveis().get(0).nome());
        assertEquals("Jose Santos", atualizado.getResponsaveis().get(1).nome());
        assertEquals("Culto de jovens", atualizado.getDescricao());

        assertThrows(NegocioException.class,
                () -> service.atualizar(salvo.getId(), new Departamento(null, "Crianças", responsaveis(2L), null)));
    }

    @Test
    void excluirEBuscarInexistente() {
        var service = new DepartamentoService(new FakeDepartamentos(), new FakeMembros());
        Departamento salvo = service.cadastrar(new Departamento(null, "Missões", responsaveis(1L), null));
        assertEquals(1, service.listar().size());
        service.excluir(salvo.getId());
        assertTrue(service.listar().isEmpty());
        assertThrows(NaoEncontradoException.class, () -> service.buscarPorId(salvo.getId()));
        assertThrows(NaoEncontradoException.class, () -> service.excluir(999L));
    }
}
