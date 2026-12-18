package com.igreja.financeiro.domain.port.out;

import com.igreja.financeiro.domain.model.UsuarioAcesso;

import java.util.Optional;

public interface UsuarioAcessoRepositoryPort {
    UsuarioAcesso save(UsuarioAcesso usuario);
    Optional<UsuarioAcesso> findByMembroId(Long membroId);
}
