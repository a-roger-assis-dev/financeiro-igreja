package com.igreja.financeiro.infrastructure.security;

import com.igreja.financeiro.domain.model.UsuarioAutenticado;
import com.igreja.financeiro.domain.port.out.UsuarioAtualPort;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpSession;
import java.util.Optional;

/** Lê o usuário logado da sessão HTTP da requisição em andamento. */
@Component
public class SessaoUsuarioAdapter implements UsuarioAtualPort {

    @Override
    public Optional<UsuarioAutenticado> usuarioAtual() {
        RequestAttributes atributos = RequestContextHolder.getRequestAttributes();
        if (!(atributos instanceof ServletRequestAttributes servletAttributes)) {
            return Optional.empty();
        }
        HttpSession session = servletAttributes.getRequest().getSession(false);
        if (session == null) {
            return Optional.empty();
        }
        Object usuario = session.getAttribute(AutenticacaoSessionFilter.ATRIBUTO_SESSAO);
        if (usuario instanceof UsuarioAutenticado autenticado) {
            return Optional.of(autenticado);
        }
        return Optional.empty();
    }
}
