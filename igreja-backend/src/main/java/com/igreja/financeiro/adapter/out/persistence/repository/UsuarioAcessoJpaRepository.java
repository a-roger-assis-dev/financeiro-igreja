package com.igreja.financeiro.adapter.out.persistence.repository;

import com.igreja.financeiro.adapter.out.persistence.entity.UsuarioAcessoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioAcessoJpaRepository extends JpaRepository<UsuarioAcessoJpaEntity, Long> {
    Optional<UsuarioAcessoJpaEntity> findByMembroId(Long membroId);
}
