package com.igreja.financeiro.domain.port.out;

import com.igreja.financeiro.domain.model.UsuarioAutenticado;

import java.util.Optional;

/** Usuário logado na requisição atual (sessão HTTP). Vazio fora de requisição (testes). */
public interface UsuarioAtualPort {

    Optional<UsuarioAutenticado> usuarioAtual();
}
