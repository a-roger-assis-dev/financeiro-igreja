package com.igreja.financeiro.adapter.in.web.dto;

import com.igreja.financeiro.domain.model.UsuarioAutenticado;

public record UsuarioAutenticadoResponse(
        Long membroId,
        String nome,
        String email,
        String cargo,
        String cargoDescricao,
        boolean trocarSenhaObrigatorio
) {
    public static UsuarioAutenticadoResponse from(UsuarioAutenticado usuario) {
        return new UsuarioAutenticadoResponse(usuario.membroId(), usuario.nome(), usuario.email(),
                usuario.cargo() == null ? null : usuario.cargo().name(),
                usuario.cargo() == null ? null : usuario.cargo().getDescricao(),
                usuario.trocarSenhaObrigatorio());
    }
}
