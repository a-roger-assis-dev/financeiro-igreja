package com.igreja.financeiro.adapter.out.persistence.repository;

import com.igreja.financeiro.adapter.out.persistence.entity.HistoricoAlteracaoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface HistoricoAlteracaoJpaRepository
        extends JpaRepository<HistoricoAlteracaoJpaEntity, Long>,
        JpaSpecificationExecutor<HistoricoAlteracaoJpaEntity> {
}
