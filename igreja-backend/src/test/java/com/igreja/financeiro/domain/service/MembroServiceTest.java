package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.CargoMembro;
import com.igreja.financeiro.domain.model.Membro;
import com.igreja.financeiro.domain.port.out.MembroRepositoryPort;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.*;

import static java.time.LocalDate.of;

import static org.junit.jupiter.api.Assertions.*;

class MembroServiceTest {

    static class FakeRepo implements MembroRepositoryPort {
        Map<Long, Membro> dados = new HashMap<>();
        long seq = 1;
        public Membro save(Membro m) { if (m.getId() == null) m.setId(seq++); dados.put(m.getId(), m); return m; }
        public Optional<Membro> findById(Long id) { return Optional.ofNullable(dados.get(id)); }
        public List<Membro> findAll(String busca) { return new ArrayList<>(dados.values()); }
        public void deleteById(Long id) { dados.remove(id); }
        public boolean existsByCpf(String cpf) { return dados.values().stream().anyMatch(m -> m.getCpf().equals(cpf.replaceAll("\\D",""))); }
        public boolean existsByEmail(String email) { return dados.values().stream().anyMatch(m -> m.getEmail().equalsIgnoreCase(email)); }
        public long count() { return dados.size(); }
    }

    @Test
    void cadastraComCpfValido() {
        var service = new MembroService(new FakeRepo());
        Membro membro = new Membro(null, "Ana Silva", "ana@email.com", "529.982.247-25", "(11) 99999-0001", LocalDate.of(1990, 5, 20), null);
        membro.setDataCasamento(LocalDate.of(2015, 6, 10));
        Membro salvo = service.cadastrar(membro);
        assertNotNull(salvo.getId());
        assertEquals("52998224725", salvo.getCpf());
        assertEquals(LocalDate.of(1990, 5, 20), salvo.getDataNascimento());
        assertEquals(LocalDate.of(2015, 6, 10), salvo.getDataCasamento());
        assertEquals(CargoMembro.MEMBRO, salvo.getCargo()); // padrao quando nao informado
    }

    @Test
    void rejeitaCpfInvalido() {
        var service = new MembroService(new FakeRepo());
        assertThrows(NegocioException.class,
                () -> service.cadastrar(new Membro(null, "Ana Silva", "ana@email.com", "111.111.111-11", "11999990001", LocalDate.of(1990, 5, 20), null)));
    }

    @Test
    void rejeitaCpfDuplicado() {
        var service = new MembroService(new FakeRepo());
        Membro ana = new Membro(null, "Ana Silva", "ana@email.com", "52998224725", "11999990001", LocalDate.of(1990, 5, 20), null);
        ana.setDataCasamento(LocalDate.of(2015, 6, 10));
        service.cadastrar(ana);
        Membro outra = new Membro(null, "Outra Silva", "outra@email.com", "529.982.247-25", "11988880002", LocalDate.of(1990, 5, 20), null);
        outra.setDataCasamento(LocalDate.of(2015, 6, 10));
        assertThrows(NegocioException.class, () -> service.cadastrar(outra));
    }

    @Test
    void cadastraSemCpf() {
        var service = new MembroService(new FakeRepo());
        Membro semCpf = new Membro(null, "Sem Cpf", "semcpf@email.com", "", "11999990001", LocalDate.of(1990, 5, 20), null);
        Membro salvo = service.cadastrar(semCpf);
        assertNotNull(salvo.getId());
        assertNull(salvo.getCpf()); // vazio vira null para não colidir no índice único

        Membro nulo = new Membro(null, "Cpf Nulo", "cpfnulo@email.com", null, "11999990002", LocalDate.of(1990, 5, 20), null);
        assertNotNull(service.cadastrar(nulo).getId());
    }

    @Test
    void cadastraSemEmailETelefone() {
        var service = new MembroService(new FakeRepo());
        Membro salvo = service.cadastrar(new Membro(null, "Sem Contato", "", "", "11999990001", LocalDate.of(1990, 5, 20), null));
        assertNotNull(salvo.getId());
        assertNull(salvo.getEmail()); // vazio vira null para não colidir no índice único

        Membro outro = new Membro(null, "Outro Sem Contato", null, null, null, LocalDate.of(1990, 5, 20), null);
        assertNotNull(service.cadastrar(outro).getId());
    }

