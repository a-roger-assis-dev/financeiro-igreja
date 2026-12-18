package com.igreja.financeiro.adapter.in.web;

import com.igreja.financeiro.adapter.in.web.dto.EsqueciSenhaRequest;
import com.igreja.financeiro.adapter.in.web.dto.LoginRequest;
import com.igreja.financeiro.adapter.in.web.dto.MensagemResponse;
import com.igreja.financeiro.adapter.in.web.dto.RedefinirSenhaRequest;
import com.igreja.financeiro.adapter.in.web.dto.TrocarSenhaRequest;
import com.igreja.financeiro.adapter.in.web.dto.UsuarioAutenticadoResponse;
import com.igreja.financeiro.domain.exception.NegocioException;
import com.igreja.financeiro.domain.model.UsuarioAutenticado;
import com.igreja.financeiro.domain.port.in.AutenticacaoUseCase;
import com.igreja.financeiro.infrastructure.security.AutenticacaoSessionFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Autenticação por sessão: login (e-mail do membro + senha), logout, meus dados,
 * troca da própria senha, redefinição pelo outro autorizado e "esqueci a senha".
 * Rotas não públicas exigem sessão válida (ver AutenticacaoSessionFilter).
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AutenticacaoUseCase useCase;

    public AuthController(AutenticacaoUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping("/login")
    public UsuarioAutenticadoResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        UsuarioAutenticado usuario = useCase.autenticar(request.email(), request.senha());
        HttpSession session = httpRequest.getSession(true);
        session.setAttribute(AutenticacaoSessionFilter.ATRIBUTO_SESSAO, usuario);
        return UsuarioAutenticadoResponse.from(usuario);
    }

    @PostMapping("/logout")
    public MensagemResponse logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return new MensagemResponse("Sessão encerrada.");
    }

    /** Usuário da sessão atual (para o frontend saber quem está logado e se deve trocar a senha). */
    @GetMapping("/me")
    public UsuarioAutenticadoResponse me(HttpServletRequest request) {
        return UsuarioAutenticadoResponse.from(usuarioDaSessao(request));
    }

    /** Lista os usuários autorizados (Pastor/Tesoureiro) para a tela de trocar/redefinir senhas. */
    @GetMapping("/usuarios-autorizados")
    public List<UsuarioAutenticadoResponse> usuariosAutorizados() {
        return useCase.listarAutorizados().stream().map(UsuarioAutenticadoResponse::from).toList();
    }

    /** O próprio usuário troca a senha informando a atual. */
    @PostMapping("/trocar-senha")
    public UsuarioAutenticadoResponse trocarSenha(@Valid @RequestBody TrocarSenhaRequest request,
                                                  HttpServletRequest httpRequest) {
        UsuarioAutenticado atual = usuarioDaSessao(httpRequest);
        UsuarioAutenticado atualizado = useCase.trocarSenhaPropria(atual.membroId(), request.senhaAtual(), request.novaSenha());
        httpRequest.getSession().setAttribute(AutenticacaoSessionFilter.ATRIBUTO_SESSAO, atualizado);
        return UsuarioAutenticadoResponse.from(atualizado);
    }

    /** Pastor/Tesoureiro redefine a senha do outro autorizado (a nova vira temporária). */
    @PostMapping("/redefinir-senha")
    public UsuarioAutenticadoResponse redefinirSenha(@Valid @RequestBody RedefinirSenhaRequest request,
                                                     HttpServletRequest httpRequest) {
        UsuarioAutenticado atual = usuarioDaSessao(httpRequest);
        UsuarioAutenticado atualizado = useCase.redefinirSenha(atual.membroId(), request.membroId(), request.novaSenha());
        if (atual.membroId().equals(atualizado.membroId())) {
            httpRequest.getSession().setAttribute(AutenticacaoSessionFilter.ATRIBUTO_SESSAO, atualizado);
        }
        return UsuarioAutenticadoResponse.from(atualizado);
    }

    /**
     * "Esqueci a senha": sem envio de e-mail neste sistema, a resposta é sempre a mesma —
     * procurar o outro responsável (Pastor/Tesoureiro) para redefinir pela tela de senhas.
     */
    @PostMapping("/esqueci-senha")
    public MensagemResponse esqueciSenha(@Valid @RequestBody EsqueciSenhaRequest request) {
        return new MensagemResponse("Se o e-mail estiver cadastrado como Pastor ou Tesoureiro, "
                + "procure o outro responsável: ele pode redefinir sua senha na tela \"Trocar Senhas\" do sistema.");
    }

    private UsuarioAutenticado usuarioDaSessao(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Object usuario = session == null ? null : session.getAttribute(AutenticacaoSessionFilter.ATRIBUTO_SESSAO);
        if (!(usuario instanceof UsuarioAutenticado usuarioAutenticado)) {
            throw new NegocioException("Não autenticado. Faça login para continuar.");
        }
        return usuarioAutenticado;
    }
}
