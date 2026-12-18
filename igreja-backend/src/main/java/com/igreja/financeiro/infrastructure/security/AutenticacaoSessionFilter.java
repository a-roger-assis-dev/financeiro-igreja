package com.igreja.financeiro.infrastructure.security;

import com.igreja.financeiro.domain.model.UsuarioAutenticado;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Proteção por sessão: todas as rotas /api/** exigem login de Pastor/Tesoureiro,
 * exceto login e "esqueci a senha". Quem está com troca de senha obrigatória só
 * pode usar as rotas /api/auth/** (trocar a própria senha / sair / ver seus dados).
 */
@Component
public class AutenticacaoSessionFilter extends OncePerRequestFilter {

    public static final String ATRIBUTO_SESSAO = "usuarioAutenticado";

    private static final String[] ROTAS_PUBLICAS = {
            "/api/auth/login",
            "/api/auth/esqueci-senha"
    };

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isEmpty() && path.startsWith(contextPath)) {
            path = path.substring(contextPath.length());
        }

        if (!path.startsWith("/api/") || isPublica(path)) {
            filterChain.doFilter(request, response);
            return;
        }

        HttpSession session = request.getSession(false);
        Object usuario = session == null ? null : session.getAttribute(ATRIBUTO_SESSAO);
        if (!(usuario instanceof UsuarioAutenticado usuarioAutenticado)) {
            responderJson(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "{\"status\":401,\"erro\":\"Não autenticado. Faça login para continuar.\",\"dataHora\":\""
                            + LocalDateTime.now() + "\"}");
            return;
        }

        if (usuarioAutenticado.trocarSenhaObrigatorio() && !path.startsWith("/api/auth/")) {
            responderJson(response, HttpServletResponse.SC_FORBIDDEN,
                    "{\"status\":403,\"erro\":\"Troque sua senha para continuar.\",\"trocarSenhaObrigatorio\":true,\"dataHora\":\""
                            + LocalDateTime.now() + "\"}");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private boolean isPublica(String path) {
        for (String rota : ROTAS_PUBLICAS) {
            if (rota.equals(path)) {
                return true;
            }
        }
        return false;
    }

    private void responderJson(HttpServletResponse response, int status, String corpo) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(corpo);
    }
}
