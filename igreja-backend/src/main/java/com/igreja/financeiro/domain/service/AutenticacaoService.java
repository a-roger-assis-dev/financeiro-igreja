package com.igreja.financeiro.domain.service;

import com.igreja.financeiro.domain.exception.ContaBloqueadaException;
import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.CargoMembro;
import com.igreja.financeiro.domain.model.Membro;
import com.igreja.financeiro.domain.model.UsuarioAcesso;
import com.igreja.financeiro.domain.model.UsuarioAutenticado;
import com.igreja.financeiro.domain.port.in.AutenticacaoUseCase;
import com.igreja.financeiro.domain.port.out.CodificadorSenhaPort;
import com.igreja.financeiro.domain.port.out.MembroRepositoryPort;
import com.igreja.financeiro.domain.port.out.UsuarioAcessoRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * Autenticação/autorização: somente membros com cargo PASTOR ou TESOUREIRO acessam o sistema.
 * Login = e-mail do cadastro do membro. Quem ainda não tem acesso cadastrado recebe a senha
 * inicial padrão e é obrigado a trocá-la no primeiro acesso.
 *
 * Proteção contra força bruta: após {@link #TENTATIVAS_MAXIMAS} senhas erradas a conta é
 * bloqueada por {@link #BLOQUEIO_MINUTOS} minutos (bloqueio persistido no banco — sobrevive
 * a reinícios). Um login correto ou a redefinição de senha por outro responsável zera o contador.
 */
public class AutenticacaoService implements AutenticacaoUseCase {

    private static final Logger LOG = LoggerFactory.getLogger(AutenticacaoService.class);

    public static final String SENHA_INICIAL = "igreja123";
    private static final int SENHA_MINIMA = 6;
    /** Tentativas de login com senha errada antes de travar a conta. */
    public static final int TENTATIVAS_MAXIMAS = 5;
    /** Duração do bloqueio da conta, em minutos. */
    public static final int BLOQUEIO_MINUTOS = 30;

    private final MembroRepositoryPort membroRepository;
    private final UsuarioAcessoRepositoryPort usuarioRepository;
    private final CodificadorSenhaPort codificadorSenha;

    public AutenticacaoService(MembroRepositoryPort membroRepository,
                               UsuarioAcessoRepositoryPort usuarioRepository,
                               CodificadorSenhaPort codificadorSenha) {
        this.membroRepository = membroRepository;
        this.usuarioRepository = usuarioRepository;
        this.codificadorSenha = codificadorSenha;
    }

    @Override
    public UsuarioAutenticado autenticar(String email, String senha) {
        Membro membro = membroRepository.findByEmailIgnoreCase(email == null ? null : email.trim())
                .orElseThrow(() -> new NegocioException("Login ou senha inválidos."));
        if (!isAutorizado(membro)) {
            throw new NegocioException("Acesso permitido apenas para Pastor e Tesoureiro.");
        }
        UsuarioAcesso acesso = obterOuCriarAcesso(membro);
        LocalDateTime agora = LocalDateTime.now();

        if (acesso.getBloqueadoAte() != null) {
            if (acesso.estaBloqueado(agora)) {
                // Conta travada: nem a senha certa passa até o fim do bloqueio.
                throw new ContaBloqueadaException(acesso.getBloqueadoAte(), BLOQUEIO_MINUTOS);
            }
            // Bloqueio expirou: contador zera e a conta volta a ter as tentativas cheias.
            acesso.limparBloqueio();
            usuarioRepository.save(acesso);
        }

        if (senha == null || !codificadorSenha.corresponde(senha, acesso.getSenhaHash())) {
            acesso.registrarTentativaInvalida(TENTATIVAS_MAXIMAS, agora.plusMinutes(BLOQUEIO_MINUTOS));
            usuarioRepository.save(acesso);
            if (acesso.estaBloqueado(agora)) {
                LOG.warn("Conta bloqueada após {} tentativa(s) inválida(s): {}",
                        acesso.getTentativasInvalidas(), acesso.getEmail());
                throw new ContaBloqueadaException(acesso.getBloqueadoAte(), BLOQUEIO_MINUTOS);
            }
            int restantes = TENTATIVAS_MAXIMAS - acesso.getTentativasInvalidas();
            throw new NegocioException("Login ou senha inválidos. Tentativas restantes antes do bloqueio: "
                    + restantes + ".");
        }

        if (acesso.getTentativasInvalidas() > 0) {
            acesso.limparBloqueio();
            usuarioRepository.save(acesso);
        }
        return paraAutenticado(membro, acesso);
    }

    @Override
    public List<UsuarioAutenticado> listarAutorizados() {
        return membrosAutorizados().stream()
                .map(membro -> paraAutenticado(membro, obterOuCriarAcesso(membro)))
                .toList();
    }

    @Override
    public UsuarioAutenticado trocarSenhaPropria(Long membroId, String senhaAtual, String novaSenha) {
        Membro membro = membroAutorizado(membroId);
        validarNovaSenha(novaSenha);
        UsuarioAcesso acesso = obterOuCriarAcesso(membro);
        if (senhaAtual == null || !codificadorSenha.corresponde(senhaAtual, acesso.getSenhaHash())) {
            throw new NegocioException("Senha atual incorreta.");
        }
        if (codificadorSenha.corresponde(novaSenha, acesso.getSenhaHash())) {
            throw new NegocioException("A nova senha deve ser diferente da senha atual.");
        }
        acesso.setSenhaHash(codificadorSenha.codificar(novaSenha));
        acesso.setTrocarSenhaObrigatorio(false);
        acesso.limparBloqueio(); // troca bem-sucedida: limpa tentativas inválidas antigas
        return paraAutenticado(membro, usuarioRepository.save(acesso));
    }

    @Override
    public UsuarioAutenticado redefinirSenha(Long solicitanteMembroId, Long membroIdAlvo, String novaSenha) {
        membroAutorizado(solicitanteMembroId);
        Membro alvo = membroAutorizado(membroIdAlvo);
        validarNovaSenha(novaSenha);
        UsuarioAcesso acesso = obterOuCriarAcesso(alvo);
        acesso.setSenhaHash(codificadorSenha.codificar(novaSenha));
        // Senha definida por outro usuário é temporária: o dono deve trocá-la no próximo acesso.
        acesso.setTrocarSenhaObrigatorio(true);
        acesso.limparBloqueio(); // redefinição manual destrava a conta e zera as tentativas
        return paraAutenticado(alvo, usuarioRepository.save(acesso));
    }

    @Override
    public void garantirAcessosAutorizados() {
        List<Membro> autorizados = membrosAutorizados();
        if (autorizados.isEmpty()) {
            // Base sem nenhum Pastor/Tesoureiro (ex.: instalação nova): cria os acessos padrão.
            Membro pastor = new Membro(null, "Pastor", "pastor@igreja.local", "39053344705", null);
            pastor.setCargo(CargoMembro.PASTOR);
            membroRepository.save(pastor);
            Membro tesoureiro = new Membro(null, "Tesoureiro", "tesoureiro@igreja.local", "11144477735", null);
            tesoureiro.setCargo(CargoMembro.TESOUREIRO);
            membroRepository.save(tesoureiro);
            autorizados = membrosAutorizados();
        }
        autorizados.forEach(this::obterOuCriarAcesso);
    }

    private boolean isAutorizado(Membro membro) {
        return membro.getCargo() == CargoMembro.PASTOR || membro.getCargo() == CargoMembro.TESOUREIRO;
    }

    private List<Membro> membrosAutorizados() {
        return membroRepository.findAll(null).stream()
                .filter(this::isAutorizado)
                .sorted(Comparator.comparing(Membro::getNome, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    private Membro membroAutorizado(Long membroId) {
        Membro membro = membroRepository.findById(membroId)
                .orElseThrow(() -> new NegocioException("Usuário não encontrado."));
        if (!isAutorizado(membro)) {
            throw new NegocioException("Acesso permitido apenas para Pastor e Tesoureiro.");
        }
        return membro;
    }

    private UsuarioAcesso obterOuCriarAcesso(Membro membro) {
        return usuarioRepository.findByMembroId(membro.getId()).orElseGet(() -> {
            UsuarioAcesso novo = new UsuarioAcesso(null, membro.getId(), membro.getEmail(),
                    codificadorSenha.codificar(SENHA_INICIAL), true);
            return usuarioRepository.save(novo);
        });
    }

    private void validarNovaSenha(String novaSenha) {
        if (novaSenha == null || novaSenha.length() < SENHA_MINIMA) {
            throw new NegocioException("A nova senha deve ter pelo menos " + SENHA_MINIMA + " caracteres.");
        }
    }

    private UsuarioAutenticado paraAutenticado(Membro membro, UsuarioAcesso acesso) {
        return new UsuarioAutenticado(membro.getId(), membro.getNome(), membro.getEmail(),
                membro.getCargo(), acesso.isTrocarSenhaObrigatorio());
    }
}
