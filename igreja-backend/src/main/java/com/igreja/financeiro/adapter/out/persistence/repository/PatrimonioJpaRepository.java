package com.igreja.financeiro.adapter.out.persistence.repository;

import com.igreja.financeiro.adapter.out.persistence.entity.PatrimonioJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PatrimonioJpaRepository extends JpaRepository<PatrimonioJpaEntity, Long>, JpaSpecificationExecutor<PatrimonioJpaEntity> {
    boolean existsByNumeroPatrimonioIgnoreCase(String numeroPatrimonio);
}
