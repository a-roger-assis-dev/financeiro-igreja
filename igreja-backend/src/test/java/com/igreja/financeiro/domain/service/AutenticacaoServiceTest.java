package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.exception.ContaBloqueadaException;
import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.CargoMembro;
import com.igreja.financeiro.domain.model.Membro;
import com.igreja.financeiro.domain.model.UsuarioAcesso;
import com.igreja.financeiro.domain.model.UsuarioAutenticado;
import com.igreja.financeiro.domain.port.out.CodificadorSenhaPort;
import com.igreja.financeiro.domain.port.out.MembroRepositoryPort;
import com.igreja.financeiro.domain.port.out.UsuarioAcessoRepositoryPort;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class AutenticacaoServiceTest {

    static class MembrosFake implements MembroRepositoryPort {
        final Map<Long, Membro> dados = new LinkedHashMap<>();
        long proxId = 1;

        Membro salvar(String nome, String email, CargoMembro cargo) {
            Membro m = new Membro(null, nome, email, "52998224725", null);
            m.setCargo(cargo);
            return save(m);
        }

        @Override public Membro save(Membro membro) {
            if (membro.getId() == null) membro.setId(proxId++);
            dados.put(membro.getId(), membro);
            return membro;
        }
        @Override public Optional<Membro> findById(Long id) { return Optional.ofNullable(dados.get(id)); }
        @Override public List<Membro> findAll(String busca) { return new ArrayList<>(dados.values()); }
        @Override public void deleteById(Long id) { dados.remove(id); }
        @Override public boolean existsByCpf(String cpf) { return false; }
        @Override public boolean existsByEmail(String email) { return false; }
        @Override public long count() { return dados.size(); }
    }

    static class UsuariosFake implements UsuarioAcessoRepositoryPort {
        final Map<Long, UsuarioAcesso> dados = new LinkedHashMap<>();
        long proxId = 1;

        @Override public UsuarioAcesso save(UsuarioAcesso u) {
            if (u.getId() == null) u.setId(proxId++);
            dados.put(u.getMembroId(), u);
            return u;
        }
        @Override public Optional<UsuarioAcesso> findByMembroId(Long membroId) {
            return Optional.ofNullable(dados.get(membroId));
        }
    }

    static class CodificadorFake implements CodificadorSenhaPort {
        @Override public String codificar(String senhaPura) { return "hash:" + senhaPura; }
        @Override public boolean corresponde(String senhaPura, String senhaHash) {
            return senhaHash != null && senhaHash.equals(codificar(senhaPura));
        }
    }

    private final MembrosFake membros = new MembrosFake();
    private final UsuariosFake usuarios = new UsuariosFake();
    private final AutenticacaoService service = new AutenticacaoService(membros, usuarios, new CodificadorFake());

    @Test
    void loginPastorComSenhaInicialExigeTroca() {
        membros.salvar("Marcos Barreto", "marcos@email.com", CargoMembro.PASTOR);

        UsuarioAutenticado usuario = service.autenticar(" MARCOS@email.com ", AutenticacaoService.SENHA_INICIAL);

        assertEquals("Marcos Barreto", usuario.nome());
        assertEquals(CargoMembro.PASTOR, usuario.cargo());
        assertTrue(usuario.trocarSenhaObrigatorio());
    }

    @Test
    void loginNegadoParaMembroComumESenhaErrada() {
        membros.salvar("Jose Santos", "jose@email.com", CargoMembro.MEMBRO);
        membros.salvar("Jorge Silva", "jorge@email.com", CargoMembro.TESOUREIRO);

        NegocioException comum = assertThrows(NegocioException.class,
                () -> service.autenticar("jose@email.com", AutenticacaoService.SENHA_INICIAL));
        assertTrue(comum.getMessage().contains("Pastor e Tesoureiro"));

        assertThrows(NegocioException.class,
                () -> service.autenticar("jorge@email.com", "senha-errada"));
        assertThrows(NegocioException.class,
                () -> service.autenticar("ninguem@email.com", AutenticacaoService.SENHA_INICIAL));
    }

    @Test
    void trocarSenhaPropriaLimpaObrigatoriedade() {
        Membro pastor = membros.salvar("Marcos Barreto", "marcos@email.com", CargoMembro.PASTOR);

        assertThrows(NegocioException.class,
                () -> service.trocarSenhaPropria(pastor.getId(), "errada", "nova1234"));

        UsuarioAutenticado atualizado = service.trocarSenhaPropria(pastor.getId(), AutenticacaoService.SENHA_INICIAL, "nova1234");
        assertFalse(atualizado.trocarSenhaObrigatorio());
        assertEquals("Marcos Barreto", service.autenticar("marcos@email.com", "nova1234").nome());
        assertThrows(NegocioException.class,
                () -> service.autenticar("marcos@email.com", AutenticacaoService.SENHA_INICIAL));
    }

    @Test
    void redefinirSenhaDeOutroAutorizadoMarcaTemporaria() {
        Membro pastor = membros.salvar("Marcos Barreto", "marcos@email.com", CargoMembro.PASTOR);
        Membro tesoureiro = membros.salvar("Jorge Silva", "jorge@email.com", CargoMembro.TESOUREIRO);

        UsuarioAutenticado alvo = service.redefinirSenha(pastor.getId(), tesoureiro.getId(), "temp1234");

        assertEquals(tesoureiro.getId(), alvo.membroId());
        assertTrue(alvo.trocarSenhaObrigatorio());
        assertEquals("Jorge Silva", service.autenticar("jorge@email.com", "temp1234").nome());
    }

    @Test
    void garantirAcessosCriaPadroesQuandoNaoHaAutorizado() {
        service.garantirAcessosAutorizados();

        List<String> emails = service.listarAutorizados().stream()
                .map(UsuarioAutenticado::email).collect(Collectors.toList());
        assertEquals(List.of("pastor@igreja.local", "tesoureiro@igreja.local"), emails);
    }

    @Test
    void bloqueiaContaAposCincoTentativasErradasPor30Minutos() {
        membros.salvar("Marcos Barreto", "marcos@email.com", CargoMembro.PASTOR);

        // 1a até a 4a tentativa: recusa avisa quantas tentativas restam
        for (int i = 1; i < AutenticacaoService.TENTATIVAS_MAXIMAS; i++) {
            NegocioException erro = assertThrows(NegocioException.class,
                    () -> service.autenticar("marcos@email.com", "senha-errada"));
            assertFalse(erro instanceof ContaBloqueadaException, "nao deve bloquear antes do limite");
            assertTrue(erro.getMessage().contains("restantes"), "deve avisar tentativas restantes");
        }

        // 5a tentativa: conta bloqueada
        assertThrows(ContaBloqueadaException.class,
                () -> service.autenticar("marcos@email.com", "senha-errada"));

        // Durante o bloqueio nem a senha certa passa
        assertThrows(ContaBloqueadaException.class,
                () -> service.autenticar("marcos@email.com", AutenticacaoService.SENHA_INICIAL));
    }

    @Test
    void bloqueioExpiraELoginCorretoZeraTentativas() {
        Membro pastor = membros.salvar("Marcos Barreto", "marcos@email.com", CargoMembro.PASTOR);
        for (int i = 0; i < AutenticacaoService.TENTATIVAS_MAXIMAS; i++) {
            assertThrows(NegocioException.class,
                    () -> service.autenticar("marcos@email.com", "senha-errada"));
        }
        assertThrows(ContaBloqueadaException.class,
                () -> service.autenticar("marcos@email.com", "senha-errada"));

        // Simula a passagem do tempo: bloqueadoAte no passado (o teste nao pode esperar 30 min)
        UsuarioAcesso acesso = usuarios.findByMembroId(pastor.getId()).orElseThrow();
        acesso.setBloqueadoAte(LocalDateTime.now().minusMinutes(1));
        usuarios.save(acesso);

        // Bloqueio expirou: autentica com a senha certa e o contador zera
        assertEquals("Marcos Barreto",
                service.autenticar("marcos@email.com", AutenticacaoService.SENHA_INICIAL).nome());
        UsuarioAcesso depois = usuarios.findByMembroId(pastor.getId()).orElseThrow();
        assertEquals(0, depois.getTentativasInvalidas());
        assertNull(depois.getBloqueadoAte());

        // Contador zerado: nova errada volta a avisar 4 tentativas restantes
        NegocioException novaErrada = assertThrows(NegocioException.class,
                () -> service.autenticar("marcos@email.com", "outra-errada"));
        assertFalse(novaErrada instanceof ContaBloqueadaException);
        assertTrue(novaErrada.getMessage().contains("4"), "deve restar 4 tentativas");
    }
}
