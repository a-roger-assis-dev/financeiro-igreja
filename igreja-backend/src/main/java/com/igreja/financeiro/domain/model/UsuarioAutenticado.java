package com.igreja.financeiro.domain.model;

import java.io.Serializable;

/** Usuário logado na sessão (sem a senha): identifica o membro, seu cargo e se deve trocar a senha. */
public record UsuarioAutenticado(Long membroId, String nome, String email, CargoMembro cargo,
                                 boolean trocarSenhaObrigatorio) implements Serializable {

    public boolean isTrocarSenhaObrigatorio() {
        return trocarSenhaObrigatorio;
    }
}
