package com.igreja.financeiro;

import com.igreja.financeiro.domain.port.in.AutenticacaoUseCase;
import com.igreja.financeiro.domain.port.out.UsuarioAcessoRepositoryPort;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Proteção contra força bruta no login (via HTTP): 5 senhas erradas travam a conta por
 * 30 minutos com resposta 429 — nem a senha possível passa durante o bloqueio. O teste
 * destrava a conta ao final (@AfterEach) para não afetar os demais testes, que usam o
 * mesmo banco em memória.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ProtecaoForcaBrutaTests {

    private static final String EMAIL = "tesoureiro@igreja.local";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private AutenticacaoUseCase autenticacao;

    @Autowired
    private UsuarioAcessoRepositoryPort usuarios;

    /** Garante que nenhum teste herde a conta bloqueada ou com tentativas pendentes. */
    @AfterEach
    void destravarConta() {
        autenticacao.listarAutorizados().stream()
                .filter(u -> EMAIL.equalsIgnoreCase(u.email()))
                .findFirst()
                .ifPresent(u -> usuarios.findByMembroId(u.membroId()).ifPresent(acesso -> {
                    acesso.limparBloqueio();
                    usuarios.save(acesso);
                }));
    }

    private ResultActions tentarLogin(String senha) throws Exception {
        return mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + EMAIL + "\",\"senha\":\"" + senha + "\"}"));
    }

    @Test
    void bloqueiaContaAposCincoTentativasErradasComStatus429() throws Exception {
        // 1a até a 4a: 400 com aviso de tentativas restantes
        for (int i = 1; i <= 4; i++) {
            tentarLogin("senha-errada-" + i)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.erro", containsString("restantes")));
        }
        // 5a: 429 — conta bloqueada por 30 minutos (mensagem com o horário de liberação)
        tentarLogin("senha-errada-5")
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.erro", containsString("bloqueada")))
                .andExpect(jsonPath("$.erro", containsString("30 minutos")));

        // Durante o bloqueio nenhuma senha passa (a real inclusive)
        tentarLogin("qualquer-senha")
                .andExpect(status().isTooManyRequests());
    }
}