    @Test
    void atualizarNaoAlteraCpfEmailETelefone() {
        var service = new MembroService(new FakeRepo());
        Membro salvo = service.cadastrar(new Membro(null, "Ana Silva", "ana@email.com", "52998224725", "11999990001", LocalDate.of(1990, 5, 20), null));

        Membro edicao = new Membro(null, "Ana Maria", "outro@email.com", "11144477735", "11977770000", LocalDate.of(1990, 5, 20), null);
        Membro atualizado = service.atualizar(salvo.getId(), edicao);

        assertEquals("Ana Maria", atualizado.getNome());
        assertEquals("ana@email.com", atualizado.getEmail()); // mantidos, não editáveis
        assertEquals("11999990001", atualizado.getTelefone());
        assertEquals("52998224725", atualizado.getCpf());
    }

    @Test
    void aceitaSemDataCasamento() {
        var service = new MembroService(new FakeRepo());
        Membro salvo = service.cadastrar(new Membro(null, "Ana Silva", "ana@email.com", "52998224725", "11999990001", LocalDate.of(1990, 5, 20), null));
        assertNull(salvo.getDataCasamento()); // membro pode não ser casado
    }

    @Test
    void rejeitaDataCasamentoFutura() {
        var service = new MembroService(new FakeRepo());
        Membro membro = new Membro(null, "Ana Silva", "ana@email.com", "52998224725", "11999990001", LocalDate.of(1990, 5, 20), null);
        membro.setDataCasamento(LocalDate.now().plusDays(1));
        assertThrows(NegocioException.class, () -> service.cadastrar(membro));
    }
    @Test
    void aceitaSemDataNascimento() {
        var service = new MembroService(new FakeRepo());
        Membro salvo = service.cadastrar(new Membro(null, "Ana Silva", "ana@email.com", "52998224725", "11999990001"));
        assertNull(salvo.getDataNascimento()); // aniversário é opcional
    }

    @Test
    void rejeitaDataNascimentoFutura() {
        var service = new MembroService(new FakeRepo());
        assertThrows(NegocioException.class,
                () -> service.cadastrar(new Membro(null, "Ana Silva", "ana@email.com", "52998224725", "11999990001", LocalDate.now().plusDays(1), null)));
    }
    @Test
    void paginaCom10PorPagina() {
        var repo = new FakeRepo();
        var service = new MembroService(repo);
        for (int i = 1; i <= 25; i++) {
            Membro m = new Membro(null, "Membro Teste " + i, "m" + i + "@email.com",
                    String.format("529982247%02d", i), "11999990001", LocalDate.of(1990, 5, 20), null);
            repo.save(m); // direto no fake (sem validar CPF/e-mail repetidos)
        }

        var p0 = service.listarPaginado(null, 0, 10);
        assertEquals(10, p0.conteudo().size());
        assertEquals(0, p0.pagina());
        assertEquals(25, p0.totalElementos());
        assertEquals(3, p0.totalPaginas());

        var p2 = service.listarPaginado(null, 2, 10);
        assertEquals(5, p2.conteudo().size());
        assertEquals(2, p2.pagina());

        // página além do fim volta para a última válida
        var p9 = service.listarPaginado(null, 9, 10);
        assertEquals(2, p9.pagina());
        assertEquals(5, p9.conteudo().size());
    }

    @Test
    void rejeitaNomeSemSobrenome() {
        var service = new MembroService(new FakeRepo());

        NegocioException ex = assertThrows(NegocioException.class,
                () -> service.cadastrar(new Membro(null, "Ana", "ana@email.com", "52998224725", "11999990001",
                        LocalDate.of(1990, 5, 20), null)));
        assertEquals("Informe ao menos nome e sobrenome", ex.getMessage());

        // Nome com espaços nas bordas e várias palavras é aceito
        Membro salvo = service.cadastrar(new Membro(null, "  Ana  Silva ", "ana.silva@email.com",
                "11144477735", "11999990002", LocalDate.of(1990, 5, 20), null));
        assertNotNull(salvo.getId());
    }

    @Test
    void cadastraComCargoInformado() {
        var service = new MembroService(new FakeRepo());
        Membro membro = new Membro(null, "Pr. Teste", "pr@teste.com", "52998224725", "11999990001",
                LocalDate.of(1980, 1, 1), null);
        membro.setCargo(CargoMembro.PASTOR);
        membro.setDataCasamento(LocalDate.of(2005, 3, 15));
        Membro salvo = service.cadastrar(membro);
        assertEquals(CargoMembro.PASTOR, salvo.getCargo());
    }
}
