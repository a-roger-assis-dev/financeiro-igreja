package com.igreja.financeiro.adapter.out.persistence.repository;

import com.igreja.financeiro.adapter.out.persistence.entity.ConfiguracaoSistemaJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConfiguracaoSistemaJpaRepository extends JpaRepository<ConfiguracaoSistemaJpaEntity, Long> {
}
