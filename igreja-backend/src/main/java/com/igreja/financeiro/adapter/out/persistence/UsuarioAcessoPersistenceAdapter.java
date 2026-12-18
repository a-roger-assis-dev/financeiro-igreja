package com.igreja.financeiro.adapter.out.persistence;

import com.igreja.financeiro.adapter.out.persistence.entity.UsuarioAcessoJpaEntity;
import com.igreja.financeiro.adapter.out.persistence.repository.UsuarioAcessoJpaRepository;
import com.igreja.financeiro.domain.model.UsuarioAcesso;
import com.igreja.financeiro.domain.port.out.UsuarioAcessoRepositoryPort;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UsuarioAcessoPersistenceAdapter implements UsuarioAcessoRepositoryPort {

    private final UsuarioAcessoJpaRepository repository;

    public UsuarioAcessoPersistenceAdapter(UsuarioAcessoJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public UsuarioAcesso save(UsuarioAcesso usuario) {
        UsuarioAcessoJpaEntity entity = usuario.getId() == null
                ? new UsuarioAcessoJpaEntity()
                : repository.findById(usuario.getId()).orElseGet(UsuarioAcessoJpaEntity::new);
        entity.setMembroId(usuario.getMembroId());
        entity.setEmail(usuario.getEmail());
        entity.setSenhaHash(usuario.getSenhaHash());
        entity.setTrocarSenhaObrigatorio(usuario.isTrocarSenhaObrigatorio());
        entity.setTentativasInvalidas(usuario.getTentativasInvalidas());
        entity.setBloqueadoAte(usuario.getBloqueadoAte());
        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<UsuarioAcesso> findByMembroId(Long membroId) {
        return repository.findByMembroId(membroId).map(this::toDomain);
    }

    private UsuarioAcesso toDomain(UsuarioAcessoJpaEntity e) {
        UsuarioAcesso usuario = new UsuarioAcesso(e.getId(), e.getMembroId(), e.getEmail(), e.getSenhaHash(),
                e.isTrocarSenhaObrigatorio());
        usuario.setTentativasInvalidas(e.getTentativasInvalidas());
        usuario.setBloqueadoAte(e.getBloqueadoAte());
        return usuario;
    }
}
